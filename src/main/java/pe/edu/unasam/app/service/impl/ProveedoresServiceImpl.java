package pe.edu.unasam.app.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.ProveedoresRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ProveedorRequestUpdateDTO;
import pe.edu.unasam.app.dto.response.ProveedoresResponseDTO;
import pe.edu.unasam.app.entity.Empresas;
import pe.edu.unasam.app.entity.Personas;
import pe.edu.unasam.app.entity.Proveedores;
import pe.edu.unasam.app.entity.Terceros;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.repository.ProveedoresRespository;
import pe.edu.unasam.app.repository.TercerosRespository;
import pe.edu.unasam.app.service.ProveedoresService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProveedoresServiceImpl implements ProveedoresService {

    private final ProveedoresRespository proveedoresRespository;
    private final TercerosRespository tercerosRespository;

    @Override
    public ProveedoresResponseDTO registrar(ProveedoresRequestDTO proveedoresRequestDTO) {
        if (proveedoresRespository.existsById(proveedoresRequestDTO.getIdtercero()))
            throw new RecursoDuplicadoExeption("El tercero ya es proveedor");

        Terceros terceros = tercerosRespository.findById(proveedoresRequestDTO.getIdtercero())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tercero no encontrado: " + proveedoresRequestDTO.getIdtercero()));

        Proveedores proveedores = Proveedores.builder()
                .tercero(terceros)
                .paginaWeb(proveedoresRequestDTO.getPaginaWeb())
                .build();

        return toResponseProveedores(proveedoresRespository.save(proveedores));
    }


    @Override
    public ProveedoresResponseDTO obtener(Long idtercero) {
        Proveedores proveedores = proveedoresRespository.findById(idtercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Proveedor no encontrado: " + idtercero));
        return toResponseProveedores(proveedores);

    }

    @Override
    public List<ProveedoresResponseDTO> listar() {
        return proveedoresRespository.findAll().stream().map(this::toResponseProveedores).toList();
    }

    @Override
    public ProveedoresResponseDTO actualizar(Long idtercero, ProveedorRequestUpdateDTO proveedorRequestUpdateDTO) {
        Proveedores proveedores = proveedoresRespository.findById(idtercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Proveedor no encontrado: " + idtercero));

        if (proveedorRequestUpdateDTO.getPaginaWeb() != null) proveedores.setPaginaWeb(proveedorRequestUpdateDTO.getPaginaWeb());

        return toResponseProveedores(proveedoresRespository.save(proveedores));

    }

    private ProveedoresResponseDTO toResponseProveedores(Proveedores proveedores) {

        Terceros terceros = (Terceros) Hibernate.unproxy(proveedores.getTercero());

        String razonSocial = terceros instanceof Empresas empresas ? empresas.getRazonSocial()
                : (terceros instanceof Personas personas ? personas.getNombres() + " " + personas.getApellidoPa() : "");
        String ruc = terceros instanceof Empresas empresas ? empresas.getRuc() : null;

        return ProveedoresResponseDTO.builder()
                .idtercero(proveedores.getIdtercero())
                .razonSocial(razonSocial)
                .ruc(ruc)
                .correo(terceros.getCorreo())
                .celular(terceros.getCelular())
                .paginaWeb(proveedores.getPaginaWeb())
                .build();

    }
}
