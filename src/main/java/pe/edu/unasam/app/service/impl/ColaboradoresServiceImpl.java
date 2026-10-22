package pe.edu.unasam.app.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.ColaboradoresRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ColaboradoresUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ColaboradoresResponseDTO;
import pe.edu.unasam.app.entity.Colaboradores;
import pe.edu.unasam.app.entity.Empresas;
import pe.edu.unasam.app.entity.Personas;
import pe.edu.unasam.app.entity.Terceros;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.repository.ColaboradoresRepository;
import pe.edu.unasam.app.repository.TercerosRespository;
import pe.edu.unasam.app.service.ColaboradoresService;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional

public class ColaboradoresServiceImpl implements ColaboradoresService {

    private final ColaboradoresRepository colaboradoresRepository;
    private final TercerosRespository tercerosRespository;


    @Override
    public ColaboradoresResponseDTO registrarColaborador(ColaboradoresRequestDTO colaboradoresRequestDTO) {

        if (colaboradoresRepository.existsById(colaboradoresRequestDTO.getIdtercero()))
            throw new RecursoDuplicadoExeption("El tercero ya es un colaborador con id: " + colaboradoresRequestDTO.getIdtercero());

        Terceros terceros = tercerosRespository.findById(colaboradoresRequestDTO.getIdtercero())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tercero no encontrado con id: " + colaboradoresRequestDTO.getIdtercero()));

        Colaboradores colaboradores = Colaboradores.builder()
                .tercero(terceros)
                .fechaIngreso(colaboradoresRequestDTO.getFechaIngreso())
                .build();

        return toResponseColaboradores(colaboradoresRepository.save(colaboradores));
    }

    @Override

    public ColaboradoresResponseDTO buscarColaboradorPorId(Long idTercero) {

        Colaboradores colaboradores = colaboradoresRepository.findById(idTercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Colaborador no enconatrado con id: " + idTercero));

        return toResponseColaboradores(colaboradores);
    }

    @Override
    public List<ColaboradoresResponseDTO> listarColaboradores() {
        return colaboradoresRepository.listarConTercero().stream().map(this::toResponseColaboradores).toList();
    }

        @Override
        public ColaboradoresResponseDTO actualizarColaborador(Long idTercero, ColaboradoresUpdateRequestDTO colaboradoresUpdateRequestDTO) {

            Colaboradores colaboradores = colaboradoresRepository.findById(idTercero)
                    .orElseThrow(() -> new RecursoNoEncontradoExeption("Colaborador no enconatrado con id: " + idTercero));

            if (colaboradoresUpdateRequestDTO.getFechaIngreso() != null)
                colaboradores.setFechaIngreso(colaboradoresUpdateRequestDTO.getFechaIngreso());

            return toResponseColaboradores(colaboradoresRepository.save(colaboradores));
        }

        // mapeo
        private ColaboradoresResponseDTO toResponseColaboradores(Colaboradores colaboradores){

            Terceros terceros = (Terceros) Hibernate.unproxy(colaboradores.getTercero());

            String nombre = terceros instanceof Personas personas
                    ? String.format("%s %s, %s", personas.getApellidoPa(), personas.getApellidoMa(), personas.getNombres())
                    : (terceros instanceof Empresas empresas ? empresas.getRazonSocial() : "");

            Integer antiguedad = colaboradores.getFechaIngreso() != null
                    ? Period.between(colaboradores.getFechaIngreso(), LocalDate.now()).getYears()
                    : null ;

            return ColaboradoresResponseDTO.builder()
                    .idtercero(colaboradores.getIdtercero())
                    .nombreCompleto(nombre)
                    .correo(terceros.getCorreo())
                    .celular(terceros.getCelular())
                    .fechaIngreso(colaboradores.getFechaIngreso())
                    .aniosAntiguedad(antiguedad)
                    .build();

        }

}
