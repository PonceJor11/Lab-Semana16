package com.ponce.recibo.dto;

public record ReciboDetalleDTO(
        ReciboResponseDTO recibo,
        ClienteDTO cliente,
        ServicioDTO servicio,
        String mensaje) {
}
