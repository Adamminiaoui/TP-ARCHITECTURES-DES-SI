package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.calcul.ITarifStrategy;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.Map;

@Service
public class BasicVehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long>
        implements IVehiculeService {

    private final Map<String, ITarifStrategy> strategies;

    public BasicVehiculeServiceImpl(IVehiculeRepository repository,
                                    Map<String, ITarifStrategy> strategies) {
        super(repository);
        this.strategies = strategies;
    }

    @Override
    public boolean check(Vehicule vehicule, boolean isNew) {
        return vehicule != null
                && (!isNew || vehicule.getIdVehicule() == null)
                && Utils.isNotEmpty(vehicule.getImmatriculation())
                && Utils.isNotEmpty(vehicule.getMarque())
                && Utils.isNotEmpty(vehicule.getModele())
                && vehicule.getCategorie() != null
                && vehicule.getTarifJournalier() != null
                && vehicule.getStatut() != null;
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule vehicule) {
        return vehicule.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
    }

    @Override
    public double calculTarif(Vehicule vehicule, int nombreJours, VehiculeOffre offre) {
        if (vehicule == null || vehicule.getTarifJournalier() == null
                || nombreJours <= 0 || offre == null) {
            throw new IllegalArgumentException("Véhicule, nombre de jours ou offre invalide");
        }
        return strategies.get(offre.name()).calculer(vehicule, nombreJours);
    }
}
