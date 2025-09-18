package com.example.demo.modules.factura.controller;

import com.example.demo.common.dto.ApiResponseDto;
import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.factura.dto.FacturaResponseDto;
import com.example.demo.modules.factura.service.FacturaService;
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
@RequestMapping("/api/v1/facturas")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class FacturaController {

    private final FacturaService facturaService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<PageResponseDto<FacturaResponseDto>>> findAll(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        
        log.info("GET /api/v1/facturas - Buscando todas las facturas");
        
        PageResponseDto<FacturaResponseDto> facturas = facturaService.findAll(pageable);
        
        return ResponseEntity.ok(ApiResponseDto.success("Facturas obtenidas exitosamente", facturas));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<FacturaResponseDto>> findById(@PathVariable Long id) {
        log.info("GET /api/v1/facturas/{} - Buscando factura por ID", id);
        
        FacturaResponseDto factura = facturaService.findById(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Factura obtenida exitosamente", factura));
    }

    @GetMapping("/numero/{numeroFactura}")
    public ResponseEntity<ApiResponseDto<FacturaResponseDto>> findByNumeroFactura(@PathVariable String numeroFactura) {
        log.info("GET /api/v1/facturas/numero/{} - Buscando factura por número", numeroFactura);
        
        FacturaResponseDto factura = facturaService.findByNumeroFactura(numeroFactura);
        
        return ResponseEntity.ok(ApiResponseDto.success("Factura obtenida exitosamente", factura));
    }

    @GetMapping("/pago/{idPago}")
    public ResponseEntity<ApiResponseDto<FacturaResponseDto>> findByPagoId(@PathVariable Long idPago) {
        log.info("GET /api/v1/facturas/pago/{} - Buscando factura por pago", idPago);
        
        FacturaResponseDto factura = facturaService.findByPagoId(idPago);
        
        return ResponseEntity.ok(ApiResponseDto.success("Factura obtenida exitosamente", factura));
    }

    @PostMapping("/generar/{idPago}")
    public ResponseEntity<ApiResponseDto<FacturaResponseDto>> generarFactura(@PathVariable Long idPago) {
        log.info("POST /api/v1/facturas/generar/{} - Generando factura", idPago);
        
        FacturaResponseDto factura = facturaService.generarFactura(idPago);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Factura generada exitosamente", factura));
    }

    @PutMapping("/{id}/marcar-email-enviado")
    public ResponseEntity<ApiResponseDto<FacturaResponseDto>> marcarEmailEnviado(@PathVariable Long id) {
        log.info("PUT /api/v1/facturas/{}/marcar-email-enviado - Marcando email como enviado", id);
        
        FacturaResponseDto factura = facturaService.marcarEmailEnviado(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Email marcado como enviado exitosamente", factura));
    }

    @PutMapping("/{id}/archivo-pdf")
    public ResponseEntity<ApiResponseDto<FacturaResponseDto>> actualizarArchivoPdf(
            @PathVariable Long id, 
            @RequestParam String archivoPdf) {
        
        log.info("PUT /api/v1/facturas/{}/archivo-pdf - Actualizando archivo PDF", id);
        
        FacturaResponseDto factura = facturaService.actualizarArchivoPdf(id, archivoPdf);
        
        return ResponseEntity.ok(ApiResponseDto.success("Archivo PDF actualizado exitosamente", factura));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/facturas/{} - Eliminando factura", id);
        
        facturaService.delete(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Factura eliminada exitosamente", null));
    }

    @GetMapping("/email-enviado/{emailEnviado}")
    public ResponseEntity<ApiResponseDto<List<FacturaResponseDto>>> findByEmailEnviado(@PathVariable Boolean emailEnviado) {
        log.info("GET /api/v1/facturas/email-enviado/{} - Buscando facturas por email enviado", emailEnviado);
        
        List<FacturaResponseDto> facturas = facturaService.findByEmailEnviado(emailEnviado);
        
        return ResponseEntity.ok(ApiResponseDto.success("Facturas obtenidas exitosamente", facturas));
    }

    @GetMapping("/fecha-emision")
    public ResponseEntity<ApiResponseDto<List<FacturaResponseDto>>> findByFechaEmisionBetween(
            @RequestParam LocalDateTime fechaInicio,
            @RequestParam LocalDateTime fechaFin) {
        
        log.info("GET /api/v1/facturas/fecha-emision - Buscando facturas por fecha de emisión");
        
        List<FacturaResponseDto> facturas = facturaService.findByFechaEmisionBetween(fechaInicio, fechaFin);
        
        return ResponseEntity.ok(ApiResponseDto.success("Facturas obtenidas exitosamente", facturas));
    }

    @GetMapping("/total")
    public ResponseEntity<ApiResponseDto<List<FacturaResponseDto>>> findByTotalBetween(
            @RequestParam BigDecimal totalMinimo,
            @RequestParam BigDecimal totalMaximo) {
        
        log.info("GET /api/v1/facturas/total - Buscando facturas por rango de total");
        
        List<FacturaResponseDto> facturas = facturaService.findByTotalBetween(totalMinimo, totalMaximo);
        
        return ResponseEntity.ok(ApiResponseDto.success("Facturas obtenidas exitosamente", facturas));
    }

    @GetMapping("/estadisticas/suma")
    public ResponseEntity<ApiResponseDto<BigDecimal>> sumTotalByFechaEmisionBetween(
            @RequestParam LocalDateTime fechaInicio,
            @RequestParam LocalDateTime fechaFin) {
        
        log.info("GET /api/v1/facturas/estadisticas/suma - Sumando totales por fecha");
        
        BigDecimal suma = facturaService.sumTotalByFechaEmisionBetween(fechaInicio, fechaFin);
        
        return ResponseEntity.ok(ApiResponseDto.success("Suma obtenida exitosamente", suma));
    }

    @GetMapping("/estadisticas/count/email-enviado/{emailEnviado}")
    public ResponseEntity<ApiResponseDto<Long>> countByEmailEnviado(@PathVariable Boolean emailEnviado) {
        log.info("GET /api/v1/facturas/estadisticas/count/email-enviado/{} - Contando facturas por email enviado", emailEnviado);
        
        long count = facturaService.countByEmailEnviado(emailEnviado);
        
        return ResponseEntity.ok(ApiResponseDto.success("Conteo obtenido exitosamente", count));
    }
}
