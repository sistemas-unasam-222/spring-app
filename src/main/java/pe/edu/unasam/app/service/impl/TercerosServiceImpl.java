package pe.edu.unasam.app.service.impl;

import java.util.stream.Collectors;
import java.util.Map;
import pe.edu.unasam.app.entity.Usuarios;
import pe.edu.unasam.app.entity.Proveedores;
import pe.edu.unasam.app.entity.Colaboradores;
import pe.edu.unasam.app.entity.Clientes;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.EmpresasRequestDTO;
import pe.edu.unasam.app.dto.request.PersonasRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.EmpresasUpdateRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.PersonasUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.EmpresasResponseDTO;
import pe.edu.unasam.app.dto.response.PersonasResponseDTO;
import pe.edu.unasam.app.dto.response.TercerosResponseDTO;
import pe.edu.unasam.app.entity.Empresas;
import pe.edu.unasam.app.entity.Personas;
import pe.edu.unasam.app.entity.Terceros;
import pe.edu.unasam.app.entity.TipoEntidad;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.repository.*;
import pe.edu.unasam.app.service.TerceroService;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class TercerosServiceImpl implements TerceroService {


    private final TercerosRespository tercerosRespository;
    private final PersonaRepository personaRepository;
    private final EmpresasRepository empresasRepository;
    private final TipoEntidadRepository tipoEntidadRepository;
    private final ClientesRepository clientesRepository;
    private final ColaboradoresRepository colaboradoresRepository;
    private final ProveedoresRepository proveedoresRepository;
    private final UsuariosRespository usuariosRespository;

    private static final int ID_TIPO_NATURAL = 1;
    private static final int ID_TIPO_JURIDICA = 2;

    @Override
    public TercerosResponseDTO crearPersona(PersonasRequestDTO personasRequestDTO) {
        if (personaRepository.existsByDni(personasRequestDTO.getDni()))
            throw new RecursoDuplicadoExeption("Ya existe una persona con dni: " + personasRequestDTO.getDni());
        String correoPersona = vacioANull(personasRequestDTO.getCorreo());
        if (correoPersona != null && tercerosRespository.existsByCorreo(correoPersona))
            throw new RecursoDuplicadoExeption("Ya existe un tercero con el correo: " + correoPersona);

        TipoEntidad tipoEntidad = tipoEntidadRepository.findById(ID_TIPO_NATURAL)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tipo de entidad no Existe"));

        Personas persona = Personas.builder()
                .correo(correoPersona)
                .celular(vacioANull(personasRequestDTO.getCelular()))
                .direccion(vacioANull(personasRequestDTO.getDireccion()))
                .tipoEntidad(tipoEntidad)
                .dni(personasRequestDTO.getDni())
                .apellidoPa(personasRequestDTO.getApellidoPa())
                .apellidoMa(personasRequestDTO.getApellidoMa())
                .nombres(personasRequestDTO.getNombres())
                .build();

        Personas personaGuradada = personaRepository.save(persona);
        return toTercerosResponseDTO(personaGuradada);
    }

    @Override
    public TercerosResponseDTO crearEmpresa(EmpresasRequestDTO empresasRequestDTO) {
        if (empresasRepository.existsByRuc(empresasRequestDTO.getRuc()))
            throw new RecursoDuplicadoExeption("Ya existe una empresa con ruc: " + empresasRequestDTO.getRuc());

        String correoEmpresa = vacioANull(empresasRequestDTO.getCorreo());
        if (correoEmpresa != null && tercerosRespository.existsByCorreo(correoEmpresa))
            throw new RecursoDuplicadoExeption("Ya existe un tercero con correo: " + correoEmpresa);

        TipoEntidad tipoEntidad = tipoEntidadRepository.findById(ID_TIPO_JURIDICA)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tipo de entidad no Existe"));

        Empresas empresas = Empresas.builder()
                .correo(correoEmpresa)
                .celular(vacioANull(empresasRequestDTO.getCelular()))
                .direccion(vacioANull(empresasRequestDTO.getDireccion()))
                .tipoEntidad(tipoEntidad)
                .ruc(empresasRequestDTO.getRuc())
                .razonSocial(empresasRequestDTO.getRazonSocial())
                .build();

        Empresas empresaGurdada = empresasRepository.save(empresas);
        return toTercerosResponseDTO(empresaGurdada);
    }


    @Override
    public TercerosResponseDTO buscarTerceroPorId(Long idTercero) {
        Terceros tercero = tercerosRespository.findById(idTercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tercero no encontrado."));
        return toTercerosResponseDTO(tercero);
    }

    @Override
    public List<TercerosResponseDTO> listarTerceros() {
        // Primero los terceros: si los roles se cargaran antes, Hibernate dejaría
        // proxies genéricos de Terceros y se perderían los datos de Personas/Empresas.
        List<Terceros> terceros = tercerosRespository.listarConTipoEntidad();

        // Se cargan todos los roles de una vez (4 consultas en total) en lugar
        // de buscar cliente/colaborador/proveedor/usuario por cada tercero.
        Map<Long, Clientes> clientes = clientesRepository.findAll().stream()
                .collect(Collectors.toMap(Clientes::getIdtercero, c -> c));
        Map<Long, Colaboradores> colaboradores = colaboradoresRepository.findAll().stream()
                .collect(Collectors.toMap(Colaboradores::getIdtercero, c -> c));
        Map<Long, Proveedores> proveedores = proveedoresRepository.findAll().stream()
                .collect(Collectors.toMap(Proveedores::getIdtercero, p -> p));
        Map<Long, Usuarios> usuarios = usuariosRespository.listarConRol().stream()
                .collect(Collectors.toMap(Usuarios::getIdtercero, u -> u));

        return terceros.stream()
                .map(t -> toTercerosResponseDTO(t,
                        clientes.get(t.getIdtercero()),
                        colaboradores.get(t.getIdtercero()),
                        proveedores.get(t.getIdtercero()),
                        usuarios.get(t.getIdtercero())))
                .toList();
    }

    @Override
    public List<PersonasResponseDTO> listarPersonas() {
        return personaRepository.findAll().stream().map(this::toPersonaResponseDTO).toList();
    }

    @Override
    public List<EmpresasResponseDTO> listarEmpresas() {
        return empresasRepository.findAll().stream().map(this::toEmpresaResponseDTO).toList();
    }



    @Override
    public PersonasResponseDTO actualizarPersona(Long idTercero, PersonasUpdateRequestDTO personasUpdateRequestDTO) {
        Personas personas = personaRepository.findById(idTercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Persona no encontrada: " + idTercero));

        if (personasUpdateRequestDTO.getCorreo() != null){
            String nuevoCorreo = vacioANull(personasUpdateRequestDTO.getCorreo());
            if (nuevoCorreo != null && !Objects.equals(personas.getCorreo(), nuevoCorreo) && tercerosRespository.existsByCorreo(nuevoCorreo))
                    throw new RecursoDuplicadoExeption("Ya existe un tercero con correo: " + nuevoCorreo);

            personas.setCorreo(nuevoCorreo);
        }

        if (personasUpdateRequestDTO.getCelular() != null) personas.setCelular(vacioANull(personasUpdateRequestDTO.getCelular()));
        if (personasUpdateRequestDTO.getDireccion() != null) personas.setDireccion(vacioANull(personasUpdateRequestDTO.getDireccion()));
        if (personasUpdateRequestDTO.getApellidoPa() != null) personas.setApellidoPa(personasUpdateRequestDTO.getApellidoPa());
        if (personasUpdateRequestDTO.getApellidoMa() != null) personas.setApellidoMa(personasUpdateRequestDTO.getApellidoMa());
        if (personasUpdateRequestDTO.getNombres() != null) personas.setNombres(personasUpdateRequestDTO.getNombres());

        Personas personaActualizada = personaRepository.save(personas);
        return toPersonaResponseDTO(personaActualizada);
    }



    @Override
    public EmpresasResponseDTO actualizarEmpresa(Long idTercero, EmpresasUpdateRequestDTO empresasUpdateRequestDTO) {
        Empresas empresas = empresasRepository.findById(idTercero)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Empresa no encontrada: " + idTercero));

        if (empresasUpdateRequestDTO.getCorreo() != null){
            String nuevoCorreo = vacioANull(empresasUpdateRequestDTO.getCorreo());
            if (nuevoCorreo != null && !Objects.equals(empresas.getCorreo(), nuevoCorreo) && tercerosRespository.existsByCorreo(nuevoCorreo))
                throw new RecursoDuplicadoExeption("Ya existe un tercero con correo: " + nuevoCorreo);

            empresas.setCorreo(nuevoCorreo);
        }

        if (empresasUpdateRequestDTO.getCelular() != null) empresas.setCelular(vacioANull(empresasUpdateRequestDTO.getCelular()));
        if (empresasUpdateRequestDTO.getDireccion() != null) empresas.setDireccion(vacioANull(empresasUpdateRequestDTO.getDireccion()));
        if (empresasUpdateRequestDTO.getRazonSocial() != null) empresas.setRazonSocial(empresasUpdateRequestDTO.getRazonSocial());

        Empresas empresaActualizada = empresasRepository.save(empresas);
        return toEmpresaResponseDTO(empresaActualizada);
    }




    private TercerosResponseDTO toTercerosResponseDTO(Terceros terceros) {
        Long id = terceros.getIdtercero();
        return toTercerosResponseDTO(terceros,
                clientesRepository.findById(id).orElse(null),
                colaboradoresRepository.findById(id).orElse(null),
                proveedoresRepository.findById(id).orElse(null),
                usuariosRespository.findById(id).orElse(null));
    }

    private TercerosResponseDTO toTercerosResponseDTO(Terceros terceros, Clientes clientes,
                                                      Colaboradores colaboradores, Proveedores proveedores,
                                                      Usuarios usuarios) {
        TercerosResponseDTO.TercerosResponseDTOBuilder buil = TercerosResponseDTO.builder()
                .idTercero(terceros.getIdtercero())
                .correo(terceros.getCorreo())
                .celular(terceros.getCelular())
                .direccion(terceros.getDireccion())
                .tipoEntidad(terceros.getTipoEntidad() != null ? terceros.getTipoEntidad().getTipoEntidad() : null);

        if (terceros instanceof Personas personas){
            buil.dni(personas.getDni())
                    .apellidoPa(personas.getApellidoPa())
                    .apellidoMa(personas.getApellidoMa())
                    .nombres(personas.getNombres());
        } else if (terceros instanceof Empresas empresas) {
            buil.ruc(empresas.getRuc())
                    .razonSocial(empresas.getRazonSocial());
        }

        if (clientes != null)
            buil.esCliente(true).historial(clientes.getHistorial());

        if (colaboradores != null)
            buil.esColaborador(true).fechaIngreso(colaboradores.getFechaIngreso());

        if (proveedores != null)
            buil.esProveedor(true).paginaWeb(proveedores.getPaginaWeb());

        if (usuarios != null)
            buil.esUsuario(true)
                    .usuario(usuarios.getUsuario())
                    .rol(usuarios.getRol() != null ? usuarios.getRol().getRol() : null);

        return buil.build();

    }


    private PersonasResponseDTO toPersonaResponseDTO(Personas personas){
        return PersonasResponseDTO.builder()
                .idTercero(personas.getIdtercero())
                .correo(personas.getCorreo())
                .celular(personas.getCelular())
                .direccion(personas.getDireccion())
                .dni(personas.getDni())
                .apellidoPa(personas.getApellidoPa())
                .apellidoMa(personas.getApellidoMa())
                .nombres(personas.getNombres())
                .nombreCompleto(calcularNombreCompleto(personas))
                .build();
    }

    private EmpresasResponseDTO toEmpresaResponseDTO(Empresas empresas){
        return EmpresasResponseDTO.builder()
                .idtercero(empresas.getIdtercero())
                .correo(empresas.getCorreo())
                .celular(empresas.getCelular())
                .direccion(empresas.getDireccion())
                .ruc(empresas.getRuc())
                .razonSocial(empresas.getRazonSocial())
                .build();
    }

    // Correo y dirección son opcionales: un texto vacío se guarda como null
    // (así no choca con la restricción de correo único entre varios clientes sin correo).
    private String vacioANull(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private String calcularNombreCompleto(Personas personas){
        return String.format("%s, %s, %s", personas.getApellidoPa(), personas.getApellidoMa(), personas.getNombres());
    }

}
