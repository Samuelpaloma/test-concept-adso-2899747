package com.example.demo.modules.usuario.service;

import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.usuario.dto.UsuarioRequestDto;
import com.example.demo.modules.usuario.dto.UsuarioResponseDto;
import com.example.demo.modules.usuario.entity.Usuario;
import com.example.demo.modules.usuario.entity.EstadoUsuario;
import com.example.demo.modules.usuario.repository.UsuarioRepository;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<UsuarioResponseDto> findAll(Pageable pageable) {
        log.info("Buscando todos los usuarios con paginación: {}", pageable);
        
        Page<Usuario> usuarios = usuarioRepository.findAll(pageable);
        
        return PageResponseDto.<UsuarioResponseDto>builder()
                .content(usuarios.getContent().stream()
                        .map(usuario -> mapToResponseDto(usuario))
                        .collect(Collectors.toList()))
                .page(usuarios.getNumber())
                .size(usuarios.getSize())
                .totalElements(usuarios.getTotalElements())
                .totalPages(usuarios.getTotalPages())
                .first(usuarios.isFirst())
                .last(usuarios.isLast())
                .hasNext(usuarios.hasNext())
                .hasPrevious(usuarios.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDto findById(Long id) {
        log.info("Buscando usuario con ID: {}", id);
        
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        
        return mapToResponseDto(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDto findByEmail(String email) {
        log.info("Buscando usuario con email: {}", email);
        
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));
        
        return mapToResponseDto(usuario);
    }

    public UsuarioResponseDto create(UsuarioRequestDto requestDto) {
        log.info("Creando nuevo usuario: {}", requestDto.getEmail());
        
        if (usuarioRepository.existsByEmail(requestDto.getEmail())) {
            throw new BusinessException("Ya existe un usuario con el email: " + requestDto.getEmail());
        }
        
        Usuario usuario = Usuario.builder()
                .nombre(requestDto.getNombre())
                .email(requestDto.getEmail())
                .telefono(requestDto.getTelefono())
                .estado(requestDto.getEstado() != null ? requestDto.getEstado() : EstadoUsuario.ACTIVO)
                .build();
        
        Usuario savedUsuario = usuarioRepository.save(usuario);
        log.info("Usuario creado exitosamente con ID: {}", savedUsuario.getIdUsuario());
        
        return mapToResponseDto(savedUsuario);
    }

    public UsuarioResponseDto update(Long id, UsuarioRequestDto requestDto) {
        log.info("Actualizando usuario con ID: {}", id);
        
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        
        // Verificar si el email ya existe en otro usuario
        if (!usuario.getEmail().equals(requestDto.getEmail()) && 
            usuarioRepository.existsByEmail(requestDto.getEmail())) {
            throw new BusinessException("Ya existe un usuario con el email: " + requestDto.getEmail());
        }
        
        usuario.setNombre(requestDto.getNombre());
        usuario.setEmail(requestDto.getEmail());
        usuario.setTelefono(requestDto.getTelefono());
        if (requestDto.getEstado() != null) {
            usuario.setEstado(requestDto.getEstado());
        }
        
        Usuario updatedUsuario = usuarioRepository.save(usuario);
        log.info("Usuario actualizado exitosamente con ID: {}", updatedUsuario.getIdUsuario());
        
        return mapToResponseDto(updatedUsuario);
    }

    public void delete(Long id) {
        log.info("Eliminando usuario con ID: {}", id);
        
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        
        usuarioRepository.delete(usuario);
        log.info("Usuario eliminado exitosamente con ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDto> findByEstado(EstadoUsuario estado) {
        log.info("Buscando usuarios por estado: {}", estado);
        
        return usuarioRepository.findByEstado(estado).stream()
                .map(usuario -> mapToResponseDto(usuario))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDto> findByNombreContaining(String nombre) {
        log.info("Buscando usuarios por nombre que contenga: {}", nombre);
        
        return usuarioRepository.findByNombreContaining(nombre).stream()
                .map(usuario -> mapToResponseDto(usuario))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDto> findByFechaRegistroBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.info("Buscando usuarios por fecha de registro entre: {} y {}", fechaInicio, fechaFin);
        
        return usuarioRepository.findByFechaRegistroBetween(fechaInicio, fechaFin).stream()
                .map(usuario -> mapToResponseDto(usuario))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countByEstado(EstadoUsuario estado) {
        log.info("Contando usuarios por estado: {}", estado);
        return usuarioRepository.countByEstado(estado);
    }

    private UsuarioResponseDto mapToResponseDto(Usuario usuario) {
        return UsuarioResponseDto.builder()
                .id(usuario.getIdUsuario())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .telefono(usuario.getTelefono())
                .estado(usuario.getEstado())
                .fechaCreacion(usuario.getFechaRegistro())
                .fechaActualizacion(usuario.getFechaActualizacion())
                .totalReservas(usuario.getReservas() != null ? (long) usuario.getReservas().size() : 0L)
                .build();
    }
}
