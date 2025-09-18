package com.example.demo.modules.usuario.repository;

import com.example.demo.modules.usuario.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Usuario> findByEstado(com.example.demo.modules.usuario.entity.EstadoUsuario estado);

    @Query("SELECT u FROM Usuario u WHERE u.nombre LIKE %:nombre%")
    List<Usuario> findByNombreContaining(@Param("nombre") String nombre);

    @Query("SELECT u FROM Usuario u WHERE u.fechaRegistro BETWEEN :fechaInicio AND :fechaFin")
    List<Usuario> findByFechaRegistroBetween(@Param("fechaInicio") LocalDateTime fechaInicio, 
                                           @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT u FROM Usuario u WHERE u.estado = :estado")
    Page<Usuario> findByEstadoPaginado(@Param("estado") com.example.demo.modules.usuario.entity.EstadoUsuario estado, 
                                      Pageable pageable);

    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.estado = :estado")
    long countByEstado(@Param("estado") com.example.demo.modules.usuario.entity.EstadoUsuario estado);
}
