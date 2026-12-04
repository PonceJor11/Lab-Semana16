package com.ponce.servicio.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ponce.servicio.entity.Servicio;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
