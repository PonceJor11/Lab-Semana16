package com.ponce.recibo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ponce.recibo.dto.ServicioDTO;

/** El nombre coincide con spring.application.name registrado en Eureka. */
@FeignClient(name = "servicio-service")
public interface ServicioClient {

    @GetMapping("/api/servicios/{id}")
    ServicioDTO obtenerServicio(@PathVariable("id") Long id);
}
