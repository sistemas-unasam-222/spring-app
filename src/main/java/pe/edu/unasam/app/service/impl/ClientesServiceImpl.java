package pe.edu.unasam.app.service.impl;

import java.util.Optional;
import pe.edu.unasam.app.service.TerceroService;
import pe.edu.unasam.app.repository.PersonaRepository;
import pe.edu.unasam.app.repository.EmpresasRepository;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.dto.request.PersonasRequestDTO;
import pe.edu.unasam.app.dto.request.EmpresasRequestDTO;
import pe.edu.unasam.app.dto.request.ClienteRapidoRequestDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.ClientesRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ClientesUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ClientesResponseDTO;
import pe.edu.unasam.app.entity.Clientes;
import pe.edu.unasam.app.entity.Empresas;
import pe.edu.unasam.app.entity.Personas;
import pe.edu.unasam.app.entity.Terceros;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.repository.ClientesRepository;
import pe.edu.unasam.app.repository.TercerosRespository;
import pe.edu.unasam.app.service.ClientesService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional

public class ClientesServiceImpl implements ClientesService {

    private final ClientesRepository clientesRepository;
    private final TercerosRespository tercerosRespository;
    private final PersonaRepository personaRepository;
    private final EmpresasRepository empresasRepository;
    private final TerceroService terceroService;

    // "Cliente varios": cliente genérico para ventas sin DNI
    public static final String DNI_CLIENTE_VARIOS = "00000000";

    @Override
    public ClientesResponseDTO guardarCliente(ClientesRequestDTO clientesRequestDTO) {

        if (clientesRepository.existsById(clientesRequestDTO.getIdtercero()))
            throw new RecursoDuplicadoExeption("El tercero ya es Cliente: " + clientesRequestDTO.getIdtercero());

        Terceros terceros = tercerosRespository.findById(clientesRequestDTO.getIdtercero())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("No se encontro tercero con id: " + clientesRequestDTO.getIdtercero()));

        Clientes clientes = Clientes.builder()
                .tercero(terceros)
                .historial(clientesRequestDTO.getHistorial() != null ? clientesRequestDTO.getHistorial() : 0)
                .build();

        return toResponseClientes(clientesRepository.save(clientes));
    }


    @Override
    public ClientesResponseDTO buscarPorId(Long idTercero) {
        Clientes clientes = clientesRepository.findById(idTercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Cliente no encontrado: " + idTercero));
        return toResponseClientes(clientes);
    }


    @Override
    public ClientesResponseDTO buscarPorDocumento(String documento) {
        String doc = documento == null ? "" : documento.trim();
        Clientes clientes = buscarTerceroPorDocumento(doc)
                .flatMap(t -> clientesRepository.findById(t.getIdtercero()))
                .orElseThrow(() -> new RecursoNoEncontradoExeption("No hay un cliente con documento: " + doc));
        return toResponseClientes(clientes);
    }

    @Override
    public ClientesResponseDTO registroRapido(ClienteRapidoRequestDTO request) {
        String doc = request.getDocumento().trim();

        // Si el documento ya existe (por ejemplo, es proveedor), se reutiliza
        Long idTercero = buscarTerceroPorDocumento(doc)
                .map(Terceros::getIdtercero)
                .orElseGet(() -> crearTercero(request));

        // Si ya era cliente se devuelve tal cual: así "Registrar y usar" nunca falla
        return clientesRepository.findById(idTercero)
                .map(this::toResponseClientes)
                .orElseGet(() -> toResponseClientes(crearCliente(idTercero)));
    }

    @Override
    public ClientesResponseDTO obtenerClienteVarios() {
        Long idTercero = personaRepository.findByDni(DNI_CLIENTE_VARIOS)
                .map(Terceros::getIdtercero)
                .orElseGet(() -> terceroService.crearPersona(PersonasRequestDTO.builder()
                        .dni(DNI_CLIENTE_VARIOS)
                        .apellidoPa("CLIENTE")
                        .apellidoMa("0")
                        .nombres("VARIOS")
                        .build()).getIdTercero());

        return clientesRepository.findById(idTercero)
                .map(this::toResponseClientes)
                .orElseGet(() -> toResponseClientes(crearCliente(idTercero)));
    }

    private Optional<Terceros> buscarTerceroPorDocumento(String doc) {
        if (doc.length() == 8) return personaRepository.findByDni(doc).map(p -> p);
        if (doc.length() == 11) return empresasRepository.findByRuc(doc).map(e -> e);
        return Optional.empty();
    }

    private Long crearTercero(ClienteRapidoRequestDTO r) {
        if (r.getDocumento().trim().length() == 11) {
            return terceroService.crearEmpresa(EmpresasRequestDTO.builder()
                    .ruc(r.getDocumento().trim())
                    .razonSocial(r.getNombres().trim())
                    .celular(r.getCelular())
                    .correo(r.getCorreo())
                    .direccion(r.getDireccion())
                    .build()).getIdTercero();
        }
        if (r.getApellidoPa() == null || r.getApellidoPa().isBlank()
                || r.getApellidoMa() == null || r.getApellidoMa().isBlank())
            throw new ReglaDeNegocioExeption("Los apellidos paterno y materno son obligatorios para una persona.");

        return terceroService.crearPersona(PersonasRequestDTO.builder()
                .dni(r.getDocumento().trim())
                .nombres(r.getNombres().trim())
                .apellidoPa(r.getApellidoPa().trim())
                .apellidoMa(r.getApellidoMa().trim())
                .celular(r.getCelular())
                .correo(r.getCorreo())
                .direccion(r.getDireccion())
                .build()).getIdTercero();
    }

    private Clientes crearCliente(Long idTercero) {
        Terceros terceros = tercerosRespository.findById(idTercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("No se encontro tercero con id: " + idTercero));
        return clientesRepository.save(Clientes.builder().tercero(terceros).historial(0).build());
    }

    @Override
    public List<ClientesResponseDTO> listarClientes() {
        return clientesRepository.listarConTercero().stream().map(this::toResponseClientes).toList();
    }

    @Override
    public ClientesResponseDTO actualizarCliente(Long idTercero, ClientesUpdateRequestDTO clientesUpdateRequestDTO) {
        Clientes clientes = clientesRepository.findById(idTercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Cliente no encontrado: " + idTercero));

        if (clientesUpdateRequestDTO.getHistorial() != null) clientes.setHistorial(clientesUpdateRequestDTO.getHistorial());

        return toResponseClientes(clientesRepository.save(clientes));
    }


    private ClientesResponseDTO toResponseClientes(Clientes clientes) {

        Terceros terceros = (Terceros) Hibernate.unproxy(clientes.getTercero());

        String nombre = terceros instanceof Personas personas
                ? String.format("%s %s, %s", personas.getApellidoPa(), personas.getApellidoMa(), personas.getNombres())
                : (terceros instanceof Empresas e ? e.getRazonSocial() : "");

        ClientesResponseDTO.ClientesResponseDTOBuilder respuesta = ClientesResponseDTO.builder()
                .idtercero(clientes.getIdtercero())
                .nombreCompleto(nombre)
                .correo(terceros.getCorreo())
                .celular(terceros.getCelular())
                .direccion(terceros.getDireccion())
                .historial(clientes.getHistorial())
                .categoriaCliente(calcularCategoria(clientes.getHistorial()));

        if (terceros instanceof Personas p) {
            respuesta.numeroDocumento(p.getDni())
                    .nombres(p.getNombres())
                    .apellidoPa(p.getApellidoPa())
                    .apellidoMa(p.getApellidoMa());
        } else if (terceros instanceof Empresas e) {
            respuesta.numeroDocumento(e.getRuc()).nombres(e.getRazonSocial());
        }
        return respuesta.build();
    }

    private String calcularCategoria(Integer historial) {
        if (historial == null) return "NUEVO";
        if (historial == 0) return "NUEVO";
        if (historial <= 5) return "FRECUENTE";
        return "VIP";
    }
}
