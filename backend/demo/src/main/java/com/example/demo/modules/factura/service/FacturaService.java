package com.example.demo.modules.factura.service;

import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.factura.dto.FacturaResponseDto;
import com.example.demo.modules.factura.entity.Factura;
import com.example.demo.modules.factura.repository.FacturaRepository;
import com.example.demo.modules.pago.entity.Pago;
import com.example.demo.modules.pago.repository.PagoRepository;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<FacturaResponseDto> findAll(Pageable pageable) {
        log.info("Buscando todas las facturas con paginación: {}", pageable);
        
        Page<Factura> facturas = facturaRepository.findAll(pageable);
        
        return PageResponseDto.<FacturaResponseDto>builder()
                .content(facturas.getContent().stream()
                        .map(this::mapToResponseDto)
                        .collect(Collectors.toList()))
                .page(facturas.getNumber())
                .size(facturas.getSize())
                .totalElements(facturas.getTotalElements())
                .totalPages(facturas.getTotalPages())
                .first(facturas.isFirst())
                .last(facturas.isLast())
                .hasNext(facturas.hasNext())
                .hasPrevious(facturas.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public FacturaResponseDto findById(Long id) {
        log.info("Buscando factura con ID: {}", id);
        
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada con ID: " + id));
        
        return mapToResponseDto(factura);
    }

    @Transactional(readOnly = true)
    public FacturaResponseDto findByNumeroFactura(String numeroFactura) {
        log.info("Buscando factura por número: {}", numeroFactura);
        
        Factura factura = facturaRepository.findByNumeroFactura(numeroFactura)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada con número: " + numeroFactura));
        
        return mapToResponseDto(factura);
    }

    @Transactional(readOnly = true)
    public FacturaResponseDto findByPagoId(Long idPago) {
        log.info("Buscando factura por pago ID: {}", idPago);
        
        Factura factura = facturaRepository.findByPagoId(idPago)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada para el pago ID: " + idPago));
        
        return mapToResponseDto(factura);
    }

    public FacturaResponseDto generarFactura(Long idPago) {
        log.info("Generando factura para pago ID: {}", idPago);
        
        // Validar que el pago existe
        Pago pago = pagoRepository.findById(idPago)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con ID: " + idPago));
        
        // Validar que no existe ya una factura para este pago
        if (facturaRepository.findByPagoId(idPago).isPresent()) {
            throw new BusinessException("Ya existe una factura para este pago");
        }
        
        // Generar número de factura único
        String numeroFactura = generarNumeroFactura();
        
        Factura factura = Factura.builder()
                .numeroFactura(numeroFactura)
                .total(pago.getMonto())
                .emailEnviado(false)
                .pago(pago)
                .build();
        
        Factura savedFactura = facturaRepository.save(factura);
        log.info("Factura generada exitosamente con ID: {} y número: {}", savedFactura.getIdFactura(), numeroFactura);
        
        return mapToResponseDto(savedFactura);
    }

    public FacturaResponseDto marcarEmailEnviado(Long id) {
        log.info("Marcando email como enviado para factura ID: {}", id);
        
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada con ID: " + id));
        
        factura.setEmailEnviado(true);
        
        Factura updatedFactura = facturaRepository.save(factura);
        log.info("Email marcado como enviado para factura ID: {}", updatedFactura.getIdFactura());
        
        return mapToResponseDto(updatedFactura);
    }

    public FacturaResponseDto actualizarArchivoPdf(Long id, String archivoPdf) {
        log.info("Actualizando archivo PDF para factura ID: {}", id);
        
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada con ID: " + id));
        
        factura.setArchivoPdf(archivoPdf);
        
        Factura updatedFactura = facturaRepository.save(factura);
        log.info("Archivo PDF actualizado para factura ID: {}", updatedFactura.getIdFactura());
        
        return mapToResponseDto(updatedFactura);
    }

    public void delete(Long id) {
        log.info("Eliminando factura con ID: {}", id);
        
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada con ID: " + id));
        
        facturaRepository.delete(factura);
        log.info("Factura eliminada exitosamente con ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<FacturaResponseDto> findByEmailEnviado(Boolean emailEnviado) {
        log.info("Buscando facturas por email enviado: {}", emailEnviado);
        
        return facturaRepository.findByEmailEnviado(emailEnviado).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FacturaResponseDto> findByFechaEmisionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.info("Buscando facturas por fecha de emisión entre {} y {}", fechaInicio, fechaFin);
        
        return facturaRepository.findByFechaEmisionBetween(fechaInicio, fechaFin).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FacturaResponseDto> findByTotalBetween(BigDecimal totalMinimo, BigDecimal totalMaximo) {
        log.info("Buscando facturas por total entre {} y {}", totalMinimo, totalMaximo);
        
        return facturaRepository.findByTotalBetween(totalMinimo, totalMaximo).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal sumTotalByFechaEmisionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.info("Sumando totales por fecha de emisión entre {} y {}", fechaInicio, fechaFin);
        return facturaRepository.sumTotalByFechaEmisionBetween(fechaInicio, fechaFin);
    }

    @Transactional(readOnly = true)
    public long countByEmailEnviado(Boolean emailEnviado) {
        log.info("Contando facturas por email enviado: {}", emailEnviado);
        return facturaRepository.countByEmailEnviado(emailEnviado);
    }

    private String generarNumeroFactura() {
        // Generar número de factura único (ejemplo: FAC-2024-000001)
        String prefijo = "FAC-" + LocalDateTime.now().getYear() + "-";
        long count = facturaRepository.count() + 1;
        return prefijo + String.format("%06d", count);
    }

    private FacturaResponseDto mapToResponseDto(Factura factura) {
        return FacturaResponseDto.builder()
                .id(factura.getIdFactura())
                .numeroFactura(factura.getNumeroFactura())
                .total(factura.getTotal())
                .emailEnviado(factura.getEmailEnviado())
                .archivoPdf(factura.getArchivoPdf())
                .urlDescarga(factura.getArchivoPdf() != null ? "/api/v1/facturas/" + factura.getIdFactura() + "/descargar" : null)
                .fechaCreacion(factura.getFechaEmision())
                .fechaActualizacion(factura.getFechaActualizacion())
                .build();
    }
}
