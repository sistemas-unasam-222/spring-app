package pe.edu.unasam.app.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pe.edu.unasam.app.entity.Clientes;
import pe.edu.unasam.app.entity.Empresas;
import pe.edu.unasam.app.entity.Personas;
import pe.edu.unasam.app.entity.Series;
import pe.edu.unasam.app.entity.Terceros;
import pe.edu.unasam.app.entity.TipoComprobante;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;

/**
 * Regla de negocio: boleta simple solo a "Cliente varios"; boleta con DNI;
 * factura con RUC. Prueba unitaria, sin base de datos.
 */
class ReglaClienteComprobanteTest {

    private static Series serie(String tipo) {
        return Series.builder().tipoComprobante(TipoComprobante.builder().tipoComprobante(tipo).build()).build();
    }

    private static Clientes cliente(Terceros tercero) {
        return Clientes.builder().tercero(tercero).build();
    }

    private static final Clientes VARIOS = cliente(Personas.builder().dni("00000000").build());
    private static final Clientes CON_DNI = cliente(Personas.builder().dni("87654321").build());
    private static final Clientes CON_RUC = cliente(Empresas.builder().ruc("20987654321").build());

    @Test
    void boletaSimpleSoloAClienteVarios() {
        assertDoesNotThrow(() -> VentasServiceImpl.validarClienteSegunComprobante(serie("BOLETA_SIMPLE"), VARIOS));
        assertThrows(ReglaDeNegocioExeption.class,
                () -> VentasServiceImpl.validarClienteSegunComprobante(serie("BOLETA_SIMPLE"), CON_DNI));
        assertThrows(ReglaDeNegocioExeption.class,
                () -> VentasServiceImpl.validarClienteSegunComprobante(serie("BOLETA_SIMPLE"), CON_RUC));
    }

    @Test
    void boletaPideDni() {
        assertDoesNotThrow(() -> VentasServiceImpl.validarClienteSegunComprobante(serie("Boleta"), CON_DNI));
        assertThrows(ReglaDeNegocioExeption.class,
                () -> VentasServiceImpl.validarClienteSegunComprobante(serie("Boleta"), VARIOS));
        assertThrows(ReglaDeNegocioExeption.class,
                () -> VentasServiceImpl.validarClienteSegunComprobante(serie("Boleta"), CON_RUC));
    }

    @Test
    void facturaPideRuc() {
        assertDoesNotThrow(() -> VentasServiceImpl.validarClienteSegunComprobante(serie("Factura"), CON_RUC));
        assertThrows(ReglaDeNegocioExeption.class,
                () -> VentasServiceImpl.validarClienteSegunComprobante(serie("Factura"), VARIOS));
        assertThrows(ReglaDeNegocioExeption.class,
                () -> VentasServiceImpl.validarClienteSegunComprobante(serie("Factura"), CON_DNI));
    }

    @Test
    void aceptaVariantesDelNombre() {
        assertDoesNotThrow(() -> VentasServiceImpl.validarClienteSegunComprobante(serie("Boleta simple"), VARIOS));
        assertThrows(ReglaDeNegocioExeption.class,
                () -> VentasServiceImpl.validarClienteSegunComprobante(serie("boleta-simple"), CON_DNI));
    }
}
