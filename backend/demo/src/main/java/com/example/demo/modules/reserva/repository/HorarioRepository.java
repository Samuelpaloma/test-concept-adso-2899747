package com.example.demo.modules.reserva.repository;

import com.example.demo.modules.reserva.entity.Horario;
import com.example.demo.modules.reserva.entity.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    List<Horario> findByDiaSemana(DiaSemana diaSemana);

    List<Horario> findByDisponible(Boolean disponible);

    @Query("SELECT h FROM Horario h WHERE h.diaSemana = :diaSemana AND h.disponible = :disponible")
    List<Horario> findByDiaSemanaAndDisponible(@Param("diaSemana") DiaSemana diaSemana, 
                                              @Param("disponible") Boolean disponible);

    @Query("SELECT h FROM Horario h WHERE h.horaInicio >= :horaInicio AND h.horaFin <= :horaFin")
    List<Horario> findByHoraInicioGreaterThanEqualAndHoraFinLessThanEqual(@Param("horaInicio") LocalTime horaInicio, 
                                                                         @Param("horaFin") LocalTime horaFin);

    @Query("SELECT h FROM Horario h WHERE h.diaSemana = :diaSemana AND h.horaInicio >= :horaInicio AND h.horaFin <= :horaFin")
    List<Horario> findByDiaSemanaAndHoraInicioGreaterThanEqualAndHoraFinLessThanEqual(@Param("diaSemana") DiaSemana diaSemana, 
                                                                                      @Param("horaInicio") LocalTime horaInicio, 
                                                                                      @Param("horaFin") LocalTime horaFin);

    @Query("SELECT h FROM Horario h WHERE h.disponible = true ORDER BY h.diaSemana, h.horaInicio")
    List<Horario> findDisponiblesOrderByDiaSemanaAndHoraInicio();

    @Query("SELECT COUNT(h) FROM Horario h WHERE h.diaSemana = :diaSemana AND h.disponible = :disponible")
    long countByDiaSemanaAndDisponible(@Param("diaSemana") DiaSemana diaSemana, 
                                      @Param("disponible") Boolean disponible);
}
