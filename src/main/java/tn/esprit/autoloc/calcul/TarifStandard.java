package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("STANDARD")
public class TarifStandard implements ITarifStrategy {
    @Override
    public double calculer(Vehicule vehicule, int nbJours) {
        return vehicule.getTarifJournalier().doubleValue() * nbJours;
    }
}
