package com.ponce.servicio.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ponce.servicio.dto.ServicioRequestDTO;
import com.ponce.servicio.dto.ServicioResponseDTO;
import com.ponce.servicio.entity.Servicio;
import com.ponce.servicio.exception.DuplicateResourceException;
import com.ponce.servicio.exception.ResourceNotFoundException;
import com.ponce.servicio.repository.ServicioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServicioService {

    private final ServicioRepository repository;

    @Transactional(readOnly = true)
    public List<ServicioResponseDTO> listar() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ServicioResponseDTO obtener(Long id) {
        return toDto(buscar(id));
    }

    @Transactional
    public ServicioResponseDTO crear(ServicioRequestDTO dto) {
        if (repository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new DuplicateResourceException("Ya existe un servicio con el nombre " + dto.nombre());
        }
        Servicio servicio = new Servicio();
        copiar(dto, servicio);
        return toDto(repository.save(servicio));
    }

    @Transactional
    public ServicioResponseDTO actualizar(Long id, ServicioRequestDTO dto) {
        Servicio servicio = buscar(id);
        if (repository.existsByNombreIgnoreCaseAndIdNot(dto.nombre(), id)) {
            throw new DuplicateResourceException("Ya existe otro servicio con el nombre " + dto.nombre());
        }
        copiar(dto, servicio);
        return toDto(repository.save(servicio));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Servicio buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado con id " + id));
    }

    private void copiar(ServicioRequestDTO dto, Servicio s) {
        s.setNombre(dto.nombre());
        s.setDescripcion(dto.descripcion());
        s.setTipo(dto.tipo());
        s.setTarifaMensual(dto.tarifaMensual());
        s.setActivo(dto.activo() == null ? Boolean.TRUE : dto.activo());
    }

    private ServicioResponseDTO toDto(Servicio s) {
        return new ServicioResponseDTO(s.getId(), s.getNombre(), s.getDescripcion(), s.getTipo(),
                s.getTarifaMensual(), s.getActivo());
    }
}
