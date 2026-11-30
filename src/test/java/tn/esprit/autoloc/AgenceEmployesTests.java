package tn.esprit.autoloc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AgenceEmployesTests {
    @Autowired private IAgenceService service;
    @Autowired private IAgenceRepository repository;
    @Autowired private JdbcTemplate jdbc;
    private Long id;

    private Agence agence(String nom) {
        var agence = new Agence();
        agence.setNom(nom);
        agence.setVille("Tunis");
        agence.setAdresse("Adresse test transaction");
        agence.setTelephone("71123456");
        return agence;
    }

    private Employe employe(String nom, String role) {
        var employe = new Employe();
        employe.setNom(nom);
        employe.setPrenom("Test");
        employe.setRole(role);
        return employe;
    }

    @BeforeEach
    void preparer() {
        id = repository.save(agence("Avant modification")).getIdAgence();
    }

    @AfterEach
    void nettoyer() {
        jdbc.update("DELETE FROM employe WHERE agence_id_agence=?", id);
        repository.deleteById(id);
    }

    @Test
    void ajoutEtEffectifIncluantLesAnciensEmployes() {
        var resultat = service.updateAvecEmployes(id, agence("Apres modification"),
                List.of(employe("Premier", "AGENT"), employe("Deuxieme", "AGENT")));
        assertEquals(2, resultat.getEffectif());
        assertEquals(2, jdbc.queryForObject(
                "SELECT COUNT(*) FROM employe WHERE agence_id_agence=?", Integer.class, id));
        assertTrue(resultat.getEmployes().stream().allMatch(e -> e.getAgence() == resultat));

        service.updateAvecEmployes(id, agence("Encore modifiee"),
                List.of(employe("Troisieme", "AGENT")));
        assertEquals(3, repository.findById(id).orElseThrow().getEffectif());
    }

    @Test
    void deuxiemeEmployeInvalideAnnuleToutesLesModifications() {
        var modification = agence("Ne doit pas etre conservee");
        var employes = List.of(employe("Valide", "AGENT"), employe("Invalide", ""));
        assertThrows(IllegalArgumentException.class, () ->
                service.updateAvecEmployes(id, modification, employes));

        var apres = repository.findById(id).orElseThrow();
        assertEquals("Avant modification", apres.getNom());
        assertEquals(0, apres.getEffectif());
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM employe WHERE agence_id_agence=?", Integer.class, id));
    }
}
