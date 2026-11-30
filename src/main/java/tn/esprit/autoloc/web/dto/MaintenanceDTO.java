package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MaintenanceDTO(
        @Positive Long idMaintenance,
        @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,
        LocalDate dateFin,
        @NotBlank(message = "La description est obligatoire") @Size(max = 1000) String description,
        @Positive Long idVehicule
) {
    @AssertTrue(message = "La date de fin doit suivre la date de début")
    public boolean isDatesValides() {
        return dateDebut == null || dateFin == null || !dateFin.isBefore(dateDebut);
    }
}
