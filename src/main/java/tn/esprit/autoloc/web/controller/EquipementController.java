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
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.mapper.AutolocMapper;

import java.util.List;

@RestController
@RequestMapping("/equipements")
@RequiredArgsConstructor
public class EquipementController {

    private final IEquipementService equipementService;
    private final AutolocMapper mapper;

    @GetMapping
    public List<EquipementDTO> findAll() {
        return mapper.toEquipementDtos(equipementService.findAll());
    }

    @GetMapping("/{id}")
    public EquipementDTO findById(@PathVariable Long id) {
        return mapper.toDto(equipementService.findById(id));
    }

    @PostMapping
    public EquipementDTO create(@Valid @RequestBody EquipementDTO equipement) {
        return mapper.toDto(equipementService.create(mapper.toEntity(equipement)));
    }

    @PutMapping("/{id}")
    public EquipementDTO update(@PathVariable Long id, @Valid @RequestBody EquipementDTO equipement) {
        return mapper.toDto(equipementService.update(id, mapper.toEntity(equipement)));
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        equipementService.deleteById(id);
    }
}
