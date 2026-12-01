package pe.edu.unasam.app.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.ContratosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ContratosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ContratosResponseDTO;
import pe.edu.unasam.app.entity.*;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.CargosRepository;
import pe.edu.unasam.app.repository.ColaboradoresRepository;
import pe.edu.unasam.app.repository.ContratosRepository;
import pe.edu.unasam.app.service.ContratosService;

import java.time.Period;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratosServiceImpl implements ContratosService {

    private final ContratosRepository contratosRepository;
    private final CargosRepository cargosRepository;
    private final ColaboradoresRepository colaboradoresRepository;
    private final ReglasContrato reglasContrato;

    @Override
    public ContratosResponseDTO registrar(ContratosRequestDTO dto) {
        // 1. Validar que el colaborador existe
        Colaboradores colaborador = colaboradoresRepository.findById(dto.getIdColaborador())
                .orElseThrow(() -> new RecursoNoEncontradoExeption(
                        "Colaborador no encontrado con id: " + dto.getIdColaborador()));

        // 2. Validar cargo
        Cargos cargo = cargosRepository.findById(dto.getIdCargo())
                .orElseThrow(() -> new RecursoNoEncontradoExeption(
                        "Cargo no encontrado con id: " + dto.getIdCargo()));

        // 4. Regla: no permitir solapamiento de fechas
        if (contratosRepository.existeSolapamiento(
                dto.getIdColaborador(), dto.getFechaInicio(), dto.getFechaFin(), -1L)) {
            throw new ReglaDeNegocioExeption(
                    "El colaborador ya tiene un contrato que se solapa con esas fechas");
        }

        // 5. Construir: el estado sale de las fechas (o Despedido/Renunciado si lo piden)
        Contratos contrato = Contratos.builder()
                .fechaInicio(dto.getFechaInicio())
                .fechaFin(dto.getFechaFin())
                .cargo(cargo)
                .colaborador(colaborador)
                .build();
        reglasContrato.aplicarEstado(contrato, dto.getIdEstadoContrato());

        Contratos guardado = contratosRepository.save(contrato);
        // El contrato nuevo es el más reciente: su cargo define el rol del usuario
        reglasContrato.sincronizarRolUsuario(colaborador.getIdtercero(), cargo);
        return toResponse(guardado);
    }



    @Override
    public ContratosResponseDTO obtener(Long idcontrato) {
        Contratos c = contratosRepository.findById(idcontrato)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Contrato no encontrado: " + idcontrato));
        return toResponse(c);
    }



    @Override
    public List<ContratosResponseDTO> listar() {
        return contratosRepository.listarConDetalle().stream().map(this::toResponse).toList();
    }





    @Override
    public ContratosResponseDTO actualizar(Long idcontrato, ContratosUpdateRequestDTO dto) {
        Contratos contrato = contratosRepository.findById(idcontrato)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Contrato no encontrado: " + idcontrato));

        if (dto.getFechaInicio() != null) contrato.setFechaInicio(dto.getFechaInicio());
        if (dto.getFechaFin() != null) contrato.setFechaFin(dto.getFechaFin());

        // Se valida el rango que queda (puede venir solo una de las dos fechas)
        if (contrato.getFechaInicio() != null && contrato.getFechaFin() != null
                && contrato.getFechaFin().isBefore(contrato.getFechaInicio()))
            throw new ReglaDeNegocioExeption("La fecha de fin (" + contrato.getFechaFin()
                    + ") no puede ser anterior a la de inicio (" + contrato.getFechaInicio() + ").");

        // Validar solapamiento con las nuevas fechas (excluyendo el actual)
        if (contratosRepository.existeSolapamiento(
                contrato.getColaborador().getIdtercero(),
                contrato.getFechaInicio(),
                contrato.getFechaFin(),
                idcontrato)) {
            throw new ReglaDeNegocioExeption(
                    "Las fechas se solapan con otro contrato del mismo colaborador");
        }

        if (dto.getIdCargo() != null) {
            Cargos cargo = cargosRepository.findById(dto.getIdCargo())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption(
                            "Cargo no encontrado: " + dto.getIdCargo()));
            contrato.setCargo(cargo);
        }

        // Estado: Despedido/Renunciado si lo piden (cierra el contrato hoy);
        // si no, Activo o Finalizado según las fechas
        reglasContrato.aplicarEstado(contrato, dto.getIdEstadoContrato());

        Contratos guardado = contratosRepository.save(contrato);
        // Si es el contrato más reciente, su cargo define el rol del usuario
        Long idColaborador = contrato.getColaborador().getIdtercero();
        boolean esActual = reglasContrato.contratoActual(idColaborador)
                .map(c -> c.getIdContrato().equals(idcontrato)).orElse(false);
        if (esActual) reglasContrato.sincronizarRolUsuario(idColaborador, contrato.getCargo());
        return toResponse(guardado);
    }



    private ContratosResponseDTO toResponse(Contratos c) {

        // 🔑 Unproxy: el colaborador viene como proxy LAZY
        Colaboradores colab = (Colaboradores) Hibernate.unproxy(c.getColaborador());
        Terceros t = (Terceros) Hibernate.unproxy(colab.getTercero());

        String nombreColaborador = t instanceof Personas p
                ? String.format("%s %s, %s", p.getApellidoPa(), p.getApellidoMa(), p.getNombres())
                : (t instanceof Empresas e ? e.getRazonSocial() : "");

        Integer duracionMeses = (c.getFechaInicio() != null && c.getFechaFin() != null)
                ? (int) Period.between(c.getFechaInicio(), c.getFechaFin()).toTotalMonths()
                : null;

        // Estado real de hoy (Activo/Finalizado por fechas, o Despedido/Renunciado)
        String estado = ReglasContrato.estadoEfectivo(c);
        Boolean vigente = ReglasContrato.ACTIVO.equals(estado);

        return ContratosResponseDTO.builder()
                .idcontrato(c.getIdContrato())
                .fechaInicio(c.getFechaInicio())
                .fechaFin(c.getFechaFin())
                .estadoContrato(estado)
                .idEstadoContrato(c.getEstadoContrato() != null ? c.getEstadoContrato().getIdEstadoContrato() : null)
                .cargo(c.getCargo() != null ? c.getCargo().getCargo() : null)
                .idCargo(c.getCargo() != null ? c.getCargo().getIdCargo() : null)
                .idColaborador(colab.getIdtercero())
                .nombreColaborador(nombreColaborador)
                .duracionMeses(duracionMeses)
                .vigente(vigente)
                .build();
    }

}
