package com.autoecole.seance.clients;

import com.autoecole.seance.model.Candidat;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client OpenFeign déclaratif pour communiquer de façon SYNCHRONE avec candidat-service.
 */
@FeignClient(name = "CANDIDAT-SERVICE")
public interface CandidatRestClient {

    @GetMapping("/api/candidats/{id}")
    Candidat getCandidatById(@PathVariable("id") Integer id);
}
