package pe.edu.unasam.app.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.EmpresasRequestDTO;
import pe.edu.unasam.app.dto.request.PersonasRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.EmpresasUpdateRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.PersonasUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.EmpresasResponseDTO;
import pe.edu.unasam.app.dto.response.PersonasResponseDTO;
import pe.edu.unasam.app.dto.response.TercerosResponseDTO;
import pe.edu.unasam.app.service.TerceroService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/terceros")
public class TercerosController {

    private final TerceroService tercerosService;

    // guardar personas
    @PostMapping("/personas")
    public ResponseEntity<TercerosResponseDTO> crearPersona(
            @Valid @RequestBody PersonasRequestDTO request) {
        TercerosResponseDTO creada = tercerosService.crearPersona(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // guardar empresas
    @PostMapping("/empresas")
    public ResponseEntity<TercerosResponseDTO> crearEmpresa(
            @Valid @RequestBody EmpresasRequestDTO request) {
        TercerosResponseDTO creada = tercerosService.crearEmpresa(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }


    // mostrar terceros
    @GetMapping
    public ResponseEntity<List<TercerosResponseDTO>> listarTerceros(){
        return ResponseEntity.ok(tercerosService.listarTerceros());
    }


    /*

     */

    // actualizar persona
    @PatchMapping("/personas/{id}")
    public ResponseEntity<PersonasResponseDTO> actualizarPersona(
            @PathVariable Long id,
            @Valid @RequestBody PersonasUpdateRequestDTO request) {
        return ResponseEntity.ok(tercerosService.actualizarPersona(id, request));
    }

    // actualizar empresa
    @PatchMapping("/empresas/{id}")
    public ResponseEntity<EmpresasResponseDTO> actualizarEmpresa(
            @PathVariable Long id,
            @Valid @RequestBody EmpresasUpdateRequestDTO request) {
        return ResponseEntity.ok(tercerosService.actualizarEmpresa(id, request));
    }


}
