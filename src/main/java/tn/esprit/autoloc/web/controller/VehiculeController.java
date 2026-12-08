package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.AutolocMapper;

import java.util.List;
import java.math.BigDecimal;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final AutolocMapper mapper;

    @GetMapping
    public List<VehiculeDTO> findAll() {
        return mapper.toVehiculeDtos(vehiculeService.findAll());
    }

    @GetMapping("/{id}")
    public VehiculeDTO findById(@PathVariable Long id) {
        return mapper.toDto(vehiculeService.findById(id));
    }

    @GetMapping("/tarif-min")
    public List<VehiculeDTO> chercherTarifMinimum(@RequestParam BigDecimal montant) {
        return mapper.toVehiculeDtos(vehiculeService.chercherTarifMinimum(montant));
    }

    @GetMapping("/immatriculation/{immatriculation}")
    public VehiculeDTO chercherParImmatriculation(@PathVariable String immatriculation) {
        return mapper.toDto(vehiculeService.chercherParImmatriculation(immatriculation));
    }

    @GetMapping("/agence-effectif")
    public List<VehiculeDTO> chercherParEffectif(@RequestParam int min) {
        return mapper.toVehiculeDtos(vehiculeService.chercherParEffectif(min));
    }

    @GetMapping("/marques")
    public List<String> listerMarques() {
        return vehiculeService.listerMarques();
    }

    @GetMapping("/tarif-superieur-moyenne")
    public List<VehiculeDTO> chercherAuDessusDeLaMoyenne() {
        return mapper.toVehiculeDtos(vehiculeService.chercherAuDessusDeLaMoyenne());
    }

    @PostMapping("/defaut")
    public VehiculeDTO ajouterParDefaut() {
        return mapper.toDto(vehiculeService.ajouterParDefaut());
    }

    @PostMapping
    public VehiculeDTO create(@Valid @RequestBody VehiculeDTO vehicule) {
        return mapper.toDto(vehiculeService.create(mapper.toEntity(vehicule)));
    }

    @PutMapping("/{id}")
    public VehiculeDTO update(@PathVariable Long id, @Valid @RequestBody VehiculeDTO vehicule) {
        return mapper.toDto(vehiculeService.update(id, mapper.toEntity(vehicule)));
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @PutMapping("/{id}/desaffecter")
    public void desaffecter(@PathVariable Long id) {
        vehiculeService.desaffecter(id);
    }

    @PutMapping("/{idVehicule}/affecter/{idAgence}")
    public void affecter(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        vehiculeService.affecter(idVehicule, idAgence);
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public void affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        vehiculeService.affecterEquipement(idVehicule, idEquipement);
    }
}
