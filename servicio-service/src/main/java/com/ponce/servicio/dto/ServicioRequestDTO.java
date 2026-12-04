package com.ponce.servicio.dto;

import java.math.BigDecimal;

import com.ponce.servicio.entity.TipoServicio;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ServicioRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no debe superar 80 caracteres")
        String nombre,

        @Size(max = 200, message = "La descripción no debe superar 200 caracteres")
        String descripcion,

        @NotNull(message = "El tipo es obligatorio (AGUA, LUZ, GAS, INTERNET, TELEFONIA, CABLE)")
        TipoServicio tipo,

        @NotNull(message = "La tarifa mensual es obligatoria")
        @DecimalMin(value = "0.01", message = "La tarifa mensual debe ser mayor a 0")
        BigDecimal tarifaMensual,

        Boolean activo) {
}
