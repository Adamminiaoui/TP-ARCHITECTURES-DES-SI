package tn.esprit.autoloc;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.dto.ReservationDTO;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class DtoValidationTests {

    @Autowired private WebApplicationContext context;
    @Autowired private IAgenceRepository agenceRepository;

    private MockMvc api() {
        return MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String vehicule(String immatriculation, String tarif) {
        return """
                {"immatriculation":"%s","marque":"Toyota","modele":"Yaris",
                 "categorie":"CITADINE","tarifJournalier":%s,"statut":"DISPONIBLE"}
                """.formatted(immatriculation, tarif);
    }

    @Test
    void creationEtModificationValides() throws Exception {
        var reponse = api().perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON)
                        .content(vehicule("DTO-TEST-VALID", "100")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule").isNumber())
                .andReturn().getResponse().getContentAsString();
        // L'identifiant est lu sans dépendre de la version de Jackson du projet.
        var id = com.jayway.jsonpath.JsonPath.read(reponse, "$.idVehicule");
        api().perform(put("/vehicules/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(vehicule("DTO-TEST-UPDATED", "120")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tarifJournalier").value(120));
    }

    @Test
    void creationInvalideAfficheLesMessages() throws Exception {
        api().perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON)
                        .content(vehicule("", "-5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.containsString("L'immatriculation est obligatoire"),
                                org.hamcrest.Matchers.containsString("strictement positif"))));
    }

    @Test
    void modificationInvalideNeChangePasLeVehicule() throws Exception {
        var reponse = api().perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON)
                        .content(vehicule("DTO-TEST-UNCHANGED", "100")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var id = com.jayway.jsonpath.JsonPath.read(reponse, "$.idVehicule");
        api().perform(put("/vehicules/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(vehicule("", "100")))
                .andExpect(status().isBadRequest());
        api().perform(get("/vehicules/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.immatriculation").value("DTO-TEST-UNCHANGED"));
    }

    @Test
    void employeImbriqueInvalideNeModifiePasAgence() throws Exception {
        var agence = new Agence();
        agence.setNom("Avant");
        agence.setVille("Tunis");
        agence.setAdresse("1 Rue TP");
        agence.setTelephone("71123456");
        var id = agenceRepository.save(agence).getIdAgence();
        api().perform(put("/agences/{id}/employes", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"agence":{"nom":"Apres","ville":"Tunis","adresse":"1 Rue TP","telephone":"71123456"},
                                 "employes":[{"nom":"Test","prenom":"Amine","role":""}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("employes[0].role")));
        assertEquals("Avant", agenceRepository.findById(id).orElseThrow().getNom());
    }

    @Test
    void enumerationInvalideRetourne400() throws Exception {
        api().perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON)
                        .content(vehicule("DTO-ENUM", "100").replace("CITADINE", "INVALIDE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("énumération invalide")));
    }

    @Test
    void validationsDesAutresDtos() {
        var date = LocalDate.of(2026, 1, 1);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var invalides = java.util.List.of(
                    new ClientDTO(null, "Nom", "Prenom", "incorrect", null, "PERMIS", date),
                    new ContratDTO(null, date, BigDecimal.ZERO, true),
                    new EmployeDTO(null, "Nom", "Prenom", "", null),
                    new EquipementDTO(null, ""),
                    new MaintenanceDTO(null, date, date.minusDays(1), "Revision", null),
                    new PaiementDTO(null, BigDecimal.ZERO, date, "CARTE", null),
                    new ReservationDTO(null, date, date.minusDays(1), "CONFIRMEE", null, null, null));
            invalides.forEach(dto -> assertFalse(validator.validate(dto).isEmpty(), dto.getClass().getSimpleName()));
        }
    }
}
