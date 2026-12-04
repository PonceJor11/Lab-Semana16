package com.ponce.recibo.dto;

/** Datos del cliente obtenidos desde cliente-service mediante OpenFeign. */
public record ClienteDTO(
        Long id,
        String nombres,
        String apellidos,
        String dni,
        String email) {
}
