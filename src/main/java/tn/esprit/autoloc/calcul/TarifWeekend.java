package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("weekend")
public class TarifWeekend implements ITarifStrategy {
    @Override
    public double calculer(Vehicule vehicule, int nbJours) {
        return vehicule.getTarifJournalier().doubleValue() * nbJours * 0.80;
    }
}
