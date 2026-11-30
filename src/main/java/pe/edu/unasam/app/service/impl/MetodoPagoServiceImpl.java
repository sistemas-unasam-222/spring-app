package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.util.Estados;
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
        if (metodoPagoRepository.existsByMetodoPagoIgnoreCase(request.getMetodoPago().trim())) {
            throw new RecursoDuplicadoExeption("El método de pago '" + request.getMetodoPago().trim() + "' ya existe.");
        }

        MetodoPago metodoPago = new MetodoPago();
        metodoPago.setMetodoPago(request.getMetodoPago().trim());

        return mapearAResponse(metodoPagoRepository.save(metodoPago));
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
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Método de pago no encontrado con ID: " + id));

        // Validar que el nuevo nombre no choque con otro registro
        metodoPagoRepository.findByMetodoPagoIgnoreCase(request.getMetodoPago().trim())
                .ifPresent(metodo -> {
                    if (!metodo.getIdMetodoPago().equals(id)) {
                        throw new RecursoDuplicadoExeption("Ya existe otro método de pago con el nombre '" + request.getMetodoPago().trim() + "'.");
                    }
                });

        // El arqueo reconoce el efectivo por su nombre (lo que entra al cajón):
        // si "Efectivo" dejara de decir "efectivo", el esperado en caja de
        // todos los turnos saldría mal
        if (Estados.normalizar(existente.getMetodoPago()).contains("efectivo")
                && !Estados.normalizar(request.getMetodoPago()).contains("efectivo"))
            throw new ReglaDeNegocioExeption("El método de pago en efectivo debe seguir conteniendo la palabra "
                    + "'Efectivo' en su nombre: el arqueo de caja lo usa para calcular el dinero del cajón.");

        existente.setMetodoPago(request.getMetodoPago().trim());
        return mapearAResponse(metodoPagoRepository.save(existente));
    }

    private MetodoPagoResponseDTO mapearAResponse(MetodoPago metodoPago) {
        return MetodoPagoResponseDTO.builder()
                .idMetodoPago(metodoPago.getIdMetodoPago())
                .metodoPago(metodoPago.getMetodoPago())
                .build();
    }
}