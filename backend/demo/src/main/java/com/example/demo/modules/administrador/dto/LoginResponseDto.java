package com.example.demo.modules.administrador.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponseDto {
    private String token;
    private String tipoToken;
    private AdministradorResponseDto administrador;
}
