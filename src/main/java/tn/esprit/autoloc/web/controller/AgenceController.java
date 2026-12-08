package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.service.ISimulationAgenceService;
import tn.esprit.autoloc.web.AgenceEmployesRequest;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.mapper.AutolocMapper;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final ISimulationAgenceService agenceService;
    private final AutolocMapper mapper;

    @PostMapping
    public AgenceDTO create(@Valid @RequestBody AgenceDTO agence) {
        return mapper.toDto(agenceService.create(mapper.toEntity(agence)));
    }

    @PutMapping("/{id}")
    public AgenceDTO update(@PathVariable Long id, @Valid @RequestBody AgenceDTO agence) {
        return mapper.toDto(agenceService.update(id, mapper.toEntity(agence)));
    }

    @PutMapping("/{id}/employes")
    public AgenceDTO updateAvecEmployes(@PathVariable Long id, @Valid @RequestBody AgenceEmployesRequest requete) {
        return mapper.toDto(agenceService.updateAvecEmployes(id,
                mapper.toEntity(requete.agence()), mapper.toEmployes(requete.employes())));
    }

    @GetMapping
    public List<AgenceDTO> findAll() {
        return mapper.toAgenceDtos(agenceService.findAll());
    }

    @GetMapping("/{id}")
    public AgenceDTO findById(@PathVariable Long id) {
        return mapper.toDto(agenceService.findById(id));
    }

    @GetMapping("/nom/{nom}")
    public AgenceDTO chercherParNom(@PathVariable String nom) {
        return mapper.toDto(agenceService.chercherParNom(nom));
    }

    @GetMapping("/adresse")
    public List<AgenceDTO> chercherParAdresse(@RequestParam String partie) {
        return mapper.toAgenceDtos(agenceService.chercherParAdresse(partie));
    }

    @GetMapping("/avec-nombre-vehicules")
    public List<AgenceVehiculeCountDTO> compterVehicules() {
        return agenceService.compterVehicules();
    }

    @GetMapping("/{id}/simuler")
    public String simuler(@PathVariable Long id,
                          @RequestParam int nbJours,
                          @RequestParam VehiculeOffre offre) {
        var agence = agenceService.findById(id);
        return agenceService.simuler(agence, nbJours, offre);
    }
}
