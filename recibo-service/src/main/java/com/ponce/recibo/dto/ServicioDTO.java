package com.ponce.recibo.dto;

import java.math.BigDecimal;

/** Datos del servicio obtenidos desde servicio-service mediante OpenFeign. */
public record ServicioDTO(
        Long id,
        String nombre,
        String tipo,
        BigDecimal tarifaMensual,
        Boolean activo) {
}
