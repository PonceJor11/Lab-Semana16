package com.ponce.recibo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.ponce.recibo.entity.EstadoRecibo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record ReciboRequestDTO(
        @NotNull(message = "El clienteId es obligatorio")
        @Positive(message = "El clienteId debe ser positivo")
        Long clienteId,

        @NotNull(message = "El servicioId es obligatorio")
        @Positive(message = "El servicioId debe ser positivo")
        Long servicioId,

        @NotBlank(message = "El periodo es obligatorio")
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "El periodo debe tener formato yyyy-MM (ej. 2026-12)")
        String periodo,

        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
        BigDecimal monto,

        LocalDate fechaEmision,

        @NotNull(message = "La fecha de vencimiento es obligatoria")
        LocalDate fechaVencimiento,

        EstadoRecibo estado) {
}
