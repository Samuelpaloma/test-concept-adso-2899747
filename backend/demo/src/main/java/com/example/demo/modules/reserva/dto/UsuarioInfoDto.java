package com.example.demo.modules.reserva.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UsuarioInfoDto {
    private Long id;
    private String nombre;
    private String email;
    private String telefono;
}
