package com.example.demo.modules.reserva.repository;

import com.example.demo.modules.reserva.entity.Reserva;
import com.example.demo.modules.cancha.entity.Cancha;
import com.example.demo.modules.reserva.entity.Horario;
import com.example.demo.modules.usuario.entity.Usuario;
import com.example.demo.modules.reserva.entity.EstadoReserva;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuario(Usuario usuario);

    List<Reserva> findByCancha(Cancha cancha);

    List<Reserva> findByEstadoReserva(EstadoReserva estadoReserva);

    @Query("SELECT r FROM Reserva r WHERE r.fechaReserva = :fecha")
    List<Reserva> findByFechaReserva(@Param("fecha") LocalDate fecha);

    @Query("SELECT r FROM Reserva r WHERE r.cancha = :cancha AND r.horario = :horario AND r.fechaReserva = :fecha")
    Optional<Reserva> findByCanchaAndHorarioAndFechaReserva(@Param("cancha") Cancha cancha, 
                                                           @Param("horario") Horario horario, 
                                                           @Param("fecha") LocalDate fecha);

    @Query("SELECT COUNT(r) > 0 FROM Reserva r WHERE r.cancha = :cancha AND r.horario = :horario AND r.fechaReserva = :fecha")
    boolean existsByCanchaAndHorarioAndFechaReserva(@Param("cancha") Cancha cancha, 
                                                   @Param("horario") Horario horario, 
                                                   @Param("fecha") LocalDate fecha);

    @Query("SELECT r FROM Reserva r WHERE r.usuario = :usuario AND r.fechaReserva BETWEEN :fechaInicio AND :fechaFin")
    List<Reserva> findByUsuarioAndFechaReservaBetween(@Param("usuario") Usuario usuario, 
                                                     @Param("fechaInicio") LocalDate fechaInicio, 
                                                     @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT r FROM Reserva r WHERE r.fechaReserva = :fecha AND r.estadoReserva = :estado")
    List<Reserva> findByFechaReservaAndEstadoReserva(@Param("fecha") LocalDate fecha, 
                                                    @Param("estado") EstadoReserva estado);

    @Query("SELECT r FROM Reserva r WHERE r.estadoReserva = :estado")
    Page<Reserva> findByEstadoReservaPaginado(@Param("estado") EstadoReserva estado, Pageable pageable);

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.fechaReserva = :fecha")
    long countByFechaReserva(@Param("fecha") LocalDate fecha);

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.estadoReserva = :estado")
    long countByEstadoReserva(@Param("estado") EstadoReserva estado);
}
