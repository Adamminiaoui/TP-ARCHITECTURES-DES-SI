package tn.esprit.autoloc.io;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class RapportConsoleDecorator implements IRapport {
    private final IRapport rapport;

    public RapportConsoleDecorator(@Qualifier("rapportTextuel") IRapport rapport) {
        this.rapport = rapport;
    }

    @Override
    public String generer(String entete, double total) {
        System.out.println(entete);
        return rapport.generer("", total);
    }
}
