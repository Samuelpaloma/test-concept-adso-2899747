package com.example.demo.modules.administrador.dto;

import com.example.demo.common.dto.BaseDto;
import com.example.demo.modules.administrador.entity.Rol;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class AdministradorResponseDto extends BaseDto {

    private String usuario;
    private String nombre;
    private String email;
    private Rol rol;
}
