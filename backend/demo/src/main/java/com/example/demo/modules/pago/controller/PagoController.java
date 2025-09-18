package com.example.demo.modules.pago.controller;

import com.example.demo.common.dto.ApiResponseDto;
import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.pago.dto.PagoRequestDto;
import com.example.demo.modules.pago.dto.PagoResponseDto;
import com.example.demo.modules.pago.entity.EstadoPago;
import com.example.demo.modules.pago.entity.MetodoPago;
import com.example.demo.modules.pago.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pagos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class PagoController {

    private final PagoService pagoService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<PageResponseDto<PagoResponseDto>>> findAll(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        
        log.info("GET /api/v1/pagos - Buscando todos los pagos");
        
        PageResponseDto<PagoResponseDto> pagos = pagoService.findAll(pageable);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pagos obtenidos exitosamente", pagos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<PagoResponseDto>> findById(@PathVariable Long id) {
        log.info("GET /api/v1/pagos/{} - Buscando pago por ID", id);
        
        PagoResponseDto pago = pagoService.findById(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pago obtenido exitosamente", pago));
    }

    @GetMapping("/reserva/{idReserva}")
    public ResponseEntity<ApiResponseDto<PagoResponseDto>> findByReservaId(@PathVariable Long idReserva) {
        log.info("GET /api/v1/pagos/reserva/{} - Buscando pago por reserva", idReserva);
        
        PagoResponseDto pago = pagoService.findByReservaId(idReserva);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pago obtenido exitosamente", pago));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<PagoResponseDto>> create(@Valid @RequestBody PagoRequestDto requestDto) {
        log.info("POST /api/v1/pagos - Creando nuevo pago");
        
        PagoResponseDto pago = pagoService.create(requestDto);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Pago creado exitosamente", pago));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<PagoResponseDto>> update(
            @PathVariable Long id, 
            @Valid @RequestBody PagoRequestDto requestDto) {
        
        log.info("PUT /api/v1/pagos/{} - Actualizando pago", id);
        
        PagoResponseDto pago = pagoService.update(id, requestDto);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pago actualizado exitosamente", pago));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/pagos/{} - Eliminando pago", id);
        
        pagoService.delete(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pago eliminado exitosamente", null));
    }

    @PostMapping("/{id}/procesar")
    public ResponseEntity<ApiResponseDto<PagoResponseDto>> procesarPago(@PathVariable Long id) {
        log.info("POST /api/v1/pagos/{}/procesar - Procesando pago", id);
        
        PagoResponseDto pago = pagoService.procesarPago(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pago procesado exitosamente", pago));
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<ApiResponseDto<PagoResponseDto>> rechazarPago(@PathVariable Long id) {
        log.info("POST /api/v1/pagos/{}/rechazar - Rechazando pago", id);
        
        PagoResponseDto pago = pagoService.rechazarPago(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pago rechazado exitosamente", pago));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<ApiResponseDto<List<PagoResponseDto>>> findByEstadoPago(@PathVariable EstadoPago estado) {
        log.info("GET /api/v1/pagos/estado/{} - Buscando pagos por estado", estado);
        
        List<PagoResponseDto> pagos = pagoService.findByEstadoPago(estado);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pagos obtenidos exitosamente", pagos));
    }

    @GetMapping("/metodo/{metodo}")
    public ResponseEntity<ApiResponseDto<List<PagoResponseDto>>> findByMetodoPago(@PathVariable MetodoPago metodo) {
        log.info("GET /api/v1/pagos/metodo/{} - Buscando pagos por método", metodo);
        
        List<PagoResponseDto> pagos = pagoService.findByMetodoPago(metodo);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pagos obtenidos exitosamente", pagos));
    }

    @GetMapping("/fecha")
    public ResponseEntity<ApiResponseDto<List<PagoResponseDto>>> findByFechaPagoBetween(
            @RequestParam LocalDateTime fechaInicio,
            @RequestParam LocalDateTime fechaFin) {
        
        log.info("GET /api/v1/pagos/fecha - Buscando pagos por fecha entre {} y {}", fechaInicio, fechaFin);
        
        List<PagoResponseDto> pagos = pagoService.findByFechaPagoBetween(fechaInicio, fechaFin);
        
        return ResponseEntity.ok(ApiResponseDto.success("Pagos obtenidos exitosamente", pagos));
    }

    @GetMapping("/estadisticas/suma")
    public ResponseEntity<ApiResponseDto<BigDecimal>> sumMontoByEstadoPagoAndFechaPagoBetween(
            @RequestParam EstadoPago estado,
            @RequestParam LocalDateTime fechaInicio,
            @RequestParam LocalDateTime fechaFin) {
        
        log.info("GET /api/v1/pagos/estadisticas/suma - Sumando montos por estado y fecha");
        
        BigDecimal suma = pagoService.sumMontoByEstadoPagoAndFechaPagoBetween(estado, fechaInicio, fechaFin);
        
        return ResponseEntity.ok(ApiResponseDto.success("Suma obtenida exitosamente", suma));
    }

    @GetMapping("/estadisticas/count/{estado}")
    public ResponseEntity<ApiResponseDto<Long>> countByEstadoPago(@PathVariable EstadoPago estado) {
        log.info("GET /api/v1/pagos/estadisticas/count/{} - Contando pagos por estado", estado);
        
        long count = pagoService.countByEstadoPago(estado);
        
        return ResponseEntity.ok(ApiResponseDto.success("Conteo obtenido exitosamente", count));
    }
}
