package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ReservationDTO(
        @Positive Long idReservation,
        @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire") LocalDate dateFin,
        @NotBlank(message = "Le statut est obligatoire") @Size(max = 20) String statut,
        @Positive Long idClient,
        @Positive Long idVehicule,
        @Positive Long idContrat
) {
    @AssertTrue(message = "La date de fin doit suivre la date de début")
    public boolean isDatesValides() {
        return dateDebut == null || dateFin == null || !dateFin.isBefore(dateDebut);
    }
}
