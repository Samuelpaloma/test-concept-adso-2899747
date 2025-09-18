package com.example.demo.modules.usuario.dto;

import com.example.demo.common.dto.BaseDto;
import com.example.demo.modules.usuario.entity.EstadoUsuario;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class UsuarioResponseDto extends BaseDto {

    private String nombre;
    private String email;
    private String telefono;
    private EstadoUsuario estado;
    private Long totalReservas;
}
