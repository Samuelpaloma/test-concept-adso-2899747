package com.example.demo.modules.reserva.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EstadoReservaInfoDto {
    private Long id;
    private String nombre;
    private String descripcion;
}
