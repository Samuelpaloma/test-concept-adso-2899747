package com.example.demo.modules.pago.service;

import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.pago.dto.PagoRequestDto;
import com.example.demo.modules.pago.dto.PagoResponseDto;
import com.example.demo.modules.pago.entity.Pago;
import com.example.demo.modules.pago.entity.EstadoPago;
import com.example.demo.modules.pago.entity.MetodoPago;
import com.example.demo.modules.pago.repository.PagoRepository;
import com.example.demo.modules.reserva.entity.Reserva;
import com.example.demo.modules.reserva.repository.ReservaRepository;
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
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<PagoResponseDto> findAll(Pageable pageable) {
        log.info("Buscando todos los pagos con paginación: {}", pageable);
        
        Page<Pago> pagos = pagoRepository.findAll(pageable);
        
        return PageResponseDto.<PagoResponseDto>builder()
                .content(pagos.getContent().stream()
                        .map(this::mapToResponseDto)
                        .collect(Collectors.toList()))
                .page(pagos.getNumber())
                .size(pagos.getSize())
                .totalElements(pagos.getTotalElements())
                .totalPages(pagos.getTotalPages())
                .first(pagos.isFirst())
                .last(pagos.isLast())
                .hasNext(pagos.hasNext())
                .hasPrevious(pagos.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public PagoResponseDto findById(Long id) {
        log.info("Buscando pago con ID: {}", id);
        
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con ID: " + id));
        
        return mapToResponseDto(pago);
    }

    @Transactional(readOnly = true)
    public PagoResponseDto findByReservaId(Long idReserva) {
        log.info("Buscando pago por reserva ID: {}", idReserva);
        
        Pago pago = pagoRepository.findByReservaId(idReserva)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado para la reserva ID: " + idReserva));
        
        return mapToResponseDto(pago);
    }

    public PagoResponseDto create(PagoRequestDto requestDto) {
        log.info("Creando nuevo pago para reserva: {}", requestDto.getIdReserva());
        
        // Validar que la reserva existe
        Reserva reserva = reservaRepository.findById(requestDto.getIdReserva())
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + requestDto.getIdReserva()));
        
        // Validar que no existe ya un pago para esta reserva
        if (pagoRepository.findByReservaId(requestDto.getIdReserva()).isPresent()) {
            throw new BusinessException("Ya existe un pago para esta reserva");
        }
        
        Pago pago = Pago.builder()
                .monto(requestDto.getMonto())
                .metodoPago(requestDto.getMetodoPago())
                .estadoPago(EstadoPago.PENDIENTE)
                .reserva(reserva)
                .build();
        
        Pago savedPago = pagoRepository.save(pago);
        log.info("Pago creado exitosamente con ID: {}", savedPago.getIdPago());
        
        return mapToResponseDto(savedPago);
    }

    public PagoResponseDto update(Long id, PagoRequestDto requestDto) {
        log.info("Actualizando pago con ID: {}", id);
        
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con ID: " + id));
        
        // Validar que la reserva existe
        Reserva reserva = reservaRepository.findById(requestDto.getIdReserva())
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + requestDto.getIdReserva()));
        
        pago.setMonto(requestDto.getMonto());
        pago.setMetodoPago(requestDto.getMetodoPago());
        pago.setReserva(reserva);
        
        Pago updatedPago = pagoRepository.save(pago);
        log.info("Pago actualizado exitosamente con ID: {}", updatedPago.getIdPago());
        
        return mapToResponseDto(updatedPago);
    }

    public void delete(Long id) {
        log.info("Eliminando pago con ID: {}", id);
        
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con ID: " + id));
        
        pagoRepository.delete(pago);
        log.info("Pago eliminado exitosamente con ID: {}", id);
    }

    public PagoResponseDto procesarPago(Long id) {
        log.info("Procesando pago con ID: {}", id);
        
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con ID: " + id));
        
        if (pago.getEstadoPago() != EstadoPago.PENDIENTE) {
            throw new BusinessException("El pago no está en estado PENDIENTE");
        }
        
        // Simular procesamiento de pago
        pago.setEstadoPago(EstadoPago.COMPLETADO);
        
        Pago updatedPago = pagoRepository.save(pago);
        log.info("Pago procesado exitosamente con ID: {}", updatedPago.getIdPago());
        
        return mapToResponseDto(updatedPago);
    }

    public PagoResponseDto rechazarPago(Long id) {
        log.info("Rechazando pago con ID: {}", id);
        
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con ID: " + id));
        
        if (pago.getEstadoPago() != EstadoPago.PENDIENTE) {
            throw new BusinessException("El pago no está en estado PENDIENTE");
        }
        
        pago.setEstadoPago(EstadoPago.RECHAZADO);
        
        Pago updatedPago = pagoRepository.save(pago);
        log.info("Pago rechazado exitosamente con ID: {}", updatedPago.getIdPago());
        
        return mapToResponseDto(updatedPago);
    }

    @Transactional(readOnly = true)
    public List<PagoResponseDto> findByEstadoPago(EstadoPago estadoPago) {
        log.info("Buscando pagos por estado: {}", estadoPago);
        
        return pagoRepository.findByEstadoPago(estadoPago).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PagoResponseDto> findByMetodoPago(MetodoPago metodoPago) {
        log.info("Buscando pagos por método de pago: {}", metodoPago);
        
        return pagoRepository.findByMetodoPago(metodoPago).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PagoResponseDto> findByFechaPagoBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.info("Buscando pagos por fecha entre {} y {}", fechaInicio, fechaFin);
        
        return pagoRepository.findByFechaPagoBetween(fechaInicio, fechaFin).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal sumMontoByEstadoPagoAndFechaPagoBetween(EstadoPago estado, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.info("Sumando montos por estado {} y fecha entre {} y {}", estado, fechaInicio, fechaFin);
        return pagoRepository.sumMontoByEstadoPagoAndFechaPagoBetween(estado, fechaInicio, fechaFin);
    }

    @Transactional(readOnly = true)
    public long countByEstadoPago(EstadoPago estadoPago) {
        log.info("Contando pagos por estado: {}", estadoPago);
        return pagoRepository.countByEstadoPago(estadoPago);
    }

    private PagoResponseDto mapToResponseDto(Pago pago) {
        return PagoResponseDto.builder()
                .id(pago.getIdPago())
                .monto(pago.getMonto())
                .metodoPago(pago.getMetodoPago())
                .estadoPago(pago.getEstadoPago())
                .numeroFactura(pago.getFactura() != null ? pago.getFactura().getNumeroFactura() : null)
                .facturaGenerada(pago.getFactura() != null)
                .fechaCreacion(pago.getFechaPago())
                .fechaActualizacion(pago.getFechaPago())
                .build();
    }
}
