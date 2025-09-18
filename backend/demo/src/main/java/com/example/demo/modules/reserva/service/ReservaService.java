package com.example.demo.modules.reserva.service;

import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.reserva.dto.ReservaRequestDto;
import com.example.demo.modules.reserva.dto.ReservaResponseDto;
import com.example.demo.modules.reserva.dto.UsuarioInfoDto;
import com.example.demo.modules.reserva.dto.CanchaInfoDto;
import com.example.demo.modules.reserva.dto.HorarioInfoDto;
import com.example.demo.modules.reserva.dto.EstadoReservaInfoDto;
import com.example.demo.modules.reserva.dto.PagoInfoDto;
import com.example.demo.modules.reserva.entity.Reserva;
import com.example.demo.modules.reserva.entity.Horario;
import com.example.demo.modules.reserva.entity.EstadoReserva;
import com.example.demo.modules.reserva.entity.Tarifa;
import com.example.demo.modules.cancha.entity.Cancha;
import com.example.demo.modules.usuario.entity.Usuario;
import com.example.demo.modules.reserva.repository.ReservaRepository;
import com.example.demo.modules.reserva.repository.HorarioRepository;
import com.example.demo.modules.reserva.repository.EstadoReservaRepository;
import com.example.demo.modules.reserva.repository.TarifaRepository;
import com.example.demo.modules.cancha.repository.CanchaRepository;
import com.example.demo.modules.usuario.repository.UsuarioRepository;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final HorarioRepository horarioRepository;
    private final EstadoReservaRepository estadoReservaRepository;
    private final TarifaRepository tarifaRepository;
    private final CanchaRepository canchaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<ReservaResponseDto> findAll(Pageable pageable) {
        log.info("Buscando todas las reservas con paginación: {}", pageable);
        
        Page<Reserva> reservas = reservaRepository.findAll(pageable);
        
        return PageResponseDto.<ReservaResponseDto>builder()
                .content(reservas.getContent().stream()
                        .map(this::mapToResponseDto)
                        .collect(Collectors.toList()))
                .page(reservas.getNumber())
                .size(reservas.getSize())
                .totalElements(reservas.getTotalElements())
                .totalPages(reservas.getTotalPages())
                .first(reservas.isFirst())
                .last(reservas.isLast())
                .hasNext(reservas.hasNext())
                .hasPrevious(reservas.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public ReservaResponseDto findById(Long id) {
        log.info("Buscando reserva con ID: {}", id);
        
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + id));
        
        return mapToResponseDto(reserva);
    }

    public ReservaResponseDto create(ReservaRequestDto requestDto) {
        log.info("Creando nueva reserva para usuario: {}, cancha: {}, fecha: {}", 
                requestDto.getIdUsuario(), requestDto.getIdCancha(), requestDto.getFechaReserva());
        
        // Validar que el usuario existe
        Usuario usuario = usuarioRepository.findById(requestDto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + requestDto.getIdUsuario()));
        
        // Validar que la cancha existe
        Cancha cancha = canchaRepository.findById(requestDto.getIdCancha())
                .orElseThrow(() -> new ResourceNotFoundException("Cancha no encontrada con ID: " + requestDto.getIdCancha()));
        
        // Validar que el horario existe
        Horario horario = horarioRepository.findById(requestDto.getIdHorario())
                .orElseThrow(() -> new ResourceNotFoundException("Horario no encontrado con ID: " + requestDto.getIdHorario()));
        
        // Validar disponibilidad
        if (reservaRepository.existsByCanchaAndHorarioAndFechaReserva(cancha, horario, requestDto.getFechaReserva())) {
            throw new BusinessException("La cancha ya está reservada en ese horario y fecha");
        }
        
        // Buscar tarifa correspondiente
        Tarifa tarifa = tarifaRepository.findByTipoCanchaIdAndHorarioId(cancha.getTipoCancha().getIdTipo(), horario.getIdHorario())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró tarifa para el tipo de cancha y horario especificados"));
        
        // Buscar estado de reserva (asumimos que existe un estado "PENDIENTE")
        EstadoReserva estadoReserva = estadoReservaRepository.findByNombre("PENDIENTE")
                .orElseThrow(() -> new ResourceNotFoundException("Estado de reserva 'PENDIENTE' no encontrado"));
        
        Reserva reserva = Reserva.builder()
                .fechaReserva(requestDto.getFechaReserva())
                .observaciones(requestDto.getObservaciones())
                .usuario(usuario)
                .cancha(cancha)
                .horario(horario)
                .estadoReserva(estadoReserva)
                .tarifa(tarifa)
                .build();
        
        Reserva savedReserva = reservaRepository.save(reserva);
        log.info("Reserva creada exitosamente con ID: {}", savedReserva.getIdReserva());
        
        return mapToResponseDto(savedReserva);
    }

    public ReservaResponseDto update(Long id, ReservaRequestDto requestDto) {
        log.info("Actualizando reserva con ID: {}", id);
        
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + id));
        
        // Validar que el usuario existe
        Usuario usuario = usuarioRepository.findById(requestDto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + requestDto.getIdUsuario()));
        
        // Validar que la cancha existe
        Cancha cancha = canchaRepository.findById(requestDto.getIdCancha())
                .orElseThrow(() -> new ResourceNotFoundException("Cancha no encontrada con ID: " + requestDto.getIdCancha()));
        
        // Validar que el horario existe
        Horario horario = horarioRepository.findById(requestDto.getIdHorario())
                .orElseThrow(() -> new ResourceNotFoundException("Horario no encontrado con ID: " + requestDto.getIdHorario()));
        
        // Validar disponibilidad (excluyendo la reserva actual)
        if (!reserva.getCancha().equals(cancha) || !reserva.getHorario().equals(horario) || !reserva.getFechaReserva().equals(requestDto.getFechaReserva())) {
            if (reservaRepository.existsByCanchaAndHorarioAndFechaReserva(cancha, horario, requestDto.getFechaReserva())) {
                throw new BusinessException("La cancha ya está reservada en ese horario y fecha");
            }
        }
        
        // Buscar tarifa correspondiente
        Tarifa tarifa = tarifaRepository.findByTipoCanchaIdAndHorarioId(cancha.getTipoCancha().getIdTipo(), horario.getIdHorario())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró tarifa para el tipo de cancha y horario especificados"));
        
        reserva.setFechaReserva(requestDto.getFechaReserva());
        reserva.setObservaciones(requestDto.getObservaciones());
        reserva.setUsuario(usuario);
        reserva.setCancha(cancha);
        reserva.setHorario(horario);
        reserva.setTarifa(tarifa);
        
        Reserva updatedReserva = reservaRepository.save(reserva);
        log.info("Reserva actualizada exitosamente con ID: {}", updatedReserva.getIdReserva());
        
        return mapToResponseDto(updatedReserva);
    }

    public void delete(Long id) {
        log.info("Eliminando reserva con ID: {}", id);
        
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con ID: " + id));
        
        reservaRepository.delete(reserva);
        log.info("Reserva eliminada exitosamente con ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<ReservaResponseDto> findByUsuarioId(Long idUsuario) {
        log.info("Buscando reservas por usuario ID: {}", idUsuario);
        
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + idUsuario));
        
        return reservaRepository.findByUsuario(usuario).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReservaResponseDto> findByFechaReserva(LocalDate fecha) {
        log.info("Buscando reservas por fecha: {}", fecha);
        
        return reservaRepository.findByFechaReserva(fecha).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countByFechaReserva(LocalDate fecha) {
        log.info("Contando reservas por fecha: {}", fecha);
        return reservaRepository.countByFechaReserva(fecha);
    }

    private ReservaResponseDto mapToResponseDto(Reserva reserva) {
        return ReservaResponseDto.builder()
                .id(reserva.getIdReserva())
                .fechaReserva(reserva.getFechaReserva())
                .observaciones(reserva.getObservaciones())
                .usuario(UsuarioInfoDto.builder()
                        .id(reserva.getUsuario().getIdUsuario())
                        .nombre(reserva.getUsuario().getNombre())
                        .email(reserva.getUsuario().getEmail())
                        .telefono(reserva.getUsuario().getTelefono())
                        .build())
                .cancha(CanchaInfoDto.builder()
                        .id(reserva.getCancha().getIdCancha())
                        .nombre(reserva.getCancha().getNombre())
                        .ubicacion(reserva.getCancha().getUbicacion())
                        .tipoCancha(reserva.getCancha().getTipoCancha().getNombre())
                        .build())
                .horario(HorarioInfoDto.builder()
                        .id(reserva.getHorario().getIdHorario())
                        .horaInicio(reserva.getHorario().getHoraInicio())
                        .horaFin(reserva.getHorario().getHoraFin())
                        .diaSemana(reserva.getHorario().getDiaSemana().name())
                        .build())
                .estadoReserva(EstadoReservaInfoDto.builder()
                        .id(reserva.getEstadoReserva().getIdEstado())
                        .nombre(reserva.getEstadoReserva().getNombre())
                        .descripcion(reserva.getEstadoReserva().getDescripcion())
                        .build())
                .precioTotal(reserva.getTarifa().getPrecio().subtract(reserva.getTarifa().getDescuento()))
                .pago(reserva.getPago() != null ? PagoInfoDto.builder()
                        .id(reserva.getPago().getIdPago())
                        .monto(reserva.getPago().getMonto())
                        .metodoPago(reserva.getPago().getMetodoPago().name())
                        .fechaPago(reserva.getPago().getFechaPago())
                        .estadoPago(reserva.getPago().getEstadoPago().name())
                        .build() : null)
                .fechaCreacion(reserva.getFechaCreacion())
                .fechaActualizacion(reserva.getFechaActualizacion())
                .build();
    }
}
