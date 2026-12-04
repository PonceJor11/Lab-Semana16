package com.ponce.recibo.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "recibos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recibo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Referencia lógica al cliente (vive en cliente_db, otro microservicio). */
    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    /** Referencia lógica al servicio (vive en servicio_db, otro microservicio). */
    @Column(name = "servicio_id", nullable = false)
    private Long servicioId;

    @Column(nullable = false, length = 7)
    private String periodo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "fecha_pago")
    private LocalDate fechaPago;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoRecibo estado;
}
