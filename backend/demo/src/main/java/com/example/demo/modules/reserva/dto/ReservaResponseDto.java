package com.example.demo.modules.reserva.dto;

import com.example.demo.common.dto.BaseDto;
import com.example.demo.modules.reserva.entity.EstadoReserva;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class ReservaResponseDto extends BaseDto {

    private LocalDate fechaReserva;
    private String observaciones;
    private UsuarioInfoDto usuario;
    private CanchaInfoDto cancha;
    private HorarioInfoDto horario;
    private EstadoReservaInfoDto estadoReserva;
    private BigDecimal precioTotal;
    private PagoInfoDto pago;
}
