package pe.edu.unasam.app.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.UsuariosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.UsuarioRequestUpdateDTO;
import pe.edu.unasam.app.dto.response.UsuariosResponseDTO;
import pe.edu.unasam.app.entity.*;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.config.UsuarioActual;
import pe.edu.unasam.app.repository.RolesRepository;
import pe.edu.unasam.app.repository.TercerosRespository;
import pe.edu.unasam.app.repository.UsuariosRespository;
import pe.edu.unasam.app.service.UsuariosService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuariosServiceImpl implements UsuariosService {

    private final UsuariosRespository usuariosRespository;
    private final TercerosRespository tercerosRespository;
    private final RolesRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UsuariosResponseDTO registrarUsuario(UsuariosRequestDTO usuariosRequestDTO) {
        if (usuariosRespository.existsById(usuariosRequestDTO.getIdtercero()))
            throw new RecursoDuplicadoExeption("El tercero ya tiene usuario");

        if (usuariosRespository.existsByUsuario(usuariosRequestDTO.getUsuario()))
            throw new RecursoDuplicadoExeption("El nombre de usuario ya existe: " + usuariosRequestDTO.getUsuario());

        Terceros terceros = tercerosRespository.findById(usuariosRequestDTO.getIdtercero())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tercero no encontrado: " + usuariosRequestDTO.getIdtercero()));

        Roles roles = rolesRepository.findById(usuariosRequestDTO.getIdrol().longValue())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Rol no encontrado: " + usuariosRequestDTO.getIdrol()));

        Usuarios usuarios = Usuarios.builder()
                .tercero(terceros)
                .usuario(usuariosRequestDTO.getUsuario())
                .passwd(encriptarPassword(usuariosRequestDTO.getPasswd()))
                .rol(roles)
                .build();

        return toResponseUsuarios(usuariosRespository.save(usuarios));
    }



    @Override
    public UsuariosResponseDTO obtener(Long idtercero) {
        Usuarios usuarios = usuariosRespository.findById(idtercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Usuario no encontrado: " + idtercero));
        return toResponseUsuarios(usuarios);
    }

    @Override
    public List<UsuariosResponseDTO> listar() {
        return usuariosRespository.listarConRol().stream().map(this::toResponseUsuarios).toList();
    }

    @Override
    public UsuariosResponseDTO actualizarUrusario(Long idtercero, UsuarioRequestUpdateDTO usuarioRequestUpdateDTO) {
        Usuarios usuarios = usuariosRespository.findById(idtercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Usuario no encontrado: " + idtercero));

        if (usuarioRequestUpdateDTO.getPasswd() != null) usuarios.setPasswd(encriptarPassword(usuarioRequestUpdateDTO.getPasswd()));

        if (usuarioRequestUpdateDTO.getIdrol() != null) {
            Roles rol = rolesRepository.findById(usuarioRequestUpdateDTO.getIdrol().longValue())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption("Rol no encontrado: " + usuarioRequestUpdateDTO.getIdrol()));
            // Quitarle el rol Dueño al único Dueño habilitado dejaría el sistema sin administrador
            boolean dejaDeSerDueno = esDueno(usuarios) && !"DUENO".equals(AuthServiceImpl.codigoRol(rol.getRol()));
            if (dejaDeSerDueno && Boolean.TRUE.equals(usuarios.getActivo()) && duenosActivos() <= 1)
                throw new ReglaDeNegocioExeption("No se puede quitar el rol Dueño al único usuario Dueño habilitado.");
            usuarios.setRol(rol);
        }

        return toResponseUsuarios(usuariosRespository.save(usuarios));
    }


    // Deshabilitar = la persona ya no trabaja aquí: no puede iniciar sesión y
    // sus sesiones abiertas dejan de servir (ver FiltroUsuarioActivo). No se
    // borra nada, así su historial queda intacto y se puede volver a habilitar.
    @Override
    public UsuariosResponseDTO cambiarEstado(Long idtercero, boolean activo) {
        Usuarios usuario = usuariosRespository.findById(idtercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Usuario no encontrado: " + idtercero));

        if (!activo) {
            if (idtercero.equals(UsuarioActual.id()))
                throw new ReglaDeNegocioExeption("No puedes deshabilitar tu propio usuario.");

            if (esDueno(usuario) && Boolean.TRUE.equals(usuario.getActivo()) && duenosActivos() <= 1)
                throw new ReglaDeNegocioExeption("No se puede deshabilitar al único usuario Dueño habilitado.");
        }

        usuario.setActivo(activo);
        return toResponseUsuarios(usuariosRespository.save(usuario));
    }

    private static boolean esDueno(Usuarios usuario) {
        return usuario.getRol() != null && "DUENO".equals(AuthServiceImpl.codigoRol(usuario.getRol().getRol()));
    }

    private long duenosActivos() {
        return usuariosRespository.listarActivosConRol().stream().filter(UsuariosServiceImpl::esDueno).count();
    }

    // Las contraseñas se guardan cifradas con BCrypt (nunca en texto plano)
    private String encriptarPassword(String raw) {
        return passwordEncoder.encode(raw);
    }

    private UsuariosResponseDTO toResponseUsuarios(Usuarios usuarios) {

        Terceros terceros = (Terceros) Hibernate.unproxy(usuarios.getTercero());

        String nombreCompleto = terceros instanceof Personas personas
                ? String.format("%s %s, %s", personas.getApellidoPa(), personas.getApellidoMa(), personas.getNombres())
                : (terceros instanceof Empresas empresas ? empresas.getRazonSocial() : "");

        return UsuariosResponseDTO.builder()
                .idtercero(usuarios.getIdtercero())
                .usuario(usuarios.getUsuario())
                .correo(terceros.getCorreo())
                .nombreCompleto(nombreCompleto)
                .rol(usuarios.getRol() != null ? usuarios.getRol().getRol() : null)
                .activo(usuarios.getActivo())
                .build();
    }


}
