package tn.esprit.autoloc.calcul;

import tn.esprit.autoloc.domain.Vehicule;

public interface ITarifStrategy {
    double calculer(Vehicule vehicule, int nbJours);
}
