package com.example.demo.modules.cancha.controller;

import com.example.demo.common.dto.ApiResponseDto;
import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.cancha.dto.TipoCanchaRequestDto;
import com.example.demo.modules.cancha.dto.TipoCanchaResponseDto;
import com.example.demo.modules.cancha.service.TipoCanchaService;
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
@RequestMapping("/api/v1/tipos-cancha")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TipoCanchaController {

    private final TipoCanchaService tipoCanchaService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<PageResponseDto<TipoCanchaResponseDto>>> findAll(
            @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {
        
        log.info("GET /api/v1/tipos-cancha - Buscando todos los tipos de cancha");
        
        PageResponseDto<TipoCanchaResponseDto> tiposCancha = tipoCanchaService.findAll(pageable);
        
        return ResponseEntity.ok(ApiResponseDto.success("Tipos de cancha obtenidos exitosamente", tiposCancha));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<TipoCanchaResponseDto>> findById(@PathVariable Long id) {
        log.info("GET /api/v1/tipos-cancha/{} - Buscando tipo de cancha por ID", id);
        
        TipoCanchaResponseDto tipoCancha = tipoCanchaService.findById(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Tipo de cancha obtenido exitosamente", tipoCancha));
    }

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<ApiResponseDto<TipoCanchaResponseDto>> findByNombre(@PathVariable String nombre) {
        log.info("GET /api/v1/tipos-cancha/nombre/{} - Buscando tipo de cancha por nombre", nombre);
        
        TipoCanchaResponseDto tipoCancha = tipoCanchaService.findByNombre(nombre);
        
        return ResponseEntity.ok(ApiResponseDto.success("Tipo de cancha obtenido exitosamente", tipoCancha));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<TipoCanchaResponseDto>> create(@Valid @RequestBody TipoCanchaRequestDto requestDto) {
        log.info("POST /api/v1/tipos-cancha - Creando nuevo tipo de cancha: {}", requestDto.getNombre());
        
        TipoCanchaResponseDto tipoCancha = tipoCanchaService.create(requestDto);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Tipo de cancha creado exitosamente", tipoCancha));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<TipoCanchaResponseDto>> update(
            @PathVariable Long id, 
            @Valid @RequestBody TipoCanchaRequestDto requestDto) {
        
        log.info("PUT /api/v1/tipos-cancha/{} - Actualizando tipo de cancha", id);
        
        TipoCanchaResponseDto tipoCancha = tipoCanchaService.update(id, requestDto);
        
        return ResponseEntity.ok(ApiResponseDto.success("Tipo de cancha actualizado exitosamente", tipoCancha));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/tipos-cancha/{} - Eliminando tipo de cancha", id);
        
        tipoCanchaService.delete(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Tipo de cancha eliminado exitosamente", null));
    }

    @GetMapping("/buscar")
    public ResponseEntity<ApiResponseDto<List<TipoCanchaResponseDto>>> findByNombreContaining(
            @RequestParam String nombre) {
        
        log.info("GET /api/v1/tipos-cancha/buscar?nombre={} - Buscando tipos de cancha por nombre", nombre);
        
        List<TipoCanchaResponseDto> tiposCancha = tipoCanchaService.findByNombreContaining(nombre);
        
        return ResponseEntity.ok(ApiResponseDto.success("Tipos de cancha obtenidos exitosamente", tiposCancha));
    }

    @GetMapping("/capacidad-minima/{capacidadMinima}")
    public ResponseEntity<ApiResponseDto<List<TipoCanchaResponseDto>>> findByCapacidadMaximaGreaterThanEqual(
            @PathVariable Integer capacidadMinima) {
        
        log.info("GET /api/v1/tipos-cancha/capacidad-minima/{} - Buscando tipos de cancha por capacidad mínima", capacidadMinima);
        
        List<TipoCanchaResponseDto> tiposCancha = tipoCanchaService.findByCapacidadMaximaGreaterThanEqual(capacidadMinima);
        
        return ResponseEntity.ok(ApiResponseDto.success("Tipos de cancha obtenidos exitosamente", tiposCancha));
    }

    @GetMapping("/capacidad-rango")
    public ResponseEntity<ApiResponseDto<List<TipoCanchaResponseDto>>> findByCapacidadMaximaBetween(
            @RequestParam Integer capacidadMinima,
            @RequestParam Integer capacidadMaxima) {
        
        log.info("GET /api/v1/tipos-cancha/capacidad-rango - Buscando tipos de cancha por rango de capacidad");
        
        List<TipoCanchaResponseDto> tiposCancha = tipoCanchaService.findByCapacidadMaximaBetween(capacidadMinima, capacidadMaxima);
        
        return ResponseEntity.ok(ApiResponseDto.success("Tipos de cancha obtenidos exitosamente", tiposCancha));
    }
}
