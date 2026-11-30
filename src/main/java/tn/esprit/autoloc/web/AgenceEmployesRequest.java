package tn.esprit.autoloc.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import java.util.List;

public record AgenceEmployesRequest(
        @NotNull @Valid AgenceDTO agence,
        @NotNull List<@NotNull @Valid EmployeDTO> employes) {
}
