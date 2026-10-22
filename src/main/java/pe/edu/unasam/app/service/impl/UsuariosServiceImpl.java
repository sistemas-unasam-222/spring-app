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

        Roles roles = rolesRepository.findById(usuariosRequestDTO.getIdrol())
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
    public UsuariosResponseDTO buscarPorUsername(String username) {
        Usuarios usuarios = usuariosRespository.findByUsuario(username)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Usuario no encontrado: " + username));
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
            Roles rol = rolesRepository.findById(usuarioRequestUpdateDTO.getIdrol())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption("Rol no encontrado: " + usuarioRequestUpdateDTO.getIdrol()));
            usuarios.setRol(rol);
        }

        return toResponseUsuarios(usuariosRespository.save(usuarios));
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
                .build();
    }


}
