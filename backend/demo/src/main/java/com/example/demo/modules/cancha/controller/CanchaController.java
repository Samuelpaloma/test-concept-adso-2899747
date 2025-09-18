package com.example.demo.modules.cancha.controller;

import com.example.demo.common.dto.ApiResponseDto;
import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.cancha.dto.CanchaRequestDto;
import com.example.demo.modules.cancha.dto.CanchaResponseDto;
import com.example.demo.modules.cancha.entity.EstadoCancha;
import com.example.demo.modules.cancha.service.CanchaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/canchas")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CanchaController {

    private final CanchaService canchaService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<PageResponseDto<CanchaResponseDto>>> findAll(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        
        log.info("GET /api/v1/canchas - Buscando todas las canchas");
        
        PageResponseDto<CanchaResponseDto> canchas = canchaService.findAll(pageable);
        
        return ResponseEntity.ok(ApiResponseDto.success("Canchas obtenidas exitosamente", canchas));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<CanchaResponseDto>> findById(@PathVariable Long id) {
        log.info("GET /api/v1/canchas/{} - Buscando cancha por ID", id);
        
        CanchaResponseDto cancha = canchaService.findById(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Cancha obtenida exitosamente", cancha));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<CanchaResponseDto>> create(@Valid @RequestBody CanchaRequestDto requestDto) {
        log.info("POST /api/v1/canchas - Creando nueva cancha: {}", requestDto.getNombre());
        
        CanchaResponseDto cancha = canchaService.create(requestDto);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Cancha creada exitosamente", cancha));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<CanchaResponseDto>> update(
            @PathVariable Long id, 
            @Valid @RequestBody CanchaRequestDto requestDto) {
        
        log.info("PUT /api/v1/canchas/{} - Actualizando cancha", id);
        
        CanchaResponseDto cancha = canchaService.update(id, requestDto);
        
        return ResponseEntity.ok(ApiResponseDto.success("Cancha actualizada exitosamente", cancha));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/canchas/{} - Eliminando cancha", id);
        
        canchaService.delete(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Cancha eliminada exitosamente", null));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<ApiResponseDto<List<CanchaResponseDto>>> findByEstado(@PathVariable EstadoCancha estado) {
        log.info("GET /api/v1/canchas/estado/{} - Buscando canchas por estado", estado);
        
        List<CanchaResponseDto> canchas = canchaService.findByEstado(estado);
        
        return ResponseEntity.ok(ApiResponseDto.success("Canchas obtenidas exitosamente", canchas));
    }

    @GetMapping("/tipo/{idTipoCancha}")
    public ResponseEntity<ApiResponseDto<List<CanchaResponseDto>>> findByTipoCanchaId(@PathVariable Long idTipoCancha) {
        log.info("GET /api/v1/canchas/tipo/{} - Buscando canchas por tipo de cancha", idTipoCancha);
        
        List<CanchaResponseDto> canchas = canchaService.findByTipoCanchaId(idTipoCancha);
        
        return ResponseEntity.ok(ApiResponseDto.success("Canchas obtenidas exitosamente", canchas));
    }

    @GetMapping("/buscar")
    public ResponseEntity<ApiResponseDto<List<CanchaResponseDto>>> findByNombreContaining(
            @RequestParam String nombre) {
        
        log.info("GET /api/v1/canchas/buscar?nombre={} - Buscando canchas por nombre", nombre);
        
        List<CanchaResponseDto> canchas = canchaService.findByNombreContaining(nombre);
        
        return ResponseEntity.ok(ApiResponseDto.success("Canchas obtenidas exitosamente", canchas));
    }

    @GetMapping("/ubicacion")
    public ResponseEntity<ApiResponseDto<List<CanchaResponseDto>>> findByUbicacionContaining(
            @RequestParam String ubicacion) {
        
        log.info("GET /api/v1/canchas/ubicacion?ubicacion={} - Buscando canchas por ubicación", ubicacion);
        
        List<CanchaResponseDto> canchas = canchaService.findByUbicacionContaining(ubicacion);
        
        return ResponseEntity.ok(ApiResponseDto.success("Canchas obtenidas exitosamente", canchas));
    }

    @GetMapping("/estadisticas/{estado}")
    public ResponseEntity<ApiResponseDto<Long>> countByEstado(@PathVariable EstadoCancha estado) {
        log.info("GET /api/v1/canchas/estadisticas/{} - Contando canchas por estado", estado);
        
        long count = canchaService.countByEstado(estado);
        
        return ResponseEntity.ok(ApiResponseDto.success("Conteo obtenido exitosamente", count));
    }
}
