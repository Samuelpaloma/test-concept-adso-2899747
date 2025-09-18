package com.example.demo.modules.reserva.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CanchaInfoDto {
    private Long id;
    private String nombre;
    private String ubicacion;
    private String tipoCancha;
}
