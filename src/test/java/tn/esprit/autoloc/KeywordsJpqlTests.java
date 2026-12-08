package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class KeywordsJpqlTests {

    @Autowired private WebApplicationContext context;
    @Autowired private IAgenceRepository agences;
    @Autowired private IVehiculeRepository vehicules;
    @Autowired private IContratRepository contrats;

    private MockMvc api() {
        return MockMvcBuilders.webAppContextSetup(context).build();
    }

    private Agence agence(String nom, String adresse, int effectif) {
        var agence = new Agence();
        agence.setNom(nom);
        agence.setVille("Tunis");
        agence.setAdresse(adresse);
        agence.setTelephone("71123456");
        agence.setEffectif(effectif);
        return agences.save(agence);
    }

    private Vehicule vehicule(Agence agence, BigDecimal tarif) {
        var vehicule = new Vehicule();
        vehicule.setImmatriculation("JPQL-" + UUID.randomUUID().toString().substring(0, 12));
        vehicule.setMarque("Marque Atelier 11");
        vehicule.setModele("Modele test");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(tarif);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);
        return vehicules.save(vehicule);
    }

    @Test
    void nomExactUniqueAbsentEtMultiple() throws Exception {
        var unique = "Unique-" + UUID.randomUUID();
        var multiple = "Multiple-" + UUID.randomUUID();
        var id = agence(unique, "Rue unique", 0).getIdAgence();
        agence(multiple, "Rue A", 0);
        agence(multiple, "Rue B", 0);

        api().perform(get("/agences/nom/{nom}", unique))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(id));
        api().perform(get("/agences/nom/{nom}", "Absent-" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("nom")));
        api().perform(get("/agences/nom/{nom}", multiple))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("Plusieurs")));
    }

    @Test
    void motsClesAdresseEtTarifDecroissant() throws Exception {
        var adresse = "Atelier" + UUID.randomUUID().toString().substring(0, 8);
        var agence = agence("Agence test", "Rue " + adresse, 0);
        vehicule(agence, BigDecimal.valueOf(4567));
        vehicule(agence, BigDecimal.valueOf(2345));

        api().perform(get("/agences/adresse").param("partie", adresse.toLowerCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].adresse").value("Rue " + adresse));
        api().perform(get("/vehicules/tarif-min").param("montant", "2345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tarifJournalier").value(4567))
                .andExpect(jsonPath("$[1].tarifJournalier").value(2345));
    }

    @Test
    void jpqlRechercheEtComptage() throws Exception {
        var agence = agence("Agence test", "Rue JPQL", 75);
        var vehicule = vehicule(agence, BigDecimal.valueOf(10000));
        var immatriculation = vehicule.getImmatriculation();

        api().perform(get("/vehicules/immatriculation/{immatriculation}", immatriculation))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule").value(vehicule.getIdVehicule()));
        api().perform(get("/vehicules/immatriculation/{immatriculation}", "JPQL-ABSENT"))
                .andExpect(status().isNotFound());
        api().perform(get("/vehicules/agence-effectif").param("min", "75"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idVehicule", hasItem(vehicule.getIdVehicule().intValue())));
        api().perform(get("/vehicules/marques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasItem("Marque Atelier 11")));
        api().perform(get("/vehicules/tarif-superieur-moyenne"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idVehicule").value(vehicule.getIdVehicule()));
        api().perform(get("/agences/avec-nombre-vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.idAgence == " + agence.getIdAgence() + ")].nombreVehicules").value(hasItem(1)));
    }

    @Test
    void vehiculeParDefautEtContratsDeLAnnee() throws Exception {
        var annee = LocalDate.now(ZoneId.of("Africa/Tunis")).getYear();
        var contrat = new Contrat();
        contrat.setDateSignature(LocalDate.of(annee, 1, 1));
        contrat.setMontantTotal(BigDecimal.valueOf(500));
        contrats.save(contrat);
        var ancien = new Contrat();
        ancien.setDateSignature(LocalDate.of(annee - 1, 12, 31));
        ancien.setMontantTotal(BigDecimal.valueOf(500));
        contrats.save(ancien);

        var reponse = api().perform(post("/vehicules/defaut"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.immatriculation").value(containsString(String.valueOf(annee))))
                .andReturn().getResponse().getContentAsString();
        var id = com.jayway.jsonpath.JsonPath.read(reponse, "$.idVehicule");
        assertTrue(vehicules.existsById(Long.valueOf(id.toString())));
        api().perform(get("/contrats/annee-courante"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idContrat").value(contrat.getIdContrat()));
    }
}
