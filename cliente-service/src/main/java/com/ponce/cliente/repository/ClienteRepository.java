package com.ponce.cliente.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ponce.cliente.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    boolean existsByDni(String dni);

    boolean existsByDniAndIdNot(String dni, Long id);
}
