package com.example.demo.modules.cancha.service;

import com.example.demo.common.dto.PageResponseDto;
import com.example.demo.modules.cancha.dto.CanchaRequestDto;
import com.example.demo.modules.cancha.dto.CanchaResponseDto;
import com.example.demo.modules.cancha.dto.TipoCanchaInfoDto;
import com.example.demo.modules.cancha.entity.Cancha;
import com.example.demo.modules.cancha.entity.EstadoCancha;
import com.example.demo.modules.cancha.entity.TipoCancha;
import com.example.demo.modules.cancha.repository.CanchaRepository;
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
public class CanchaService {

    private final CanchaRepository canchaRepository;
    private final TipoCanchaRepository tipoCanchaRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<CanchaResponseDto> findAll(Pageable pageable) {
        log.info("Buscando todas las canchas con paginación: {}", pageable);
        
        Page<Cancha> canchas = canchaRepository.findAll(pageable);
        
        return PageResponseDto.<CanchaResponseDto>builder()
                .content(canchas.getContent().stream()
                        .map(this::mapToResponseDto)
                        .collect(Collectors.toList()))
                .page(canchas.getNumber())
                .size(canchas.getSize())
                .totalElements(canchas.getTotalElements())
                .totalPages(canchas.getTotalPages())
                .first(canchas.isFirst())
                .last(canchas.isLast())
                .hasNext(canchas.hasNext())
                .hasPrevious(canchas.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public CanchaResponseDto findById(Long id) {
        log.info("Buscando cancha con ID: {}", id);
        
        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cancha no encontrada con ID: " + id));
        
        return mapToResponseDto(cancha);
    }

    public CanchaResponseDto create(CanchaRequestDto requestDto) {
        log.info("Creando nueva cancha: {}", requestDto.getNombre());
        
        TipoCancha tipoCancha = tipoCanchaRepository.findById(requestDto.getIdTipoCancha())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de cancha no encontrado con ID: " + requestDto.getIdTipoCancha()));
        
        Cancha cancha = Cancha.builder()
                .nombre(requestDto.getNombre())
                .descripcion(requestDto.getDescripcion())
                .estado(requestDto.getEstado() != null ? requestDto.getEstado() : EstadoCancha.DISPONIBLE)
                .ubicacion(requestDto.getUbicacion())
                .tipoCancha(tipoCancha)
                .build();
        
        Cancha savedCancha = canchaRepository.save(cancha);
        log.info("Cancha creada exitosamente con ID: {}", savedCancha.getIdCancha());
        
        return mapToResponseDto(savedCancha);
    }

    public CanchaResponseDto update(Long id, CanchaRequestDto requestDto) {
        log.info("Actualizando cancha con ID: {}", id);
        
        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cancha no encontrada con ID: " + id));
        
        TipoCancha tipoCancha = tipoCanchaRepository.findById(requestDto.getIdTipoCancha())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de cancha no encontrado con ID: " + requestDto.getIdTipoCancha()));
        
        cancha.setNombre(requestDto.getNombre());
        cancha.setDescripcion(requestDto.getDescripcion());
        cancha.setEstado(requestDto.getEstado() != null ? requestDto.getEstado() : cancha.getEstado());
        cancha.setUbicacion(requestDto.getUbicacion());
        cancha.setTipoCancha(tipoCancha);
        
        Cancha updatedCancha = canchaRepository.save(cancha);
        log.info("Cancha actualizada exitosamente con ID: {}", updatedCancha.getIdCancha());
        
        return mapToResponseDto(updatedCancha);
    }

    public void delete(Long id) {
        log.info("Eliminando cancha con ID: {}", id);
        
        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cancha no encontrada con ID: " + id));
        
        canchaRepository.delete(cancha);
        log.info("Cancha eliminada exitosamente con ID: {}", id);
    }

    @Transactional(readOnly = true)
    public List<CanchaResponseDto> findByEstado(EstadoCancha estado) {
        log.info("Buscando canchas por estado: {}", estado);
        
        return canchaRepository.findByEstado(estado).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CanchaResponseDto> findByTipoCanchaId(Long idTipoCancha) {
        log.info("Buscando canchas por tipo de cancha ID: {}", idTipoCancha);
        
        return canchaRepository.findByTipoCanchaId(idTipoCancha).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CanchaResponseDto> findByNombreContaining(String nombre) {
        log.info("Buscando canchas por nombre que contenga: {}", nombre);
        
        return canchaRepository.findByNombreContaining(nombre).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CanchaResponseDto> findByUbicacionContaining(String ubicacion) {
        log.info("Buscando canchas por ubicación que contenga: {}", ubicacion);
        
        return canchaRepository.findByUbicacionContaining(ubicacion).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countByEstado(EstadoCancha estado) {
        log.info("Contando canchas por estado: {}", estado);
        return canchaRepository.countByEstado(estado);
    }

    private CanchaResponseDto mapToResponseDto(Cancha cancha) {
        return CanchaResponseDto.builder()
                .id(cancha.getIdCancha())
                .nombre(cancha.getNombre())
                .descripcion(cancha.getDescripcion())
                .estado(cancha.getEstado())
                .ubicacion(cancha.getUbicacion())
                .tipoCancha(TipoCanchaInfoDto.builder()
                        .id(cancha.getTipoCancha().getIdTipo())
                        .nombre(cancha.getTipoCancha().getNombre())
                        .capacidadMaxima(cancha.getTipoCancha().getCapacidadMaxima())
                        .build())
                .fechaCreacion(cancha.getFechaCreacion())
                .fechaActualizacion(cancha.getFechaActualizacion())
                .totalReservas(cancha.getReservas() != null ? (long) cancha.getReservas().size() : 0L)
                .build();
    }
}
