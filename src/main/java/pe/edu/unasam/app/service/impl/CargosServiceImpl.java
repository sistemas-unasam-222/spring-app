package pe.edu.unasam.app.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.CargosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.CargosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.CargosResponseDTO;
import pe.edu.unasam.app.entity.Cargos;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.util.Estados;
import pe.edu.unasam.app.repository.CargosRepository;
import pe.edu.unasam.app.service.CargosService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CargosServiceImpl implements CargosService {

    private final CargosRepository cargosRepository;

    @Override
    public CargosResponseDTO registrar(CargosRequestDTO dto) {
        if (cargosRepository.existsByCargo(dto.getCargo()))
            throw new RecursoDuplicadoExeption("Ya existe el cargo: " + dto.getCargo());

        Cargos c = Cargos.builder().cargo(dto.getCargo()).build();
        return toResponse(cargosRepository.save(c));
    }

    @Override
    public CargosResponseDTO obtener(Integer id) {
        return toResponse(cargosRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Cargo no encontrado: " + id)));
    }

    @Override
    public List<CargosResponseDTO> listar() {
        return cargosRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public CargosResponseDTO actualizar(Integer id, CargosUpdateRequestDTO dto) {
        Cargos c = cargosRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Cargo no encontrado: " + id));

        // El cargo del dueño del negocio es fijo: no se edita
        if (Estados.normalizar(c.getCargo()).equals("dueno"))
            throw new ReglaDeNegocioExeption("El cargo Dueño no se puede editar.");

        if (dto.getCargo() != null) {
            String cargo = dto.getCargo().trim();
            if (cargo.isEmpty())
                throw new ReglaDeNegocioExeption("El nombre del cargo no puede quedar vacío.");
            // Cambiar solo mayúsculas del propio cargo no es un duplicado
            if (!c.getCargo().equalsIgnoreCase(cargo) && cargosRepository.existsByCargo(cargo))
                throw new RecursoDuplicadoExeption("Ya existe el cargo: " + cargo);
            c.setCargo(cargo);
        }

        return toResponse(cargosRepository.save(c));
    }


    private CargosResponseDTO toResponse(Cargos c) {
        return CargosResponseDTO.builder()
                .idcargo(c.getIdCargo())
                .cargo(c.getCargo())
                .build();
    }
}