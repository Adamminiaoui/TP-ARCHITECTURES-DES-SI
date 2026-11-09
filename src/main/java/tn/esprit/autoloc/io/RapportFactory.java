package tn.esprit.autoloc.io;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RapportFactory {
    private final IRapport rapport;

    public RapportFactory(RapportTextuel textuel, RapportConsoleDecorator console,
                          @Value("${autoloc.rapport.console:false}") boolean surConsole) {
        this.rapport = surConsole ? console : textuel;
    }

    public IRapport creer() {
        return rapport;
    }
}
