package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import java.math.BigDecimal;
import java.util.Set;

public record VehiculeDTO(
        @Positive Long idVehicule,
        @NotBlank(message = "L'immatriculation est obligatoire")
        @Size(max = 20, message = "L'immatriculation ne doit pas dépasser 20 caractères") String immatriculation,
        @NotBlank(message = "La marque est obligatoire") @Size(max = 50) String marque,
        @NotBlank(message = "Le modèle est obligatoire") @Size(max = 50) String modele,
        @NotNull(message = "La catégorie est obligatoire") CategorieVehicule categorie,
        @NotNull(message = "Le tarif journalier est obligatoire")
        @Positive(message = "Le tarif journalier doit être strictement positif")
        @Digits(integer = 8, fraction = 2, message = "Le tarif accepte 8 chiffres et 2 décimales") BigDecimal tarifJournalier,
        @NotNull(message = "Le statut est obligatoire") StatutVehicule statut,
        @Positive Long idAgence,
        Set<ReservationDTO> reservations,
        Set<MaintenanceDTO> maintenances,
        Set<EquipementDTO> equipements
) {
}
