package com.ponce.cliente.dto;

public record ClienteResponseDTO(
        Long id,
        String nombres,
        String apellidos,
        String dni,
        String email,
        String telefono,
        String direccion) {
}
