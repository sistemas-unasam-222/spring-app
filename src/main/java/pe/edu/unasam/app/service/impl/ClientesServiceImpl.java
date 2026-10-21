package pe.edu.unasam.app.service.impl;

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

        return ClientesResponseDTO.builder()
                .idtercero(clientes.getIdtercero())
                .nombreCompleto(nombre)
                .correo(terceros.getCorreo())
                .celular(terceros.getCelular())
                .historial(clientes.getHistorial())
                .categoriaCliente(calcularCategoria(clientes.getHistorial()))
                .build();
    }

    private String calcularCategoria(Integer historial) {
        if (historial == null) return "NUEVO";
        if (historial == 0) return "NUEVO";
        if (historial <= 5) return "FRECUENTE";
        return "VIP";
    }
}
