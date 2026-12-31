package com.autoecole.seance.clients;

import com.autoecole.seance.model.Moniteur;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client OpenFeign déclaratif pour communiquer de façon SYNCHRONE avec moniteur-service.
 */
@FeignClient(name = "MONITEUR-SERVICE")
public interface MoniteurRestClient {

    @GetMapping("/api/moniteurs/{id}")
    Moniteur getMoniteurById(@PathVariable("id") Integer id);
}
