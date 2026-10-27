package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.SeriesRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.SeriesUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.SeriesResponseDTO;
import pe.edu.unasam.app.service.SeriesService;

import java.util.List;

@RestController
@RequestMapping("/api/series")
@RequiredArgsConstructor
public class SeriesController {

    private final SeriesService seriesService;

    @PostMapping
    public ResponseEntity<SeriesResponseDTO> crear(@Valid @RequestBody SeriesRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(seriesService.crear(request));
    }

    @GetMapping
    public ResponseEntity<List<SeriesResponseDTO>> listar() {
        return ResponseEntity.ok(seriesService.listarTodas());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SeriesResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody SeriesUpdateRequestDTO request) {
        return ResponseEntity.ok(seriesService.actualizar(id, request));
    }

}