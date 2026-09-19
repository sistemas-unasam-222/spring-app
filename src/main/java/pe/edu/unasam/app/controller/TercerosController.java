package pe.edu.unasam.app.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.w3c.dom.stylesheets.LinkStyle;
import pe.edu.unasam.app.dto.request.PersonasRequestDTO;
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

    @GetMapping
    public ResponseEntity<List<TercerosResponseDTO>> listarTerceros(){
        return ResponseEntity.ok(tercerosService.listarTerceros());
    }

    @GetMapping("/personas")
    public ResponseEntity<List<PersonasResponseDTO>> listarPersonas(){
        return ResponseEntity.ok(tercerosService.listarPersonas());
    }

    @GetMapping("/empresas")
    public ResponseEntity<List<EmpresasResponseDTO>> listarEmpresas(){
        return ResponseEntity.ok(tercerosService.listarEmpresas());
    }

    @PostMapping("/personas")
    public ResponseEntity<TercerosResponseDTO> crearPersona(
            @Valid @RequestBody PersonasRequestDTO request) {
        TercerosResponseDTO creada = tercerosService.crearPersona(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

}
