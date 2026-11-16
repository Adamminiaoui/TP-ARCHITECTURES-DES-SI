package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {

    void desaffecter(Long id);

    void affecter(Long idVehicule, Long idAgence);

    void affecterEquipement(Long idVehicule, Long idEquipement);

    double calculTarif(Vehicule vehicule, int nombreJours, VehiculeOffre offre);
}
