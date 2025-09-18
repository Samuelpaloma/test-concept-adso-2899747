package com.example.demo.modules.administrador.service;

import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.administrador.dto.AdministradorRequestDto;
import com.example.demo.modules.administrador.dto.AdministradorResponseDto;
import com.example.demo.modules.administrador.dto.LoginRequestDto;
import com.example.demo.modules.administrador.dto.LoginResponseDto;
import com.example.demo.modules.administrador.entity.Administrador;
import com.example.demo.modules.administrador.entity.Rol;
import com.example.demo.modules.administrador.repository.AdministradorRepository;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdministradorService {

    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public PageResponseDto<AdministradorResponseDto> findAll(Pageable pageable) {
        log.info("Buscando todos los administradores con paginación: {}", pageable);
        
        Page<Administrador> administradores = administradorRepository.findAll(pageable);
        
        return PageResponseDto.<AdministradorResponseDto>builder()
                .content(administradores.getContent().stream()
                        .map(this::mapToResponseDto)
                        .collect(Collectors.toList()))
                .page(administradores.getNumber())
                .size(administradores.getSize())
                .totalElements(administradores.getTotalElements())
                .totalPages(administradores.getTotalPages())
                .first(administradores.isFirst())
                .last(administradores.isLast())
                .hasNext(administradores.hasNext())
                .hasPrevious(administradores.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public AdministradorResponseDto findById(Long id) {
        log.info("Buscando administrador con ID: {}", id);
        
        Administrador administrador = administradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Administrador no encontrado con ID: " + id));
        
        return mapToResponseDto(administrador);
    }

    @Transactional(readOnly = true)
    public AdministradorResponseDto findByUsuario(String usuario) {
        log.info("Buscando administrador con usuario: {}", usuario);
        
        Administrador administrador = administradorRepository.findByUsuario(usuario)
                .orElseThrow(() -> new ResourceNotFoundException("Administrador no encontrado con usuario: " + usuario));
        
        return mapToResponseDto(administrador);
    }

    @Transactional(readOnly = true)
    public AdministradorResponseDto findByEmail(String email) {
        log.info("Buscando administrador con email: {}", email);
        
        Administrador administrador = administradorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Administrador no encontrado con email: " + email));
        
        return mapToResponseDto(administrador);
    }

    public AdministradorResponseDto create(AdministradorRequestDto requestDto) {
        log.info("Creando nuevo administrador: {}", requestDto.getUsuario());
        
        if (administradorRepository.existsByUsuario(requestDto.getUsuario())) {
            throw new BusinessException("Ya existe un administrador con el usuario: " + requestDto.getUsuario());
        }
        
        if (administradorRepository.existsByEmail(requestDto.getEmail())) {
            throw new BusinessException("Ya existe un administrador con el email: " + requestDto.getEmail());
        }
        
        Administrador administrador = Administrador.builder()
                .usuario(requestDto.getUsuario())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .nombre(requestDto.getNombre())
                .email(requestDto.getEmail())
                .rol(requestDto.getRol() != null ? requestDto.getRol() : Rol.ADMIN)
                .build();
        
        Administrador savedAdministrador = administradorRepository.save(administrador);
        log.info("Administrador creado exitosamente con ID: {}", savedAdministrador.getIdAdmin());
        
        return mapToResponseDto(savedAdministrador);
    }

    public AdministradorResponseDto update(Long id, AdministradorRequestDto requestDto) {
        log.info("Actualizando administrador con ID: {}", id);
        
        Administrador administrador = administradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Administrador no encontrado con ID: " + id));
        
        // Verificar si el usuario ya existe en otro administrador
        if (!administrador.getUsuario().equals(requestDto.getUsuario()) && 
            administradorRepository.existsByUsuario(requestDto.getUsuario())) {
            throw new BusinessException("Ya existe un administrador con el usuario: " + requestDto.getUsuario());
        }
        
        // Verificar si el email ya existe en otro administrador
        if (!administrador.getEmail().equals(requestDto.getEmail()) && 
            administradorRepository.existsByEmail(requestDto.getEmail())) {
            throw new BusinessException("Ya existe un administrador con el email: " + requestDto.getEmail());
        }
        
        administrador.setUsuario(requestDto.getUsuario());
        administrador.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        administrador.setNombre(requestDto.getNombre());
        administrador.setEmail(requestDto.getEmail());
        if (requestDto.getRol() != null) {
            administrador.setRol(requestDto.getRol());
        }
        
        Administrador updatedAdministrador = administradorRepository.save(administrador);
        log.info("Administrador actualizado exitosamente con ID: {}", updatedAdministrador.getIdAdmin());
        
        return mapToResponseDto(updatedAdministrador);
    }

    public void delete(Long id) {
        log.info("Eliminando administrador con ID: {}", id);
        
        Administrador administrador = administradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Administrador no encontrado con ID: " + id));
        
        administradorRepository.delete(administrador);
        log.info("Administrador eliminado exitosamente con ID: {}", id);
    }

    @Transactional(readOnly = true)
    public LoginResponseDto login(LoginRequestDto requestDto) {
        log.info("Intentando login para usuario: {}", requestDto.getUsuario());
        
        Administrador administrador = administradorRepository.findByUsuario(requestDto.getUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Credenciales inválidas"));
        
        if (!passwordEncoder.matches(requestDto.getPassword(), administrador.getPassword())) {
            throw new BusinessException("Credenciales inválidas");
        }
        
        // Aquí se generaría el JWT token en una implementación real
        String token = "jwt-token-placeholder"; // TODO: Implementar JWT
        
        log.info("Login exitoso para usuario: {}", requestDto.getUsuario());
        
        return LoginResponseDto.builder()
                .token(token)
                .tipoToken("Bearer")
                .administrador(mapToResponseDto(administrador))
                .build();
    }

    @Transactional(readOnly = true)
    public List<AdministradorResponseDto> findByRol(Rol rol) {
        log.info("Buscando administradores por rol: {}", rol);
        
        return administradorRepository.findByRol(rol).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdministradorResponseDto> findByNombreContaining(String nombre) {
        log.info("Buscando administradores por nombre que contenga: {}", nombre);
        
        return administradorRepository.findByNombreContaining(nombre).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countByRol(Rol rol) {
        log.info("Contando administradores por rol: {}", rol);
        return administradorRepository.countByRol(rol);
    }

    private AdministradorResponseDto mapToResponseDto(Administrador administrador) {
        return AdministradorResponseDto.builder()
                .id(administrador.getIdAdmin())
                .usuario(administrador.getUsuario())
                .nombre(administrador.getNombre())
                .email(administrador.getEmail())
                .rol(administrador.getRol())
                .fechaCreacion(administrador.getFechaCreacion())
                .fechaActualizacion(administrador.getFechaActualizacion())
                .build();
    }
}
