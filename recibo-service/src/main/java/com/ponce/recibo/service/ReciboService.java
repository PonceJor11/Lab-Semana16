package com.ponce.recibo.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ponce.recibo.client.ClienteClient;
import com.ponce.recibo.client.ServicioClient;
import com.ponce.recibo.dto.ClienteDTO;
import com.ponce.recibo.dto.ReciboDetalleDTO;
import com.ponce.recibo.dto.ReciboRequestDTO;
import com.ponce.recibo.dto.ReciboResponseDTO;
import com.ponce.recibo.dto.ServicioDTO;
import com.ponce.recibo.entity.EstadoRecibo;
import com.ponce.recibo.entity.Recibo;
import com.ponce.recibo.exception.ResourceNotFoundException;
import com.ponce.recibo.repository.ReciboRepository;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReciboService {

    private static final Logger log = LoggerFactory.getLogger(ReciboService.class);
    private static final String CB = "detalleRecibo";

    private final ReciboRepository repository;
    private final ClienteClient clienteClient;
    private final ServicioClient servicioClient;

    // ---------------- CRUD ----------------

    @Transactional(readOnly = true)
    public List<ReciboResponseDTO> listar() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ReciboResponseDTO> listarPorCliente(Long clienteId) {
        return repository.findByClienteId(clienteId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ReciboResponseDTO obtener(Long id) {
        return toDto(buscar(id));
    }

    @Transactional
    public ReciboResponseDTO crear(ReciboRequestDTO dto) {
        Recibo recibo = new Recibo();
        copiar(dto, recibo);
        return toDto(repository.save(recibo));
    }

    @Transactional
    public ReciboResponseDTO actualizar(Long id, ReciboRequestDTO dto) {
        Recibo recibo = buscar(id);
        copiar(dto, recibo);
        return toDto(repository.save(recibo));
    }

    @Transactional
    public ReciboResponseDTO pagar(Long id) {
        Recibo recibo = buscar(id);
        if (recibo.getEstado() == EstadoRecibo.PAGADO) {
            throw new IllegalArgumentException("El recibo ya fue pagado");
        }
        recibo.setEstado(EstadoRecibo.PAGADO);
        recibo.setFechaPago(LocalDate.now());
        return toDto(repository.save(recibo));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    // ---------------- Comunicación entre microservicios (OpenFeign) + Circuit Breaker ----------------

    /**
     * Arma el detalle del recibo consultando cliente-service y servicio-service vía OpenFeign.
     * Si alguno no responde, el Circuit Breaker deriva a un método fallback.
     * (Sin @Transactional: no se mantiene una conexión a BD abierta durante llamadas remotas.)
     */
    @CircuitBreaker(name = CB, fallbackMethod = "detalleFallback")
    public ReciboDetalleDTO obtenerDetalle(Long id) {
        Recibo recibo = buscar(id);
        ClienteDTO cliente = clienteClient.obtenerCliente(recibo.getClienteId());
        ServicioDTO servicio = servicioClient.obtenerServicio(recibo.getServicioId());
        return new ReciboDetalleDTO(toDto(recibo), cliente, servicio, "Detalle completo");
    }

    /** El cliente o el servicio referenciado no existe (404 remoto): no es una caída, se informa tal cual. */
    public ReciboDetalleDTO detalleFallback(Long id, FeignException.NotFound ex) {
        throw new ResourceNotFoundException(
                "El cliente o el servicio asociado al recibo " + id + " no existe en su microservicio");
    }

    /** Respuesta alternativa (Fallback) cuando un microservicio está caído o el circuito está abierto. */
    public ReciboDetalleDTO detalleFallback(Long id, Throwable ex) {
        if (ex instanceof ResourceNotFoundException rnf) {
            throw rnf;
        }
        log.warn("Fallback activado para recibo {}: {}", id, ex.toString());
        ReciboResponseDTO recibo = toDto(buscar(id));
        return new ReciboDetalleDTO(recibo, null, null,
                "Servicio temporalmente no disponible: se muestran solo los datos propios del recibo (respuesta alternativa)");
    }

    // ---------------- helpers ----------------

    private Recibo buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recibo no encontrado con id " + id));
    }

    private void copiar(ReciboRequestDTO dto, Recibo r) {
        r.setClienteId(dto.clienteId());
        r.setServicioId(dto.servicioId());
        r.setPeriodo(dto.periodo());
        r.setMonto(dto.monto());
        r.setFechaEmision(dto.fechaEmision() == null ? LocalDate.now() : dto.fechaEmision());
        r.setFechaVencimiento(dto.fechaVencimiento());
        r.setEstado(dto.estado() == null ? EstadoRecibo.PENDIENTE : dto.estado());
        if (r.getEstado() != EstadoRecibo.PAGADO) {
            r.setFechaPago(null);
        }
    }

    private ReciboResponseDTO toDto(Recibo r) {
        return new ReciboResponseDTO(r.getId(), r.getClienteId(), r.getServicioId(), r.getPeriodo(),
                r.getMonto(), r.getFechaEmision(), r.getFechaVencimiento(), r.getFechaPago(), r.getEstado());
    }
}
