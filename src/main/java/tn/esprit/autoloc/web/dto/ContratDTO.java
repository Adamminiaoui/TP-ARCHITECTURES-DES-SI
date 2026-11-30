package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratDTO(
        @Positive Long idContrat,
        @NotNull(message = "La date de signature est obligatoire")
        @PastOrPresent(message = "La date de signature ne peut pas être future") LocalDate dateSignature,
        @NotNull(message = "Le montant total est obligatoire")
        @Positive(message = "Le montant total doit être strictement positif")
        @Digits(integer = 8, fraction = 2) BigDecimal montantTotal,
        @NotNull(message = "L'état du contrat est obligatoire") Boolean valide
) {
}
