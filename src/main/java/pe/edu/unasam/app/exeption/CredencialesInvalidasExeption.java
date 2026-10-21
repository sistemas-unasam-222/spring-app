package pe.edu.unasam.app.exeption;

// Usuario o contraseña incorrectos en el login (responde 401)
public class CredencialesInvalidasExeption extends RuntimeException {
    public CredencialesInvalidasExeption(String mensaje) {
        super(mensaje);
    }
}
