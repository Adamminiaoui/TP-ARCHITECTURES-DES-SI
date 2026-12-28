package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.BasicEquipementServiceImpl;
import tn.esprit.autoloc.service.BasicVehiculeServiceImpl;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ServiceRelationsTests {

    private final IVehiculeRepository vehicules = mock(IVehiculeRepository.class);
    private final IAgenceRepository agences = mock(IAgenceRepository.class);
    private final IEquipementRepository equipements = mock(IEquipementRepository.class);
    private final BasicVehiculeServiceImpl service =
            new BasicVehiculeServiceImpl(vehicules, Map.of(), agences, equipements);

    @Test
    void affecterPuisDesaffecterConserveLeVehicule() {
        var vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);
        vehicule.setImmatriculation("123TU456");
        var agence = new Agence();
        agence.setIdAgence(2L);
        when(vehicules.findById(1L)).thenReturn(Optional.of(vehicule));
        when(agences.findById(2L)).thenReturn(Optional.of(agence));

        service.affecter(1L, 2L);
        assertSame(agence, vehicule.getAgence());
        service.desaffecter(1L);
        assertNull(vehicule.getAgence());
        assertEquals(1L, vehicule.getIdVehicule());
        assertEquals("123TU456", vehicule.getImmatriculation());
        verify(vehicules, times(2)).save(vehicule);
        verify(vehicules, never()).deleteById(any());
    }

    @Test
    void affectationIntrouvableNeModifiePasLeVehicule() {
        var vehicule = new Vehicule();
        var ancienneAgence = new Agence();
        vehicule.setAgence(ancienneAgence);
        when(vehicules.findById(1L)).thenReturn(Optional.of(vehicule));

        var erreur = assertThrows(ResourceNotFoundException.class, () -> service.affecter(1L, 999L));
        assertTrue(erreur.getMessage().contains("Agence"));
        assertThrows(ResourceNotFoundException.class, () -> service.affecterEquipement(1L, 999L));
        assertThrows(ResourceNotFoundException.class, () -> service.desaffecter(999L));
        assertSame(ancienneAgence, vehicule.getAgence());
        assertTrue(vehicule.getEquipements().isEmpty());
        verify(vehicules, never()).save(any());
    }

    @Test
    void equipementAjouteSansDoublonPuisSupprimeSansSupprimerLeVehicule() {
        var vehicule = new Vehicule();
        var equipement = new Equipement();
        equipement.setIdEquipement(3L);
        when(vehicules.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipements.findById(3L)).thenReturn(Optional.of(equipement));

        service.affecterEquipement(1L, 3L);
        service.affecterEquipement(1L, 3L);
        assertEquals(1, vehicule.getEquipements().size());
        assertTrue(vehicule.getEquipements().contains(equipement));
        equipement.getVehicules().add(vehicule);
        var equipementService = new BasicEquipementServiceImpl(equipements);
        equipementService.deleteById(3L);
        assertFalse(vehicule.getEquipements().contains(equipement));
        verify(equipements).delete(equipement);
        verify(vehicules, never()).delete(any());
    }

    @Test
    void equipementCreationEtModificationDuLibelle() {
        var serviceEquipement = new BasicEquipementServiceImpl(equipements);
        var nouveau = new Equipement();
        nouveau.setLibelle("GPS");
        when(equipements.save(any())).thenAnswer(call -> call.getArgument(0));
        assertSame(nouveau, serviceEquipement.create(nouveau));
        var existant = new Equipement();
        existant.setIdEquipement(3L);
        when(equipements.findById(3L)).thenReturn(Optional.of(existant));

        assertSame(existant, serviceEquipement.update(3L, nouveau));
        assertEquals(3L, existant.getIdEquipement());
        assertEquals("GPS", existant.getLibelle());
        var invalide = new Equipement();
        assertThrows(IllegalArgumentException.class, () -> serviceEquipement.create(invalide));
    }

    @Test
    void parametresDeRechercheEtCalculInvalidesSontRefuses() {
        assertThrows(IllegalArgumentException.class, () -> service.chercherTarifMinimum(null));
        assertThrows(IllegalArgumentException.class, () -> service.chercherTarifMinimum(BigDecimal.valueOf(-1)));
        assertThrows(IllegalArgumentException.class, () -> service.chercherParImmatriculation(" "));
        assertThrows(IllegalArgumentException.class, () -> service.chercherParEffectif(-1));
        assertThrows(IllegalArgumentException.class, () -> service.calculTarif(null, 1, null));
        verifyNoInteractions(vehicules);
    }
}
