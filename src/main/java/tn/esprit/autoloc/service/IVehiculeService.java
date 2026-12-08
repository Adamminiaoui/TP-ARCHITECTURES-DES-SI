package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;
import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {

    void desaffecter(Long id);

    void affecter(Long idVehicule, Long idAgence);

    void affecterEquipement(Long idVehicule, Long idEquipement);

    double calculTarif(Vehicule vehicule, int nombreJours, VehiculeOffre offre);

    List<Vehicule> chercherTarifMinimum(BigDecimal montant);

    Vehicule chercherParImmatriculation(String immatriculation);

    List<Vehicule> chercherParEffectif(int effectif);

    List<String> listerMarques();

    List<Vehicule> chercherAuDessusDeLaMoyenne();

    Vehicule ajouterParDefaut();
}
