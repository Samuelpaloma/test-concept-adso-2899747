package com.example.demo.modules.factura.dto;

import com.example.demo.common.dto.BaseDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class FacturaResponseDto extends BaseDto {

    private String numeroFactura;
    private BigDecimal total;
    private Boolean emailEnviado;
    private String archivoPdf;
    private String urlDescarga;
}
