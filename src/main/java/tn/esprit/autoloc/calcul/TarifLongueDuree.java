package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component("LONGUE_DUREE")
public class TarifLongueDuree implements ITarifStrategy {
    @Override
    public double calculer(Vehicule vehicule, int nbJours) {
        double total = vehicule.getTarifJournalier().doubleValue() * nbJours * 0.75;
        return total > 2000 ? total * 0.95 : total;
    }
}
