package pe.edu.unasam.app.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.unasam.app.entity.Cargos;
import pe.edu.unasam.app.entity.Contratos;
import pe.edu.unasam.app.entity.EstadoContrato;
import pe.edu.unasam.app.entity.Roles;
import pe.edu.unasam.app.entity.Usuarios;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.ContratosRepository;
import pe.edu.unasam.app.repository.EstadoContratoRepository;
import pe.edu.unasam.app.repository.RolesRepository;
import pe.edu.unasam.app.repository.UsuariosRespository;

/**
 * Contratos: estado por fechas, Despedido/Renunciado cierran el contrato hoy,
 * y el cargo define el rol del usuario. Prueba unitaria, sin base de datos.
 */
class ReglasContratoTest {

    private final EstadoContratoRepository estados = mock(EstadoContratoRepository.class);
    private final UsuariosRespository usuarios = mock(UsuariosRespository.class);
    private final RolesRepository roles = mock(RolesRepository.class);
    private final ReglasContrato reglas = new ReglasContrato(estados, mock(ContratosRepository.class), usuarios, roles);

    private final EstadoContrato activo = estado(1, "Activo");
    private final EstadoContrato finalizado = estado(2, "Finalizado");
    private final EstadoContrato despedido = estado(3, "Despedido");
    private final LocalDate hoy = ReglasContrato.hoy();

    private static EstadoContrato estado(int id, String nombre) {
        EstadoContrato e = new EstadoContrato();
        e.setIdEstadoContrato(id);
        e.setEstadoContrato(nombre);
        return e;
    }

    private static Cargos cargo(String nombre) {
        Cargos c = new Cargos();
        c.setCargo(nombre);
        return c;
    }

    private static Roles rol(String nombre) {
        Roles r = new Roles();
        r.setRol(nombre);
        return r;
    }

    @BeforeEach
    void catalogo() {
        when(estados.findByEstadoContratoIgnoreCase("Activo")).thenReturn(Optional.of(activo));
        when(estados.findByEstadoContratoIgnoreCase("Finalizado")).thenReturn(Optional.of(finalizado));
        when(estados.findById(3)).thenReturn(Optional.of(despedido));
        when(roles.findAll()).thenReturn(List.of(rol("Dueño"), rol("Cajero"), rol("Vendedor")));
    }

    @Test
    void dentroDeLasFechasEsActivoYFueraEsFinalizado() {
        Contratos vigente = Contratos.builder().fechaInicio(hoy.minusDays(10)).fechaFin(hoy.plusDays(10)).build();
        reglas.aplicarEstado(vigente, null);
        assertEquals("Activo", vigente.getEstadoContrato().getEstadoContrato());

        Contratos vencido = Contratos.builder().fechaInicio(hoy.minusDays(60)).fechaFin(hoy.minusDays(1)).build();
        reglas.aplicarEstado(vencido, null);
        assertEquals("Finalizado", vencido.getEstadoContrato().getEstadoContrato());

        // Un contrato guardado como "Activo" cuya fecha ya pasó se ve Finalizado
        vencido.setEstadoContrato(activo);
        assertEquals("Finalizado", ReglasContrato.estadoEfectivo(vencido));
    }

    @Test
    void despedidoCierraElContratoHoy() {
        Contratos c = Contratos.builder().fechaInicio(hoy.minusDays(30)).fechaFin(hoy.plusDays(300)).build();
        reglas.aplicarEstado(c, 3);
        assertEquals("Despedido", c.getEstadoContrato().getEstadoContrato());
        assertEquals(hoy, c.getFechaFin());
        assertEquals("Despedido", ReglasContrato.estadoEfectivo(c));
    }

    @Test
    void elCargoDefineElRol() {
        assertEquals("CAJERO", ReglasContrato.rolDelCargo(cargo("Cajero")));
        assertEquals("VENDEDOR", ReglasContrato.rolDelCargo(cargo("vendedor ")));
        assertEquals("DUENO", ReglasContrato.rolDelCargo(cargo("Dueño")));
        assertNull(ReglasContrato.rolDelCargo(cargo("limpieza")));
    }

    @Test
    void cambiarElCargoActualizaElRolDelUsuario() {
        Usuarios u = Usuarios.builder().idtercero(42L).rol(rol("Cajero")).activo(true).build();
        when(usuarios.findById(42L)).thenReturn(Optional.of(u));
        reglas.sincronizarRolUsuario(42L, cargo("Vendedor"));
        assertEquals("Vendedor", u.getRol().getRol());
    }

    @Test
    void reglasDelDuenoYDeCargosSinAcceso() {
        Usuarios dueno = Usuarios.builder().idtercero(41L).rol(rol("Dueño")).activo(true).build();
        Usuarios cajero = Usuarios.builder().idtercero(42L).rol(rol("Cajero")).activo(true).build();
        when(usuarios.findById(41L)).thenReturn(Optional.of(dueno));
        when(usuarios.findById(42L)).thenReturn(Optional.of(cajero));

        // Al Dueño no se le cambia el cargo, y nadie más recibe el cargo Dueño
        assertThrows(ReglaDeNegocioExeption.class, () -> reglas.sincronizarRolUsuario(41L, cargo("Cajero")));
        assertThrows(ReglaDeNegocioExeption.class, () -> reglas.sincronizarRolUsuario(42L, cargo("Dueño")));
        // Un cargo sin acceso exige deshabilitar antes al usuario
        assertThrows(ReglaDeNegocioExeption.class, () -> reglas.sincronizarRolUsuario(42L, cargo("limpieza")));
    }
}
