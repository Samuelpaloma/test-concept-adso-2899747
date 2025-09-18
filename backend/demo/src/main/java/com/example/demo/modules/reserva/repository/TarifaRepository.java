package com.example.demo.modules.reserva.repository;

import com.example.demo.modules.reserva.entity.Tarifa;
import com.example.demo.modules.cancha.entity.TipoCancha;
import com.example.demo.modules.reserva.entity.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, Long> {

    List<Tarifa> findByTipoCancha(TipoCancha tipoCancha);

    List<Tarifa> findByHorario(Horario horario);

    @Query("SELECT t FROM Tarifa t WHERE t.tipoCancha = :tipoCancha AND t.horario = :horario")
    Optional<Tarifa> findByTipoCanchaAndHorario(@Param("tipoCancha") TipoCancha tipoCancha, 
                                               @Param("horario") Horario horario);

    @Query("SELECT t FROM Tarifa t WHERE t.tipoCancha.idTipo = :idTipoCancha AND t.horario.idHorario = :idHorario")
    Optional<Tarifa> findByTipoCanchaIdAndHorarioId(@Param("idTipoCancha") Long idTipoCancha, 
                                                   @Param("idHorario") Long idHorario);

    @Query("SELECT t FROM Tarifa t WHERE t.precio >= :precioMinimo AND t.precio <= :precioMaximo")
    List<Tarifa> findByPrecioBetween(@Param("precioMinimo") BigDecimal precioMinimo, 
                                    @Param("precioMaximo") BigDecimal precioMaximo);

    @Query("SELECT t FROM Tarifa t WHERE t.fechaVigencia >= :fechaVigencia OR t.fechaVigencia IS NULL")
    List<Tarifa> findByFechaVigenciaGreaterThanEqualOrFechaVigenciaIsNull(@Param("fechaVigencia") LocalDate fechaVigencia);

    @Query("SELECT t FROM Tarifa t WHERE t.tipoCancha.idTipo = :idTipoCancha")
    List<Tarifa> findByTipoCanchaId(@Param("idTipoCancha") Long idTipoCancha);

    @Query("SELECT t FROM Tarifa t WHERE t.horario.idHorario = :idHorario")
    List<Tarifa> findByHorarioId(@Param("idHorario") Long idHorario);

    @Query("SELECT t FROM Tarifa t WHERE t.descuento > 0")
    List<Tarifa> findConDescuento();

    @Query("SELECT AVG(t.precio) FROM Tarifa t WHERE t.tipoCancha = :tipoCancha")
    BigDecimal findPrecioPromedioByTipoCancha(@Param("tipoCancha") TipoCancha tipoCancha);
}
