package com.example.demo.modules.cancha.repository;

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
public interface TipoCanchaRepository extends JpaRepository<TipoCancha, Long> {

    Optional<TipoCancha> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    @Query("SELECT t FROM TipoCancha t WHERE t.nombre LIKE %:nombre%")
    List<TipoCancha> findByNombreContaining(@Param("nombre") String nombre);

    @Query("SELECT t FROM TipoCancha t WHERE t.capacidadMaxima >= :capacidadMinima")
    List<TipoCancha> findByCapacidadMaximaGreaterThanEqual(@Param("capacidadMinima") Integer capacidadMinima);

    @Query("SELECT t FROM TipoCancha t WHERE t.capacidadMaxima BETWEEN :capacidadMinima AND :capacidadMaxima")
    List<TipoCancha> findByCapacidadMaximaBetween(@Param("capacidadMinima") Integer capacidadMinima, 
                                                 @Param("capacidadMaxima") Integer capacidadMaxima);

    @Query("SELECT t FROM TipoCancha t ORDER BY t.nombre ASC")
    Page<TipoCancha> findAllOrderByNombre(Pageable pageable);
}
