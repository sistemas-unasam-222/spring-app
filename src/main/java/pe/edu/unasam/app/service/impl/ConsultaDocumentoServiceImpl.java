package pe.edu.unasam.app.service.impl;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import pe.edu.unasam.app.dto.response.ConsultaDniResponseDTO;
import pe.edu.unasam.app.dto.response.ConsultaRucResponseDTO;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.exeption.ServicioExternoExeption;
import pe.edu.unasam.app.service.ConsultaDocumentoService;

/**
 * Consulta de DNI (RENIEC) y RUC (SUNAT) a través de Decolecta
 * (https://decolecta.gitbook.io/docs). El token NUNCA va al frontend: se lee
 * de la variable de entorno DECOLECTA_TOKEN (ver application.properties).
 */
@Service
public class ConsultaDocumentoServiceImpl implements ConsultaDocumentoService {

    private static final ParameterizedTypeReference<Map<String, Object>> MAPA =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final String token;

    public ConsultaDocumentoServiceImpl(
            @Value("${decolecta.url:https://api.decolecta.com}") String url,
            @Value("${decolecta.token:}") String token) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(5));
        fabrica.setReadTimeout(Duration.ofSeconds(8));
        this.restClient = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
        // Un espacio o salto de línea al copiar el token rompía la cabecera
        // Authorization y daba error 500
        this.token = token == null ? "" : token.trim();
    }

    @Override
    public ConsultaDniResponseDTO consultarDni(String dni) {
        if (dni == null || !dni.matches("\\d{8}"))
            throw new ReglaDeNegocioExeption("El DNI debe tener 8 dígitos");

        Map<String, Object> datos = consultar("/v1/reniec/dni", dni, "DNI");
        String nombres = texto(datos, "first_name");
        String apellidoPa = texto(datos, "first_last_name");
        String apellidoMa = texto(datos, "second_last_name");
        if (nombres == null && apellidoPa == null)
            throw new RecursoNoEncontradoExeption("No se encontraron datos para el DNI " + dni);

        String completo = texto(datos, "full_name");
        if (completo == null) {
            completo = Stream.of(nombres, apellidoPa, apellidoMa).filter(Objects::nonNull).collect(Collectors.joining(" "));
        }
        return ConsultaDniResponseDTO.builder()
                .dni(dni)
                .nombres(nombres)
                .apellidoPa(apellidoPa)
                .apellidoMa(apellidoMa)
                .nombreCompleto(completo)
                .build();
    }

    @Override
    public ConsultaRucResponseDTO consultarRuc(String ruc) {
        if (ruc == null || !ruc.matches("\\d{11}"))
            throw new ReglaDeNegocioExeption("El RUC debe tener 11 dígitos");

        Map<String, Object> datos = consultar("/v1/sunat/ruc", ruc, "RUC");
        String razonSocial = texto(datos, "razon_social");
        if (razonSocial == null)
            throw new RecursoNoEncontradoExeption("No se encontraron datos para el RUC " + ruc);

        // Dirección fiscal completa: dirección + distrito / provincia / departamento
        String direccion = Stream.of(texto(datos, "direccion"), texto(datos, "distrito"),
                        texto(datos, "provincia"), texto(datos, "departamento"))
                .filter(Objects::nonNull)
                .filter(t -> !t.equals("-"))
                .collect(Collectors.joining(", "));

        return ConsultaRucResponseDTO.builder()
                .ruc(ruc)
                .razonSocial(razonSocial)
                .direccion(direccion.isBlank() ? null : direccion)
                .estado(texto(datos, "estado"))
                .condicion(texto(datos, "condicion"))
                .build();
    }

    private Map<String, Object> consultar(String ruta, String numero, String tipo) {
        if (token == null || token.isBlank())
            throw new ServicioExternoExeption(
                    "La consulta de " + tipo + " no está configurada (falta la variable de entorno DECOLECTA_TOKEN)");
        try {
            Map<String, Object> datos = restClient.get()
                    .uri(uri -> uri.path(ruta).queryParam("numero", numero).build())
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(MAPA);
            if (datos == null || datos.isEmpty())
                throw new RecursoNoEncontradoExeption("No se encontraron datos para el " + tipo + " " + numero);
            return datos;
        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            if (status == HttpStatus.NOT_FOUND.value() || status == HttpStatus.UNPROCESSABLE_ENTITY.value()
                    || status == HttpStatus.BAD_REQUEST.value())
                throw new RecursoNoEncontradoExeption("No se encontraron datos para el " + tipo + " " + numero);
            if (status == HttpStatus.UNAUTHORIZED.value() || status == HttpStatus.FORBIDDEN.value())
                throw new ServicioExternoExeption("El token de consulta de " + tipo + " no es válido");
            if (status == HttpStatus.TOO_MANY_REQUESTS.value())
                throw new ServicioExternoExeption("Se alcanzó el límite de consultas de " + tipo + " del mes");
            throw new ServicioExternoExeption("El servicio de consulta de " + tipo + " no está disponible");
        } catch (RestClientException e) {
            throw new ServicioExternoExeption("No se pudo conectar con el servicio de consulta de " + tipo);
        }
    }

    private String texto(Map<String, Object> datos, String clave) {
        Object valor = datos.get(clave);
        if (valor == null) return null;
        String t = valor.toString().trim();
        return t.isEmpty() ? null : t;
    }
}
