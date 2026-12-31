package com.autoecole.seance.service;

import com.autoecole.seance.entity.Seance;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface IServiceSeance {
    Seance addSeance(Seance seance);
    Seance cancelSeance(Integer id);
    Seance getSeanceById(Integer id);
    List<Seance> getAllSeances();
    Page<Seance> getAllSeancesPaginated(int page, int size);
    List<Seance> getSeancesByDate(LocalDate date);
    List<Seance> getSeancesByCandidat(Integer candidatId);
    List<Seance> getSeancesByMoniteur(Integer moniteurId);
}
