package com.ponce.servicio.dto;

import java.math.BigDecimal;

import com.ponce.servicio.entity.TipoServicio;

public record ServicioResponseDTO(
        Long id,
        String nombre,
        String descripcion,
        TipoServicio tipo,
        BigDecimal tarifaMensual,
        Boolean activo) {
}
