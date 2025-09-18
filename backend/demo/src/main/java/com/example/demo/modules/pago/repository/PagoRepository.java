package com.example.demo.modules.pago.repository;

import com.example.demo.modules.pago.entity.Pago;
import com.example.demo.modules.reserva.entity.Reserva;
import com.example.demo.modules.pago.entity.EstadoPago;
import com.example.demo.modules.pago.entity.MetodoPago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByReserva(Reserva reserva);

    List<Pago> findByEstadoPago(EstadoPago estadoPago);

    List<Pago> findByMetodoPago(MetodoPago metodoPago);

    @Query("SELECT p FROM Pago p WHERE p.fechaPago BETWEEN :fechaInicio AND :fechaFin")
    List<Pago> findByFechaPagoBetween(@Param("fechaInicio") LocalDateTime fechaInicio, 
                                     @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT p FROM Pago p WHERE p.monto >= :montoMinimo AND p.monto <= :montoMaximo")
    List<Pago> findByMontoBetween(@Param("montoMinimo") BigDecimal montoMinimo, 
                                 @Param("montoMaximo") BigDecimal montoMaximo);

    @Query("SELECT p FROM Pago p WHERE p.estadoPago = :estado")
    Page<Pago> findByEstadoPagoPaginado(@Param("estado") EstadoPago estado, Pageable pageable);

    @Query("SELECT SUM(p.monto) FROM Pago p WHERE p.estadoPago = :estado AND p.fechaPago BETWEEN :fechaInicio AND :fechaFin")
    BigDecimal sumMontoByEstadoPagoAndFechaPagoBetween(@Param("estado") EstadoPago estado, 
                                                      @Param("fechaInicio") LocalDateTime fechaInicio, 
                                                      @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT COUNT(p) FROM Pago p WHERE p.estadoPago = :estado")
    long countByEstadoPago(@Param("estado") EstadoPago estado);

    @Query("SELECT p FROM Pago p WHERE p.reserva.idReserva = :idReserva")
    Optional<Pago> findByReservaId(@Param("idReserva") Long idReserva);
}
