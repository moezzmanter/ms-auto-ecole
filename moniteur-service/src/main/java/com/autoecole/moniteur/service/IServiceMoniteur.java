package com.autoecole.moniteur.service;

import com.autoecole.moniteur.dto.MoniteurDTO;
import com.autoecole.moniteur.entity.VehiculeEcole;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IServiceMoniteur {
    MoniteurDTO addMoniteur(MoniteurDTO dto);
    MoniteurDTO updateMoniteur(Integer id, MoniteurDTO dto);
    void deleteMoniteur(Integer id);
    MoniteurDTO getMoniteurById(Integer id);
    List<MoniteurDTO> getAllMoniteurs();
    Page<MoniteurDTO> getAllMoniteursPaginated(int page, int size);
    List<MoniteurDTO> getMoniteursBySpecialite(String specialite);
    MoniteurDTO assignVehicule(Integer moniteurId, Integer vehiculeId);

    VehiculeEcole addVehicule(VehiculeEcole vehicule);
    List<VehiculeEcole> getAllVehicules();
}
