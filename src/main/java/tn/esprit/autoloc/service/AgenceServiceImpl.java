package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.io.RapportFactory;
import tn.esprit.autoloc.repository.IAgenceRepository;

@Service
@Primary
public class AgenceServiceImpl extends BasicAgenceServiceImpl implements ISimulationAgenceService {

    private final IVehiculeService vehiculeService;
    private final RapportFactory rapportFactory;

    public AgenceServiceImpl(IAgenceRepository repository, IVehiculeService vehiculeService,
                             RapportFactory rapportFactory, IEmployeService employeService) {
        super(repository, employeService);
        this.vehiculeService = vehiculeService;
        this.rapportFactory = rapportFactory;
    }

    @Override
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        String entete = "Id : " + agence.getIdAgence() + ", Nom : " + agence.getNom()
                + ", Num tel : " + agence.getTelephone();
        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }
        return rapportFactory.creer().generer(entete, total);
    }
}
