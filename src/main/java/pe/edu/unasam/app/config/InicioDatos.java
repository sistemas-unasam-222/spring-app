package pe.edu.unasam.app.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import pe.edu.unasam.app.service.ClientesService;

/**
 * Datos mínimos que el sistema necesita, creados una vez al arrancar (antes se
 * creaban dentro de un GET). Hoy solo "Cliente varios" (DNI 00000000), que se
 * usa en las boletas simples.
 */
@Component
@RequiredArgsConstructor
public class InicioDatos implements ApplicationRunner {

    private final ClientesService clientesService;

    @Override
    public void run(ApplicationArguments args) {
        clientesService.asegurarClienteVarios();
    }
}
