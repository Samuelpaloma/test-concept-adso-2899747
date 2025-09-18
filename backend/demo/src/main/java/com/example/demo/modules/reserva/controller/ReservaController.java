package com.example.demo.modules.reserva.controller;

import com.example.demo.common.dto.ApiResponseDto;
import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.reserva.dto.ReservaRequestDto;
import com.example.demo.modules.reserva.dto.ReservaResponseDto;
import com.example.demo.modules.reserva.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservas")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReservaController {

    private final ReservaService reservaService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<PageResponseDto<ReservaResponseDto>>> findAll(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        
        log.info("GET /api/v1/reservas - Buscando todas las reservas");
        
        PageResponseDto<ReservaResponseDto> reservas = reservaService.findAll(pageable);
        
        return ResponseEntity.ok(ApiResponseDto.success("Reservas obtenidas exitosamente", reservas));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<ReservaResponseDto>> findById(@PathVariable Long id) {
        log.info("GET /api/v1/reservas/{} - Buscando reserva por ID", id);
        
        ReservaResponseDto reserva = reservaService.findById(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Reserva obtenida exitosamente", reserva));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<ReservaResponseDto>> create(@Valid @RequestBody ReservaRequestDto requestDto) {
        log.info("POST /api/v1/reservas - Creando nueva reserva");
        
        ReservaResponseDto reserva = reservaService.create(requestDto);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Reserva creada exitosamente", reserva));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<ReservaResponseDto>> update(
            @PathVariable Long id, 
            @Valid @RequestBody ReservaRequestDto requestDto) {
        
        log.info("PUT /api/v1/reservas/{} - Actualizando reserva", id);
        
        ReservaResponseDto reserva = reservaService.update(id, requestDto);
        
        return ResponseEntity.ok(ApiResponseDto.success("Reserva actualizada exitosamente", reserva));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/reservas/{} - Eliminando reserva", id);
        
        reservaService.delete(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Reserva eliminada exitosamente", null));
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<ApiResponseDto<List<ReservaResponseDto>>> findByUsuarioId(@PathVariable Long idUsuario) {
        log.info("GET /api/v1/reservas/usuario/{} - Buscando reservas por usuario", idUsuario);
        
        List<ReservaResponseDto> reservas = reservaService.findByUsuarioId(idUsuario);
        
        return ResponseEntity.ok(ApiResponseDto.success("Reservas obtenidas exitosamente", reservas));
    }

    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<ApiResponseDto<List<ReservaResponseDto>>> findByFechaReserva(@PathVariable LocalDate fecha) {
        log.info("GET /api/v1/reservas/fecha/{} - Buscando reservas por fecha", fecha);
        
        List<ReservaResponseDto> reservas = reservaService.findByFechaReserva(fecha);
        
        return ResponseEntity.ok(ApiResponseDto.success("Reservas obtenidas exitosamente", reservas));
    }

    @GetMapping("/estadisticas/fecha/{fecha}")
    public ResponseEntity<ApiResponseDto<Long>> countByFechaReserva(@PathVariable LocalDate fecha) {
        log.info("GET /api/v1/reservas/estadisticas/fecha/{} - Contando reservas por fecha", fecha);
        
        long count = reservaService.countByFechaReserva(fecha);
        
        return ResponseEntity.ok(ApiResponseDto.success("Conteo obtenido exitosamente", count));
    }
}
