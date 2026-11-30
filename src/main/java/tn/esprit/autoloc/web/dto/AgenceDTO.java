package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record AgenceDTO(
        @Positive Long idAgence,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
        @NotBlank(message = "La ville est obligatoire") @Size(max = 100) String ville,
        @NotBlank(message = "L'adresse est obligatoire") @Size(max = 255) String adresse,
        @NotBlank(message = "Le téléphone est obligatoire") @Size(max = 20) String telephone,
        @PositiveOrZero Integer effectif,
        Set<VehiculeDTO> vehicules,
        Set<EmployeDTO> employes
) {
}
