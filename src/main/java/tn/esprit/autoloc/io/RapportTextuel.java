package tn.esprit.autoloc.io;

import org.springframework.stereotype.Component;

@Component
public class RapportTextuel implements IRapport {
    @Override
    public String generer(String entete, double total) {
        return (entete.isEmpty() ? "" : entete + System.lineSeparator()) + "Total tarif : " + total;
    }
}
