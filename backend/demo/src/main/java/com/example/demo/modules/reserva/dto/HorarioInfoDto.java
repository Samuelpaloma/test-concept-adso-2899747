package com.example.demo.modules.reserva.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;

@Data
@Builder
public class HorarioInfoDto {
    private Long id;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String diaSemana;
}
