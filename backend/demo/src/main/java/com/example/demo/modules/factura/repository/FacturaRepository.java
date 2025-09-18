package com.example.demo.modules.factura.repository;

import com.example.demo.modules.factura.entity.Factura;
import com.example.demo.modules.pago.entity.Pago;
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
public interface FacturaRepository extends JpaRepository<Factura, Long> {

    Optional<Factura> findByNumeroFactura(String numeroFactura);

    List<Factura> findByPago(Pago pago);

    @Query("SELECT f FROM Factura f WHERE f.emailEnviado = :emailEnviado")
    List<Factura> findByEmailEnviado(@Param("emailEnviado") Boolean emailEnviado);

    @Query("SELECT f FROM Factura f WHERE f.fechaEmision BETWEEN :fechaInicio AND :fechaFin")
    List<Factura> findByFechaEmisionBetween(@Param("fechaInicio") LocalDateTime fechaInicio, 
                                           @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT f FROM Factura f WHERE f.total >= :totalMinimo AND f.total <= :totalMaximo")
    List<Factura> findByTotalBetween(@Param("totalMinimo") BigDecimal totalMinimo, 
                                    @Param("totalMaximo") BigDecimal totalMaximo);

    @Query("SELECT f FROM Factura f WHERE f.emailEnviado = :emailEnviado")
    Page<Factura> findByEmailEnviadoPaginado(@Param("emailEnviado") Boolean emailEnviado, Pageable pageable);

    @Query("SELECT SUM(f.total) FROM Factura f WHERE f.fechaEmision BETWEEN :fechaInicio AND :fechaFin")
    BigDecimal sumTotalByFechaEmisionBetween(@Param("fechaInicio") LocalDateTime fechaInicio, 
                                            @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT COUNT(f) FROM Factura f WHERE f.emailEnviado = :emailEnviado")
    long countByEmailEnviado(@Param("emailEnviado") Boolean emailEnviado);

    @Query("SELECT f FROM Factura f WHERE f.pago.idPago = :idPago")
    Optional<Factura> findByPagoId(@Param("idPago") Long idPago);

    boolean existsByNumeroFactura(String numeroFactura);
}
