package com.example.demo.modules.cancha.service;

import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.cancha.dto.TipoCanchaRequestDto;
import com.example.demo.modules.cancha.dto.TipoCanchaResponseDto;
import com.example.demo.modules.cancha.entity.TipoCancha;
import com.example.demo.modules.cancha.repository.TipoCanchaRepository;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TipoCanchaService {

    private final TipoCanchaRepository tipoCanchaRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<TipoCanchaResponseDto> findAll(Pageable pageable) {
        log.info("Buscando todos los tipos de cancha con paginación: {}", pageable);
        
        Page<TipoCancha> tiposCancha = tipoCanchaRepository.findAllOrderByNombre(pageable);
        
        return PageResponseDto.<TipoCanchaResponseDto>builder()
                .content(tiposCancha.getContent().stream()
                        .map(this::mapToResponseDto)
                        .collect(Collectors.toList()))
                .page(tiposCancha.getNumber())
                .size(tiposCancha.getSize())
                .totalElements(tiposCancha.getTotalElements())
                .totalPages(tiposCancha.getTotalPages())
                .first(tiposCancha.isFirst())
                .last(tiposCancha.isLast())
                .hasNext(tiposCancha.hasNext())
                .hasPrevious(tiposCancha.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public TipoCanchaResponseDto findById(Long id) {
        log.info("Buscando tipo de cancha con ID: {}", id);
        
        TipoCancha tipoCancha = tipoCanchaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de cancha no encontrado con ID: " + id));
        
        return mapToResponseDto(tipoCancha);
    }

    @Transactional(readOnly = true)
    public TipoCanchaResponseDto findByNombre(String nombre) {
        log.info("Buscando tipo de cancha con nombre: {}", nombre);
        
        TipoCancha tipoCancha = tipoCanchaRepository.findByNombre(nombre)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de cancha no encontrado con nombre: " + nombre));
        
        return mapToResponseDto(tipoCancha);
    }

    public TipoCanchaResponseDto create(TipoCanchaRequestDto requestDto) {
        log.info("Creando nuevo tipo de cancha: {}", requestDto.getNombre());
        
        if (tipoCanchaRepository.existsByNombre(requestDto.getNombre())) {
            throw new BusinessException("Ya existe un tipo de cancha con el nombre: " + requestDto.getNombre());
        }
        
        TipoCancha tipoCancha = TipoCancha.builder()
                .nombre(requestDto.getNombre())
                .descripcion(requestDto.getDescripcion())
                .capacidadMaxima(requestDto.getCapacidadMaxima())
                .build();
        
        TipoCancha savedTipoCancha = tipoCanchaRepository.save(tipoCancha);
        log.info("Tipo de cancha creado exitosamente con ID: {}", savedTipoCancha.getIdTipo());
        
        return mapToResponseDto(savedTipoCancha);
    }

    public TipoCanchaResponseDto update(Long id, TipoCanchaRequestDto requestDto) {
        log.info("Actualizando tipo de cancha con ID: {}", id);
        
        TipoCancha tipoCancha = tipoCanchaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de cancha no encontrado con ID: " + id));
        
        // Verificar si el nombre ya existe en otro tipo de cancha
        if (!tipoCancha.getNombre().equals(requestDto.getNombre()) && 
            tipoCanchaRepository.existsByNombre(requestDto.getNombre())) {
            throw new BusinessException("Ya existe un tipo de cancha con el nombre: " + requestDto.getNombre());
        }
        
        tipoCancha.setNombre(requestDto.getNombre());
        tipoCancha.setDescripcion(requestDto.getDescripcion());
        tipoCancha.setCapacidadMaxima(requestDto.getCapacidadMaxima());
        
        TipoCancha updatedTipoCancha = tipoCanchaRepository.save(tipoCancha);
        log.info("Tipo de cancha actualizado exitosamente con ID: {}", updatedTipoCancha.getIdTipo());
        
        return mapToResponseDto(updatedTipoCancha);
    }

    public void delete(Long id) {
        log.info("Eliminando tipo de cancha con ID: {}", id);
        
        TipoCancha tipoCancha = tipoCanchaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de cancha no encontrado con ID: " + id));
        
        tipoCanchaRepository.delete(tipoCancha);
        log.info("Tipo de cancha eliminado exitosamente con ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<TipoCanchaResponseDto> findByNombreContaining(String nombre) {
        log.info("Buscando tipos de cancha por nombre que contenga: {}", nombre);
        
        return tipoCanchaRepository.findByNombreContaining(nombre).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TipoCanchaResponseDto> findByCapacidadMaximaGreaterThanEqual(Integer capacidadMinima) {
        log.info("Buscando tipos de cancha con capacidad máxima >= {}", capacidadMinima);
        
        return tipoCanchaRepository.findByCapacidadMaximaGreaterThanEqual(capacidadMinima).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TipoCanchaResponseDto> findByCapacidadMaximaBetween(Integer capacidadMinima, Integer capacidadMaxima) {
        log.info("Buscando tipos de cancha con capacidad máxima entre {} y {}", capacidadMinima, capacidadMaxima);
        
        return tipoCanchaRepository.findByCapacidadMaximaBetween(capacidadMinima, capacidadMaxima).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    private TipoCanchaResponseDto mapToResponseDto(TipoCancha tipoCancha) {
        return TipoCanchaResponseDto.builder()
                .id(tipoCancha.getIdTipo())
                .nombre(tipoCancha.getNombre())
                .descripcion(tipoCancha.getDescripcion())
                .capacidadMaxima(tipoCancha.getCapacidadMaxima())
                .fechaCreacion(tipoCancha.getFechaCreacion())
                .fechaActualizacion(tipoCancha.getFechaActualizacion())
                .totalCanchas(tipoCancha.getCanchas() != null ? (long) tipoCancha.getCanchas().size() : 0L)
                .build();
    }
}
