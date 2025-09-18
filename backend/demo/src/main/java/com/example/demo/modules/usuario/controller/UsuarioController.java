package com.example.demo.modules.usuario.controller;

import com.example.demo.common.dto.ApiResponseDto;
import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.usuario.dto.UsuarioRequestDto;
import com.example.demo.modules.usuario.dto.UsuarioResponseDto;
import com.example.demo.modules.usuario.entity.EstadoUsuario;
import com.example.demo.modules.usuario.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<PageResponseDto<UsuarioResponseDto>>> findAll(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        
        log.info("GET /api/v1/usuarios - Buscando todos los usuarios");
        
        PageResponseDto<UsuarioResponseDto> usuarios = usuarioService.findAll(pageable);
        
        return ResponseEntity.ok(ApiResponseDto.success("Usuarios obtenidos exitosamente", usuarios));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<UsuarioResponseDto>> findById(@PathVariable Long id) {
        log.info("GET /api/v1/usuarios/{} - Buscando usuario por ID", id);
        
        UsuarioResponseDto usuario = usuarioService.findById(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Usuario obtenido exitosamente", usuario));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponseDto<UsuarioResponseDto>> findByEmail(@PathVariable String email) {
        log.info("GET /api/v1/usuarios/email/{} - Buscando usuario por email", email);
        
        UsuarioResponseDto usuario = usuarioService.findByEmail(email);
        
        return ResponseEntity.ok(ApiResponseDto.success("Usuario obtenido exitosamente", usuario));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<UsuarioResponseDto>> create(@Valid @RequestBody UsuarioRequestDto requestDto) {
        log.info("POST /api/v1/usuarios - Creando nuevo usuario: {}", requestDto.getEmail());
        
        UsuarioResponseDto usuario = usuarioService.create(requestDto);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Usuario creado exitosamente", usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<UsuarioResponseDto>> update(
            @PathVariable Long id, 
            @Valid @RequestBody UsuarioRequestDto requestDto) {
        
        log.info("PUT /api/v1/usuarios/{} - Actualizando usuario", id);
        
        UsuarioResponseDto usuario = usuarioService.update(id, requestDto);
        
        return ResponseEntity.ok(ApiResponseDto.success("Usuario actualizado exitosamente", usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/usuarios/{} - Eliminando usuario", id);
        
        usuarioService.delete(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Usuario eliminado exitosamente", null));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<ApiResponseDto<List<UsuarioResponseDto>>> findByEstado(@PathVariable EstadoUsuario estado) {
        log.info("GET /api/v1/usuarios/estado/{} - Buscando usuarios por estado", estado);
        
        List<UsuarioResponseDto> usuarios = usuarioService.findByEstado(estado);
        
        return ResponseEntity.ok(ApiResponseDto.success("Usuarios obtenidos exitosamente", usuarios));
    }

    @GetMapping("/buscar")
    public ResponseEntity<ApiResponseDto<List<UsuarioResponseDto>>> findByNombreContaining(
            @RequestParam String nombre) {
        
        log.info("GET /api/v1/usuarios/buscar?nombre={} - Buscando usuarios por nombre", nombre);
        
        List<UsuarioResponseDto> usuarios = usuarioService.findByNombreContaining(nombre);
        
        return ResponseEntity.ok(ApiResponseDto.success("Usuarios obtenidos exitosamente", usuarios));
    }

    @GetMapping("/fecha-registro")
    public ResponseEntity<ApiResponseDto<List<UsuarioResponseDto>>> findByFechaRegistroBetween(
            @RequestParam LocalDateTime fechaInicio,
            @RequestParam LocalDateTime fechaFin) {
        
        log.info("GET /api/v1/usuarios/fecha-registro - Buscando usuarios por fecha de registro entre {} y {}", 
                fechaInicio, fechaFin);
        
        List<UsuarioResponseDto> usuarios = usuarioService.findByFechaRegistroBetween(fechaInicio, fechaFin);
        
        return ResponseEntity.ok(ApiResponseDto.success("Usuarios obtenidos exitosamente", usuarios));
    }

    @GetMapping("/estadisticas/{estado}")
    public ResponseEntity<ApiResponseDto<Long>> countByEstado(@PathVariable EstadoUsuario estado) {
        log.info("GET /api/v1/usuarios/estadisticas/{} - Contando usuarios por estado", estado);
        
        long count = usuarioService.countByEstado(estado);
        
        return ResponseEntity.ok(ApiResponseDto.success("Conteo obtenido exitosamente", count));
    }
}
