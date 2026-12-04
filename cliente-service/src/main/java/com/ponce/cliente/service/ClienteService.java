package com.ponce.cliente.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ponce.cliente.dto.ClienteRequestDTO;
import com.ponce.cliente.dto.ClienteResponseDTO;
import com.ponce.cliente.entity.Cliente;
import com.ponce.cliente.exception.DuplicateResourceException;
import com.ponce.cliente.exception.ResourceNotFoundException;
import com.ponce.cliente.repository.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repository;

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listar() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO obtener(Long id) {
        return toDto(buscar(id));
    }

    @Transactional
    public ClienteResponseDTO crear(ClienteRequestDTO dto) {
        if (repository.existsByDni(dto.dni())) {
            throw new DuplicateResourceException("Ya existe un cliente con el DNI " + dto.dni());
        }
        Cliente cliente = new Cliente();
        copiar(dto, cliente);
        return toDto(repository.save(cliente));
    }

    @Transactional
    public ClienteResponseDTO actualizar(Long id, ClienteRequestDTO dto) {
        Cliente cliente = buscar(id);
        if (repository.existsByDniAndIdNot(dto.dni(), id)) {
            throw new DuplicateResourceException("Ya existe otro cliente con el DNI " + dto.dni());
        }
        copiar(dto, cliente);
        return toDto(repository.save(cliente));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Cliente buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + id));
    }

    private void copiar(ClienteRequestDTO dto, Cliente c) {
        c.setNombres(dto.nombres());
        c.setApellidos(dto.apellidos());
        c.setDni(dto.dni());
        c.setEmail(dto.email());
        c.setTelefono(dto.telefono());
        c.setDireccion(dto.direccion());
    }

    private ClienteResponseDTO toDto(Cliente c) {
        return new ClienteResponseDTO(c.getId(), c.getNombres(), c.getApellidos(), c.getDni(),
                c.getEmail(), c.getTelefono(), c.getDireccion());
    }
}
