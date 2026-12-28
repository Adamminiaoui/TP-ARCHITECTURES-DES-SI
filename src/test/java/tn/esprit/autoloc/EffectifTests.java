package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.io.AgenceLoggerReporter;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class EffectifTests {

    @Autowired private IAgenceService service;
    @Autowired private IAgenceRepository repository;
    @Autowired private JdbcTemplate jdbc;

    private Agence agence(String nom, int effectif) {
        var agence = new Agence();
        agence.setNom(nom);
        agence.setVille("Tunis");
        agence.setAdresse("Adresse test effectif");
        agence.setTelephone("71123456");
        agence.setEffectif(effectif);
        return repository.saveAndFlush(agence);
    }

    @Test
    void compteLesEmployesEtRapporteUniquementLesIncoherences() {
        var vide = agence("Effectif vide", 0);
        var correcte = agence("Effectif correct", 1);
        var incoherente = agence("Effectif incoherent", 3);
        for (var agence : new Agence[]{correcte, incoherente}) {
            jdbc.update("insert into employe (nom, prenom, role, agence_id_agence) values (?, ?, ?, ?)",
                    "Test", "Effectif", "Agent", agence.getIdAgence());
        }

        var comptes = repository.compterEmployes();
        assertEquals(0L, comptes.stream().filter(a -> a.idAgence().equals(vide.getIdAgence()))
                .findFirst().orElseThrow().nbEmployes());
        assertEquals(1L, comptes.stream().filter(a -> a.idAgence().equals(incoherente.getIdAgence()))
                .findFirst().orElseThrow().nbEmployes());

        var messages = new CopyOnWriteArrayList<String>();
        var logger = Logger.getLogger(AgenceLoggerReporter.class.getName());
        var handler = new Handler() {
            @Override public void publish(LogRecord entry) { messages.add(entry.getMessage()); }
            @Override public void flush() {
                // Les messages sont collectés directement, sans tampon.
            }
            @Override public void close() {
                // Ce collecteur en mémoire ne possède aucune ressource à fermer.
            }
        };
        logger.addHandler(handler);
        try {
            service.checkEffictif();
        } finally {
            logger.removeHandler(handler);
        }

        assertTrue(messages.contains("Contrôle de l'effectif des agences"));
        assertTrue(messages.stream().anyMatch(m -> m.contains("Id : " + incoherente.getIdAgence() + ",")
                && m.contains("Effectif déclaré : 3") && m.contains("Nombre d'employés : 1")));
        assertFalse(messages.stream().anyMatch(m -> m.contains("Id : " + correcte.getIdAgence() + ",")
                || m.contains("Id : " + vide.getIdAgence() + ",")));
        assertEquals(3, repository.findById(incoherente.getIdAgence()).orElseThrow().getEffectif());
    }
}
