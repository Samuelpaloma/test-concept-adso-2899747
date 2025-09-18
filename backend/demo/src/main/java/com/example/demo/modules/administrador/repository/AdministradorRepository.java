package com.example.demo.modules.administrador.repository;

import com.example.demo.modules.administrador.entity.Administrador;
import com.example.demo.modules.administrador.entity.Rol;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {

    Optional<Administrador> findByUsuario(String usuario);

    Optional<Administrador> findByEmail(String email);

    boolean existsByUsuario(String usuario);

    boolean existsByEmail(String email);

    List<Administrador> findByRol(Rol rol);

    @Query("SELECT a FROM Administrador a WHERE a.nombre LIKE %:nombre%")
    List<Administrador> findByNombreContaining(@Param("nombre") String nombre);

    @Query("SELECT a FROM Administrador a WHERE a.rol = :rol")
    Page<Administrador> findByRolPaginado(@Param("rol") Rol rol, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Administrador a WHERE a.rol = :rol")
    long countByRol(@Param("rol") Rol rol);
}
