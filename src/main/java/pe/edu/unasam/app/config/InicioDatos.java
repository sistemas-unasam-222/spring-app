package pe.edu.unasam.app.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import pe.edu.unasam.app.service.ClientesService;
import pe.edu.unasam.app.service.TurnoCajaService;
import pe.edu.unasam.app.service.impl.EstadoPorStock;
import pe.edu.unasam.app.service.impl.ReglasContrato;

/**
 * Datos mínimos que el sistema necesita, creados una vez al arrancar (antes se
 * creaban dentro de un GET): "Cliente varios" (DNI 00000000), que se usa en
 * las boletas simples, y los estados que dependen de otros datos: cada caja
 * según sus turnos, cada producto según su stock y cada contrato según sus fechas.
 */
@Component
@RequiredArgsConstructor
public class InicioDatos implements ApplicationRunner {

    private final ClientesService clientesService;
    private final TurnoCajaService turnoCajaService;
    private final EstadoPorStock estadoPorStock;
    private final ReglasContrato reglasContrato;

    @Override
    public void run(ApplicationArguments args) {
        clientesService.asegurarClienteVarios();
        // Estado de cada caja según sus turnos (Activo / Cerrado)
        turnoCajaService.sincronizarEstadoCajas();
        // Estado de cada producto según su stock (Agotado / Disponible)
        estadoPorStock.sincronizarTodos();
        // Estado de cada contrato según sus fechas (Activo / Finalizado)
        reglasContrato.sincronizarEstados();
        // Rol de cada usuario según el cargo de su contrato
        reglasContrato.sincronizarRoles();
    }
}
