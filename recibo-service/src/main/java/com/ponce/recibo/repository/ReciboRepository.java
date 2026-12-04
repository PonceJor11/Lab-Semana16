package com.ponce.recibo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ponce.recibo.entity.Recibo;

public interface ReciboRepository extends JpaRepository<Recibo, Long> {
    List<Recibo> findByClienteId(Long clienteId);
}
