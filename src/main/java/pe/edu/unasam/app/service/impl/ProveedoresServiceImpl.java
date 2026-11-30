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
import pe.edu.unasam.app.repository.ComprasRepository;
import pe.edu.unasam.app.repository.ProveedoresRepository;
import pe.edu.unasam.app.repository.TercerosRespository;
import pe.edu.unasam.app.service.ProveedoresService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProveedoresServiceImpl implements ProveedoresService {

    private final ProveedoresRepository proveedoresRepository;
    private final TercerosRespository tercerosRespository;
    private final ComprasRepository comprasRepository;

    @Override
    public ProveedoresResponseDTO registrar(ProveedoresRequestDTO proveedoresRequestDTO) {
        if (proveedoresRepository.existsById(proveedoresRequestDTO.getIdtercero()))
            throw new RecursoDuplicadoExeption("El tercero ya es proveedor");

        Terceros terceros = tercerosRespository.findById(proveedoresRequestDTO.getIdtercero())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tercero no encontrado: " + proveedoresRequestDTO.getIdtercero()));

        Proveedores proveedores = Proveedores.builder()
                .tercero(terceros)
                .paginaWeb(proveedoresRequestDTO.getPaginaWeb())
                .build();

        // Recién registrado: todavía no tiene compras
        return toResponseProveedores(proveedoresRepository.save(proveedores), 0);
    }


    @Override
    public ProveedoresResponseDTO obtener(Long idtercero) {
        Proveedores proveedores = proveedoresRepository.findById(idtercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Proveedor no encontrado: " + idtercero));
        return toResponseProveedores(proveedores, (int) comprasRepository.countByProveedor_Idtercero(idtercero));

    }

    @Override
    public List<ProveedoresResponseDTO> listar() {
        // Una sola consulta para contar las compras de todos los proveedores
        Map<Long, Long> compras = comprasRepository.contarPorProveedor().stream()
                .collect(Collectors.toMap(f -> (Long) f[0], f -> (Long) f[1]));
        return proveedoresRepository.listarConTercero().stream()
                .map(p -> toResponseProveedores(p, compras.getOrDefault(p.getIdtercero(), 0L).intValue()))
                .toList();
    }

    @Override
    public ProveedoresResponseDTO actualizar(Long idtercero, ProveedorRequestUpdateDTO proveedorRequestUpdateDTO) {
        Proveedores proveedores = proveedoresRepository.findById(idtercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Proveedor no encontrado: " + idtercero));

        if (proveedorRequestUpdateDTO.getPaginaWeb() != null) proveedores.setPaginaWeb(proveedorRequestUpdateDTO.getPaginaWeb());

        return toResponseProveedores(proveedoresRepository.save(proveedores),
                (int) comprasRepository.countByProveedor_Idtercero(idtercero));

    }

    private ProveedoresResponseDTO toResponseProveedores(Proveedores proveedores, int cantidadCompras) {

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
                .cantidadCompras(cantidadCompras)
                .build();

    }
}
