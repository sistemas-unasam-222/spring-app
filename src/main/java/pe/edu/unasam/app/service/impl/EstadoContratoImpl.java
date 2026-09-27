package pe.edu.unasam.app.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.response.EstadoContratoResponseDTO;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.repository.EstadoContratoRepository;
import pe.edu.unasam.app.service.EstadoContratoService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EstadoContratoImpl implements EstadoContratoService {

    private final EstadoContratoRepository estadoContratoRepository;

    @Override
    public List<EstadoContratoResponseDTO> listar() {
        return estadoContratoRepository.findAll().stream()
                .map(e -> EstadoContratoResponseDTO.builder()
                        .idEstadoContrato(e.getIdEstadoContrato())
                        .estadoContrato(e.getEstadoContrato())
                        .build())
                .toList();
    }

    @Override
    public EstadoContratoResponseDTO obtener(Integer id) {
        return estadoContratoRepository.findById(id)
                .map(e -> EstadoContratoResponseDTO.builder()
                        .idEstadoContrato(e.getIdEstadoContrato())
                        .estadoContrato(e.getEstadoContrato())
                        .build())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Estado no encontrado: " + id));
    }
}
