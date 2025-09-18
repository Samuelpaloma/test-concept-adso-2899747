package com.example.demo.modules.cancha.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TipoCanchaInfoDto {
    private Long id;
    private String nombre;
    private Integer capacidadMaxima;
}
