package pe.edu.unasam.app.exeption;

// Error al consultar un servicio externo (por ejemplo, la API de RENIEC/SUNAT):
// sin conexión, token inválido o servicio caído. Se responde con 503.
public class ServicioExternoExeption extends RuntimeException {
    public ServicioExternoExeption(String message) {
        super(message);
    }
}
