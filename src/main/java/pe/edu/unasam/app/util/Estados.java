package pe.edu.unasam.app.util;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Lectura tolerante de los nombres de estado guardados en las tablas de
 * catálogo (los escribe el dueño, así que pueden variar en tildes,
 * mayúsculas o incluso tener erratas: en la base hay "Dehabilitado").
 */
public final class Estados {

    private Estados() {
    }

    public static String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase(Locale.ROOT);
    }

    // "Deshabilitado", "Dehabilitado", "Inhabilitado", "Inactivo"...: el
    // producto no se muestra en la tienda ni en el punto de venta, ni se vende
    public static boolean productoDeshabilitado(String estado) {
        String e = normalizar(estado);
        return e.matches("de?s?habilitad.*") || e.startsWith("inhabilitad") || e.startsWith("inactiv");
    }

    // Una caja "Inactiva" o en "Mantenimiento" no se puede usar. "Cerrado" y
    // "Activo" sí (en este negocio "Cerrado" solo significa sin turno abierto).
    public static boolean cajaNoDisponible(String estado) {
        String e = normalizar(estado);
        return e.startsWith("inactiv") || e.startsWith("mantenim");
    }
}
