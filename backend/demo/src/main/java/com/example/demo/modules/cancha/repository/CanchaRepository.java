package com.example.demo.modules.cancha.repository;

import com.example.demo.modules.cancha.entity.Cancha;
import com.example.demo.modules.cancha.entity.EstadoCancha;
import com.example.demo.modules.cancha.entity.TipoCancha;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CanchaRepository extends JpaRepository<Cancha, Long> {

    List<Cancha> findByEstado(EstadoCancha estado);

    List<Cancha> findByTipoCancha(TipoCancha tipoCancha);

    @Query("SELECT c FROM Cancha c WHERE c.estado = :estado AND c.tipoCancha = :tipoCancha")
    List<Cancha> findByEstadoAndTipoCancha(@Param("estado") EstadoCancha estado, 
                                          @Param("tipoCancha") TipoCancha tipoCancha);

    @Query("SELECT c FROM Cancha c WHERE c.nombre LIKE %:nombre%")
    List<Cancha> findByNombreContaining(@Param("nombre") String nombre);

    @Query("SELECT c FROM Cancha c WHERE c.ubicacion LIKE %:ubicacion%")
    List<Cancha> findByUbicacionContaining(@Param("ubicacion") String ubicacion);

    @Query("SELECT c FROM Cancha c WHERE c.estado = :estado")
    Page<Cancha> findByEstadoPaginado(@Param("estado") EstadoCancha estado, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Cancha c WHERE c.estado = :estado")
    long countByEstado(@Param("estado") EstadoCancha estado);

    @Query("SELECT c FROM Cancha c WHERE c.tipoCancha.idTipo = :idTipoCancha")
    List<Cancha> findByTipoCanchaId(@Param("idTipoCancha") Long idTipoCancha);
}
