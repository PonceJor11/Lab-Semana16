package com.ponce.recibo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ponce.recibo.dto.ReciboDetalleDTO;
import com.ponce.recibo.dto.ReciboRequestDTO;
import com.ponce.recibo.dto.ReciboResponseDTO;
import com.ponce.recibo.service.ReciboService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recibos")
@RequiredArgsConstructor
public class ReciboController {

    private final ReciboService service;

    @GetMapping
    public List<ReciboResponseDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ReciboResponseDTO obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/cliente/{clienteId}")
    public List<ReciboResponseDTO> listarPorCliente(@PathVariable Long clienteId) {
        return service.listarPorCliente(clienteId);
    }

    /** Consume cliente-service y servicio-service (OpenFeign) protegido con Circuit Breaker. */
    @GetMapping("/{id}/detalle")
    public ReciboDetalleDTO detalle(@PathVariable Long id) {
        return service.obtenerDetalle(id);
    }

    @PostMapping
    public ResponseEntity<ReciboResponseDTO> crear(@Valid @RequestBody ReciboRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    @PutMapping("/{id}")
    public ReciboResponseDTO actualizar(@PathVariable Long id, @Valid @RequestBody ReciboRequestDTO dto) {
        return service.actualizar(id, dto);
    }

    @PatchMapping("/{id}/pagar")
    public ReciboResponseDTO pagar(@PathVariable Long id) {
        return service.pagar(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
