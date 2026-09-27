package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.UsuariosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.UsuarioRequestUpdateDTO;
import pe.edu.unasam.app.dto.response.UsuariosResponseDTO;

import java.util.List;

public interface UsuariosService {
    UsuariosResponseDTO registrarUsuario(UsuariosRequestDTO usuariosRequestDTO);
    UsuariosResponseDTO obtener(Long idtercero);
    UsuariosResponseDTO buscarPorUsername(String username);
    List<UsuariosResponseDTO> listar();
    UsuariosResponseDTO actualizarUrusario(Long idtercero, UsuarioRequestUpdateDTO usuarioRequestUpdateDTO);
}