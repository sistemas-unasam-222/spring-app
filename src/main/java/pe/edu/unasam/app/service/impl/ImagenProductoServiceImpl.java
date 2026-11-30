package pe.edu.unasam.app.service.impl;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.exeption.ServicioExternoExeption;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.service.ImagenProductoService;
import pe.edu.unasam.app.service.ProductosService;

/**
 * Fotos de productos guardadas en Cloudinary (https://cloudinary.com). En la
 * base solo queda el enlace. Las credenciales NUNCA van al frontend: se leen
 * de la variable de entorno CLOUDINARY_URL (ver application.properties), con
 * la forma cloudinary://API_KEY:API_SECRET@CLOUD_NAME.
 *
 * Cada producto tiene una sola foto ("productos/{id}"): subir otra la
 * reemplaza, así no se acumulan imágenes sin uso.
 */
@Service
public class ImagenProductoServiceImpl implements ImagenProductoService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> TIPOS = Set.of("image/jpeg", "image/png", "image/webp");
    // Se guarda como máximo a 1200 px: suficiente para la tienda y ahorra espacio
    private static final String AL_SUBIR = "c_limit,h_1200,w_1200";
    private static final ParameterizedTypeReference<Map<String, Object>> MAPA =
            new ParameterizedTypeReference<>() {};

    private final ProductosRepository productosRepository;
    private final ProductosService productosService;
    private final RestClient restClient;
    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;

    public ImagenProductoServiceImpl(
            ProductosRepository productosRepository,
            ProductosService productosService,
            @Value("${cloudinary.api:https://api.cloudinary.com}") String api,
            @Value("${cloudinary.url:}") String cloudinaryUrl) {
        this.productosRepository = productosRepository;
        this.productosService = productosService;
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(5));
        fabrica.setReadTimeout(Duration.ofSeconds(30));
        this.restClient = RestClient.builder().baseUrl(api).requestFactory(fabrica).build();

        // cloudinary://API_KEY:API_SECRET@CLOUD_NAME (vacío = sin configurar)
        String nube = null, clave = null, secreto = null;
        if (cloudinaryUrl != null && !cloudinaryUrl.isBlank()) {
            URI uri = URI.create(cloudinaryUrl.trim());
            String[] credenciales = uri.getUserInfo() == null ? new String[0] : uri.getUserInfo().split(":", 2);
            if (credenciales.length == 2) {
                nube = uri.getHost();
                clave = credenciales[0];
                secreto = credenciales[1];
            }
        }
        this.cloudName = nube;
        this.apiKey = clave;
        this.apiSecret = secreto;
    }

    @Override
    public ProductosResponseDTO subirImagen(String idProducto, MultipartFile archivo) {
        if (!productosRepository.existsById(idProducto))
            throw new RecursoNoEncontradoExeption("Producto no encontrado: " + idProducto);

        if (archivo == null || archivo.isEmpty())
            throw new ReglaDeNegocioExeption("Selecciona una imagen");
        // Sin Content-Type el tipo es null (Set.of(...).contains(null) lanzaría un error 500)
        String tipo = archivo.getContentType();
        if (tipo == null || !TIPOS.contains(tipo))
            throw new ReglaDeNegocioExeption("La imagen debe ser JPG, PNG o WebP");
        if (archivo.getSize() > MAX_BYTES)
            throw new ReglaDeNegocioExeption("La imagen no debe pesar más de 5 MB");
        if (cloudName == null)
            throw new ServicioExternoExeption(
                    "La subida de imágenes no está configurada (falta la variable de entorno CLOUDINARY_URL)");

        byte[] bytes;
        try {
            bytes = archivo.getBytes();
        } catch (IOException e) {
            throw new ReglaDeNegocioExeption("No se pudo leer la imagen");
        }

        // La URL que devuelve Cloudinary cambia de versión en cada subida,
        // así los navegadores no muestran la foto anterior guardada en caché.
        // Solo se actualiza la columna imagen_url: guardar el producto entero
        // (leído antes de esperar a Cloudinary) pisaría el stock de una venta
        // hecha mientras tanto.
        productosRepository.actualizarImagen(idProducto, subirACloudinary(bytes, "productos/" + idProducto));
        return productosService.obtener(idProducto);
    }

    private String subirACloudinary(byte[] bytes, String publicId) {
        // Parámetros firmados (orden alfabético + secreto, SHA-1), según
        // https://cloudinary.com/documentation/authentication_signatures
        Map<String, String> firmados = new TreeMap<>();
        firmados.put("invalidate", "true");
        firmados.put("overwrite", "true");
        firmados.put("public_id", publicId);
        firmados.put("timestamp", String.valueOf(System.currentTimeMillis() / 1000));
        firmados.put("transformation", AL_SUBIR);

        MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        firmados.forEach(cuerpo::add);
        cuerpo.add("api_key", apiKey);
        cuerpo.add("signature", firmar(firmados));
        cuerpo.add("file", new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return "imagen";
            }
        });

        try {
            Map<String, Object> respuesta = restClient.post()
                    .uri("/v1_1/{nube}/image/upload", cloudName)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(cuerpo)
                    .retrieve()
                    .body(MAPA);
            Object url = respuesta == null ? null : respuesta.get("secure_url");
            if (url == null)
                throw new ServicioExternoExeption("Cloudinary no devolvió el enlace de la imagen");
            return url.toString();
        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            if (status == HttpStatus.UNAUTHORIZED.value() || status == HttpStatus.FORBIDDEN.value())
                throw new ServicioExternoExeption("Las credenciales de Cloudinary no son válidas (revisa CLOUDINARY_URL)");
            if (status == HttpStatus.BAD_REQUEST.value())
                throw new ReglaDeNegocioExeption("El archivo no es una imagen válida");
            throw new ServicioExternoExeption("Cloudinary no está disponible, intenta de nuevo en unos minutos");
        } catch (RestClientException e) {
            throw new ServicioExternoExeption("No se pudo conectar con Cloudinary");
        }
    }

    private String firmar(Map<String, String> parametros) {
        String texto = parametros.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining("&")) + apiSecret;
        try {
            byte[] hash = MessageDigest.getInstance("SHA-1").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
