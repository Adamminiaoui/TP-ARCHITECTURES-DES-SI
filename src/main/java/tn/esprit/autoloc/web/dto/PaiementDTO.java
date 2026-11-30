package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaiementDTO(
        @Positive Long idPaiement,
        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être strictement positif") @Digits(integer = 8, fraction = 2) BigDecimal montant,
        @NotNull(message = "La date de paiement est obligatoire")
        @PastOrPresent(message = "La date de paiement ne peut pas être future") LocalDate datePaiement,
        @NotBlank(message = "Le mode de paiement est obligatoire") @Size(max = 30) String modePaiement,
        @Positive Long idContrat
) {
}
