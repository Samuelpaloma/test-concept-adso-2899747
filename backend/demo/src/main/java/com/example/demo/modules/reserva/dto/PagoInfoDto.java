package com.example.demo.modules.reserva.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PagoInfoDto {
    private Long id;
    private BigDecimal monto;
    private String metodoPago;
    private LocalDateTime fechaPago;
    private String estadoPago;
}
