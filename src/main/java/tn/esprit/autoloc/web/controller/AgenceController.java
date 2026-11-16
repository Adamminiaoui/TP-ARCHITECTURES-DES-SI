package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.ISimulationAgenceService;
import tn.esprit.autoloc.web.AgenceEmployesRequest;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final ISimulationAgenceService agenceService;

    @PutMapping("/{id}/employes")
    public Agence updateAvecEmployes(@PathVariable Long id, @RequestBody AgenceEmployesRequest requete) {
        return agenceService.updateAvecEmployes(id, requete.agence(), requete.employes());
    }

    @GetMapping
    public List<Agence> findAll() {
        return agenceService.findAll();
    }

    @GetMapping("/{id}")
    public Agence findById(@PathVariable Long id) {
        return agenceService.findById(id);
    }

    @GetMapping("/{id}/simuler")
    public String simuler(@PathVariable Long id,
                          @RequestParam int nbJours,
                          @RequestParam VehiculeOffre offre) {
        Agence agence = agenceService.findById(id);
        return agenceService.simuler(agence, nbJours, offre);
    }
}
