package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.dto.request.MetodoPagoRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.MetodoPagoUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.MetodoPagoResponseDTO;
import pe.edu.unasam.app.entity.MetodoPago;
import pe.edu.unasam.app.repository.MetodoPagoRepository;
import pe.edu.unasam.app.service.MetodoPagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetodoPagoServiceImpl implements MetodoPagoService {

    private final MetodoPagoRepository metodoPagoRepository;

    @Override
    @Transactional
    public MetodoPagoResponseDTO crear(MetodoPagoRequestDTO request) {
        if (metodoPagoRepository.existsByMetodoPagoIgnoreCase(request.getMetodoPago())) {
            throw new RuntimeException("El método de pago '" + request.getMetodoPago() + "' ya existe.");
        }

        MetodoPago metodoPago = new MetodoPago();
        metodoPago.setMetodoPago(request.getMetodoPago());

        return mapearAResponse(metodoPagoRepository.save(metodoPago));
    }

    @Override
    @Transactional(readOnly = true)
    public MetodoPagoResponseDTO obtenerPorId(Integer id) {
        MetodoPago metodoPago = metodoPagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado con ID: " + id));
        return mapearAResponse(metodoPago);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetodoPagoResponseDTO> listarTodos() {
        return metodoPagoRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MetodoPagoResponseDTO actualizar(Integer id, MetodoPagoUpdateRequestDTO request) {
        MetodoPago existente = metodoPagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado con ID: " + id));

        // Validar que el nuevo nombre no choque con otro registro
        metodoPagoRepository.findByMetodoPagoIgnoreCase(request.getMetodoPago())
                .ifPresent(metodo -> {
                    if (!metodo.getIdMetodoPago().equals(id)) {
                        throw new RuntimeException("Ya existe otro método de pago con el nombre '" + request.getMetodoPago() + "'.");
                    }
                });

        existente.setMetodoPago(request.getMetodoPago());
        return mapearAResponse(metodoPagoRepository.save(existente));
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        MetodoPago existente = metodoPagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado con ID: " + id));

        // Postgres bloqueará la eliminación si ya hay ventas registradas con este método
        metodoPagoRepository.delete(existente);
    }

    private MetodoPagoResponseDTO mapearAResponse(MetodoPago metodoPago) {
        return MetodoPagoResponseDTO.builder()
                .idMetodoPago(metodoPago.getIdMetodoPago())
                .metodoPago(metodoPago.getMetodoPago())
                .build();
    }
}