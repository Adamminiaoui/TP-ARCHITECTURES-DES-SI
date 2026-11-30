package tn.esprit.autoloc.io;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RapportConsoleDecorator implements IRapport {
    private final IRapport rapport;

    public RapportConsoleDecorator(@Qualifier("rapportTextuel") IRapport rapport) {
        this.rapport = rapport;
    }

    @Override
    public String generer(String entete, double total) {
        log.info("{}", entete);
        return rapport.generer("", total);
    }
}
