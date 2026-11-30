package pe.edu.unasam.app.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import pe.edu.unasam.app.service.ClientesService;
import pe.edu.unasam.app.service.TurnoCajaService;

/**
 * Datos mínimos que el sistema necesita, creados una vez al arrancar (antes se
 * creaban dentro de un GET): "Cliente varios" (DNI 00000000), que se usa en
 * las boletas simples, y el estado de cada caja según sus turnos abiertos.
 */
@Component
@RequiredArgsConstructor
public class InicioDatos implements ApplicationRunner {

    private final ClientesService clientesService;
    private final TurnoCajaService turnoCajaService;

    @Override
    public void run(ApplicationArguments args) {
        clientesService.asegurarClienteVarios();
        // Estado de cada caja según sus turnos (Activo / Cerrado)
        turnoCajaService.sincronizarEstadoCajas();
    }
}
