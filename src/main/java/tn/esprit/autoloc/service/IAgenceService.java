package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import java.util.List;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;

public interface IAgenceService extends IGenericService<Agence, Long> {

    void checkEffictif();

    boolean hasVehicules(Long id);

    Agence updateAvecEmployes(Long id, Agence agence, List<Employe> employes);

    Agence chercherParNom(String nom);

    List<Agence> chercherParAdresse(String partie);

    List<AgenceVehiculeCountDTO> compterVehicules();
}
