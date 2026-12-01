package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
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
import pe.edu.unasam.app.util.Estados;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

/**
 * Reglas de los contratos del personal:
 * - El estado sale de las fechas: hoy dentro del contrato -> "Activo"; fuera
 *   -> "Finalizado". "Despedido" y "Renunciado" se eligen a mano y cierran el
 *   contrato con la fecha de hoy.
 * - El cargo del contrato más reciente define el rol del usuario del sistema
 *   (Dueño / Cajero / Vendedor). Otros cargos (ej. limpieza) no tienen acceso.
 * - El Dueño es una sola persona y su cargo no cambia.
 */
@Component
@RequiredArgsConstructor
public class ReglasContrato {

    public static final String ACTIVO = "Activo";
    public static final String FINALIZADO = "Finalizado";
    public static final String DESPEDIDO = "Despedido";
    public static final String RENUNCIADO = "Renunciado";

    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private final EstadoContratoRepository estadoContratoRepository;
    private final ContratosRepository contratosRepository;
    private final UsuariosRespository usuariosRespository;
    private final RolesRepository rolesRepository;

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    public static boolean esBaja(String estado) {
        String e = Estados.normalizar(estado);
        return e.startsWith("despedid") || e.startsWith("renunci");
    }

    // Estado real del contrato hoy (lo guardado puede haber quedado viejo:
    // un contrato "Activo" cuya fecha de fin ya pasó está finalizado)
    public static String estadoEfectivo(Contratos c) {
        String guardado = c.getEstadoContrato() != null ? c.getEstadoContrato().getEstadoContrato() : "";
        if (esBaja(guardado)) return guardado;
        LocalDate hoy = hoy();
        boolean dentro = c.getFechaInicio() != null && c.getFechaFin() != null
                && !hoy.isBefore(c.getFechaInicio()) && !hoy.isAfter(c.getFechaFin());
        return dentro ? ACTIVO : FINALIZADO;
    }

    // Rol del sistema que da un cargo ("DUENO", "CAJERO", "VENDEDOR") o null si no da acceso
    public static String rolDelCargo(Cargos cargo) {
        String c = Estados.normalizar(cargo != null ? cargo.getCargo() : "");
        if (c.equals("dueno")) return "DUENO";
        if (c.equals("cajero")) return "CAJERO";
        if (c.equals("vendedor")) return "VENDEDOR";
        return null;
    }

    /**
     * Pone el estado al guardar: si piden Despedido o Renunciado, ese estado y
     * el contrato termina hoy; si no, Activo o Finalizado según las fechas.
     */
    public void aplicarEstado(Contratos contrato, Integer idEstadoPedido) {
        EstadoContrato pedido = idEstadoPedido == null ? null
                : estadoContratoRepository.findById(idEstadoPedido)
                        .orElseThrow(() -> new ReglaDeNegocioExeption("Estado de contrato no encontrado: " + idEstadoPedido));
        if (pedido != null && esBaja(pedido.getEstadoContrato())) {
            contrato.setEstadoContrato(pedido);
            LocalDate hoy = hoy();
            // Termina hoy (o el día que empezaba, si aún no había empezado)
            LocalDate fin = contrato.getFechaInicio() != null && hoy.isBefore(contrato.getFechaInicio())
                    ? contrato.getFechaInicio() : hoy;
            if (contrato.getFechaFin() == null || contrato.getFechaFin().isAfter(fin)) contrato.setFechaFin(fin);
            return;
        }
        // Sin baja: si estaba despedido/renunciado y lo editan, vuelve a calcularse por fechas
        contrato.setEstadoContrato(null);
        String nombre = estadoEfectivo(contrato);
        contrato.setEstadoContrato(estado(nombre));
    }

    // Corrige lo guardado (ej. contratos que vencieron): se usa al arrancar
    @Transactional
    public void sincronizarEstados() {
        for (Contratos c : contratosRepository.findAll()) {
            String actual = c.getEstadoContrato() != null ? c.getEstadoContrato().getEstadoContrato() : "";
            String efectivo = estadoEfectivo(c);
            if (!efectivo.equalsIgnoreCase(actual)) c.setEstadoContrato(estado(efectivo));
        }
    }

    // Al arrancar: el rol de cada usuario pasa a ser el de su cargo actual
    // (para usuarios creados antes de que el rol saliera del cargo). El Dueño,
    // los cargos sin acceso y quienes no tienen contrato quedan como están.
    @Transactional
    public void sincronizarRoles() {
        for (Usuarios u : usuariosRespository.findAll()) {
            boolean esDueno = u.getRol() != null && "DUENO".equals(AuthServiceImpl.codigoRol(u.getRol().getRol()));
            if (esDueno) continue;
            contratoActual(u.getIdtercero())
                    .map(c -> rolDelCargo(c.getCargo()))
                    .filter(rol -> rol != null && !"DUENO".equals(rol))
                    .filter(rol -> u.getRol() == null || !rol.equals(AuthServiceImpl.codigoRol(u.getRol().getRol())))
                    .ifPresent(rol -> u.setRol(rolPorCodigo(rol)));
        }
    }

    public Optional<Contratos> contratoActual(Long idColaborador) {
        return contratosRepository.findFirstByColaborador_IdterceroOrderByIdContratoDesc(idColaborador);
    }

    /**
     * Después de guardar el contrato más reciente de un colaborador: su
     * usuario (si tiene) pasa a tener el rol de su cargo.
     */
    public void sincronizarRolUsuario(Long idColaborador, Cargos cargo) {
        Optional<Usuarios> usuario = usuariosRespository.findById(idColaborador);
        if (usuario.isEmpty()) return;
        Usuarios u = usuario.get();
        boolean esDueno = u.getRol() != null && "DUENO".equals(AuthServiceImpl.codigoRol(u.getRol().getRol()));
        String rol = rolDelCargo(cargo);

        if (esDueno) {
            if (!"DUENO".equals(rol))
                throw new ReglaDeNegocioExeption("El cargo del Dueño no se puede cambiar.");
            return;
        }
        if ("DUENO".equals(rol))
            throw new ReglaDeNegocioExeption("El cargo Dueño es solo del dueño del negocio: no se puede asignar a otro colaborador con usuario.");
        if (rol == null) {
            // El cargo no da acceso: el usuario debe quedar deshabilitado
            if (Boolean.TRUE.equals(u.getActivo()))
                throw new ReglaDeNegocioExeption("Este colaborador tiene usuario del sistema y el cargo '"
                        + cargo.getCargo() + "' no da acceso. Deshabilita primero su usuario en Usuarios.");
            return;
        }
        u.setRol(rolPorCodigo(rol));
    }

    public Roles rolPorCodigo(String codigo) {
        return rolesRepository.findAll().stream()
                .filter(r -> codigo.equals(AuthServiceImpl.codigoRol(r.getRol())))
                .findFirst()
                .orElseThrow(() -> new ReglaDeNegocioExeption("No existe el rol " + codigo + " en el sistema."));
    }

    private EstadoContrato estado(String nombre) {
        return estadoContratoRepository.findByEstadoContratoIgnoreCase(nombre)
                .orElseThrow(() -> new ReglaDeNegocioExeption("Falta el estado de contrato '" + nombre + "' en el catálogo."));
    }
}
