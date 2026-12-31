package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.AgenceChiffreAffairesDTO;
import tn.esprit.autoloc.dto.AgenceDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceService {
    List<AgenceDTO> retrieveAllAgences();
    AgenceDTO addAgence(AgenceDTO agenceDTO);
    AgenceDTO updateAgence(AgenceDTO agenceDTO);
    AgenceDTO retrieveAgence(Long idAgence);
    void removeAgence(Long idAgence);

    List<AgenceDTO> getAgencesByContratMontantSuperieur(BigDecimal montant);
    List<AgenceChiffreAffairesDTO> getChiffreAffairesParAgence();
}
