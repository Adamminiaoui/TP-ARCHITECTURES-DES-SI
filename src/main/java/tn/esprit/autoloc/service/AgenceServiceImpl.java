package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.IAgenceRepository;

@Service
@Primary
public class AgenceServiceImpl extends BasicAgenceServiceImpl implements ISimulationAgenceService {

    private final IVehiculeService vehiculeService;

    public AgenceServiceImpl(IAgenceRepository repository, IVehiculeService vehiculeService,
                             IEmployeService employeService) {
        super(repository, employeService);
        this.vehiculeService = vehiculeService;
    }

    @Override
    @Scheduled(fixedRate = 15000)
    @ReportBehavior(type = ReportType.LOGGER)
    public void checkEffictif() {
        super.checkEffictif();
    }

    @Override
    @ReportBehavior(type = ReportType.HYBRID)
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        String entete = "Id : " + agence.getIdAgence() + ", Nom : " + agence.getNom()
                + ", Num tel : " + agence.getTelephone();
        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }
        var reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader(entete);
        reporter.putTarif("Total tarif : " + total);
        return reporter.getString();
    }
}
