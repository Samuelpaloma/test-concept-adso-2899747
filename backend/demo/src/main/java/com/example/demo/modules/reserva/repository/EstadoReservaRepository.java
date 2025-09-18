package com.example.demo.modules.reserva.repository;

import com.example.demo.modules.reserva.entity.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstadoReservaRepository extends JpaRepository<EstadoReserva, Long> {

    Optional<EstadoReserva> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    @Query("SELECT e FROM EstadoReserva e WHERE e.nombre LIKE %:nombre%")
    List<EstadoReserva> findByNombreContaining(@Param("nombre") String nombre);

    @Query("SELECT e FROM EstadoReserva e ORDER BY e.nombre ASC")
    List<EstadoReserva> findAllOrderByNombre();
}
