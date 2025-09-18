package com.example.demo.modules.administrador.controller;

import com.example.demo.common.dto.ApiResponseDto;
import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.administrador.dto.AdministradorRequestDto;
import com.example.demo.modules.administrador.dto.AdministradorResponseDto;
import com.example.demo.modules.administrador.dto.LoginRequestDto;
import com.example.demo.modules.administrador.dto.LoginResponseDto;
import com.example.demo.modules.administrador.entity.Rol;
import com.example.demo.modules.administrador.service.AdministradorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/administradores")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AdministradorController {

    private final AdministradorService administradorService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<PageResponseDto<AdministradorResponseDto>>> findAll(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        
        log.info("GET /api/v1/administradores - Buscando todos los administradores");
        
        PageResponseDto<AdministradorResponseDto> administradores = administradorService.findAll(pageable);
        
        return ResponseEntity.ok(ApiResponseDto.success("Administradores obtenidos exitosamente", administradores));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<AdministradorResponseDto>> findById(@PathVariable Long id) {
        log.info("GET /api/v1/administradores/{} - Buscando administrador por ID", id);
        
        AdministradorResponseDto administrador = administradorService.findById(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Administrador obtenido exitosamente", administrador));
    }

    @GetMapping("/usuario/{usuario}")
    public ResponseEntity<ApiResponseDto<AdministradorResponseDto>> findByUsuario(@PathVariable String usuario) {
        log.info("GET /api/v1/administradores/usuario/{} - Buscando administrador por usuario", usuario);
        
        AdministradorResponseDto administrador = administradorService.findByUsuario(usuario);
        
        return ResponseEntity.ok(ApiResponseDto.success("Administrador obtenido exitosamente", administrador));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponseDto<AdministradorResponseDto>> findByEmail(@PathVariable String email) {
        log.info("GET /api/v1/administradores/email/{} - Buscando administrador por email", email);
        
        AdministradorResponseDto administrador = administradorService.findByEmail(email);
        
        return ResponseEntity.ok(ApiResponseDto.success("Administrador obtenido exitosamente", administrador));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<AdministradorResponseDto>> create(@Valid @RequestBody AdministradorRequestDto requestDto) {
        log.info("POST /api/v1/administradores - Creando nuevo administrador: {}", requestDto.getUsuario());
        
        AdministradorResponseDto administrador = administradorService.create(requestDto);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Administrador creado exitosamente", administrador));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<AdministradorResponseDto>> update(
            @PathVariable Long id, 
            @Valid @RequestBody AdministradorRequestDto requestDto) {
        
        log.info("PUT /api/v1/administradores/{} - Actualizando administrador", id);
        
        AdministradorResponseDto administrador = administradorService.update(id, requestDto);
        
        return ResponseEntity.ok(ApiResponseDto.success("Administrador actualizado exitosamente", administrador));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/administradores/{} - Eliminando administrador", id);
        
        administradorService.delete(id);
        
        return ResponseEntity.ok(ApiResponseDto.success("Administrador eliminado exitosamente", null));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<LoginResponseDto>> login(@Valid @RequestBody LoginRequestDto requestDto) {
        log.info("POST /api/v1/administradores/login - Intentando login para usuario: {}", requestDto.getUsuario());
        
        LoginResponseDto loginResponse = administradorService.login(requestDto);
        
        return ResponseEntity.ok(ApiResponseDto.success("Login exitoso", loginResponse));
    }

    @GetMapping("/rol/{rol}")
    public ResponseEntity<ApiResponseDto<List<AdministradorResponseDto>>> findByRol(@PathVariable Rol rol) {
        log.info("GET /api/v1/administradores/rol/{} - Buscando administradores por rol", rol);
        
        List<AdministradorResponseDto> administradores = administradorService.findByRol(rol);
        
        return ResponseEntity.ok(ApiResponseDto.success("Administradores obtenidos exitosamente", administradores));
    }

    @GetMapping("/buscar")
    public ResponseEntity<ApiResponseDto<List<AdministradorResponseDto>>> findByNombreContaining(
            @RequestParam String nombre) {
        
        log.info("GET /api/v1/administradores/buscar?nombre={} - Buscando administradores por nombre", nombre);
        
        List<AdministradorResponseDto> administradores = administradorService.findByNombreContaining(nombre);
        
        return ResponseEntity.ok(ApiResponseDto.success("Administradores obtenidos exitosamente", administradores));
    }

    @GetMapping("/estadisticas/rol/{rol}")
    public ResponseEntity<ApiResponseDto<Long>> countByRol(@PathVariable Rol rol) {
        log.info("GET /api/v1/administradores/estadisticas/rol/{} - Contando administradores por rol", rol);
        
        long count = administradorService.countByRol(rol);
        
        return ResponseEntity.ok(ApiResponseDto.success("Conteo obtenido exitosamente", count));
    }
}
