package pe.edu.unasam.app.service;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;

public interface ImagenProductoService {

    // Sube (o reemplaza) la foto del producto y guarda su enlace
    ProductosResponseDTO subirImagen(String idProducto, MultipartFile archivo);
}
