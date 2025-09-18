package com.example.demo.modules.pago.dto;

import com.example.demo.common.dto.BaseDto;
import com.example.demo.modules.pago.entity.EstadoPago;
import com.example.demo.modules.pago.entity.MetodoPago;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class PagoResponseDto extends BaseDto {

    private BigDecimal monto;
    private MetodoPago metodoPago;
    private EstadoPago estadoPago;
    private String numeroFactura;
    private Boolean facturaGenerada;
}
