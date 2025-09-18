package com.example.demo.modules.cancha.dto;

import com.example.demo.common.dto.BaseDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class TipoCanchaResponseDto extends BaseDto {

    private String nombre;
    private String descripcion;
    private Integer capacidadMaxima;
    private Long totalCanchas;
}
