package com.ponce.recibo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.ponce.recibo.entity.EstadoRecibo;

public record ReciboResponseDTO(
        Long id,
        Long clienteId,
        Long servicioId,
        String periodo,
        BigDecimal monto,
        LocalDate fechaEmision,
        LocalDate fechaVencimiento,
        LocalDate fechaPago,
        EstadoRecibo estado) {
}
