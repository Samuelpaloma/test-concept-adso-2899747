package com.example.demo.modules.cancha.dto;

import com.example.demo.common.dto.BaseDto;
import com.example.demo.modules.cancha.entity.EstadoCancha;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class CanchaResponseDto extends BaseDto {

    private String nombre;
    private String descripcion;
    private EstadoCancha estado;
    private String ubicacion;
    private TipoCanchaInfoDto tipoCancha;
    private Long totalReservas;
}
