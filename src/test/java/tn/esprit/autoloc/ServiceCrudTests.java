package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ServiceCrudTests {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 1);

    private <T> void sauvegarderTelQuel(JpaRepository<T, Long> repository) {
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    private Client client() {
        var client = new Client();
        client.setNom("Ali");
        client.setPrenom("Amine");
        client.setEmail("amine@example.com");
        client.setTelephone("71123456");
        client.setNumPermis("P123");
        client.setDateInscription(DATE);
        return client;
    }

    @Test
    void clientCreationModificationLectureEtSuppression() {
        var repository = mock(IClientRepository.class);
        var service = new BasicClientServiceImpl(repository);
        sauvegarderTelQuel(repository);
        var nouveau = client();
        assertSame(nouveau, service.create(nouveau));

        var existant = new Client();
        existant.setIdClient(7L);
        when(repository.findById(7L)).thenReturn(Optional.of(existant));
        assertSame(existant, service.update(7L, nouveau));
        assertAll(
                () -> assertEquals(7L, existant.getIdClient()),
                () -> assertEquals("Ali", existant.getNom()),
                () -> assertEquals("Amine", existant.getPrenom()),
                () -> assertEquals("amine@example.com", existant.getEmail()),
                () -> assertEquals("71123456", existant.getTelephone()),
                () -> assertEquals("P123", existant.getNumPermis()),
                () -> assertEquals(DATE, existant.getDateInscription()));
        when(repository.findAll()).thenReturn(List.of(existant));
        assertEquals(List.of(existant), service.findAll());
        when(repository.existsById(7L)).thenReturn(true);
        service.deleteById(7L);
        verify(repository).deleteById(7L);
    }

    @Test
    void donneesInvalidesEtIdentifiantsAbsentsNeSontPasEnregistres() {
        var repository = mock(IClientRepository.class);
        var service = new BasicClientServiceImpl(repository);
        var avecId = client();
        avecId.setIdClient(1L);
        var invalide = new Client();
        var existant = client();
        existant.setIdClient(7L);
        when(repository.findById(7L)).thenReturn(Optional.of(existant));

        assertThrows(IllegalArgumentException.class, () -> service.create(avecId));
        assertThrows(IllegalArgumentException.class, () -> service.create(invalide));
        assertThrows(IllegalArgumentException.class, () -> service.update(7L, invalide));
        var erreur = assertThrows(ResourceNotFoundException.class, () -> service.findById(999L));
        assertTrue(erreur.getMessage().contains("Client"));
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(999L));
        assertEquals("Ali", existant.getNom());
        verify(repository, never()).save(any());
        verify(repository, never()).deleteById(any());
        assertFalse(service.check(null, true));
        assertFalse(service.check(avecId, true));
    }

    @Test
    void employeMetAJourSesChampsEtSonAgence() {
        var repository = mock(IEmployeRepository.class);
        var service = new BasicEmployeServiceImpl(repository);
        sauvegarderTelQuel(repository);
        var existant = new Employe();
        existant.setIdEmploye(1L);
        var nouveau = new Employe();
        nouveau.setNom("Ali");
        nouveau.setPrenom("Amine");
        nouveau.setRole("Agent");
        var agence = new Agence();
        nouveau.setAgence(agence);
        when(repository.findById(1L)).thenReturn(Optional.of(existant));

        assertSame(existant, service.update(1L, nouveau));
        assertEquals(1L, existant.getIdEmploye());
        assertEquals("Ali", existant.getNom());
        assertEquals("Amine", existant.getPrenom());
        assertEquals("Agent", existant.getRole());
        assertSame(agence, existant.getAgence());
        assertTrue(agence.getEmployes().contains(existant));
    }

    @Test
    void reservationCreationEtModificationDesDatesEtRelations() {
        var repository = mock(IReservationRepository.class);
        var service = new BasicReservationServiceImpl(repository);
        sauvegarderTelQuel(repository);
        var nouvelle = new Reservation();
        nouvelle.setDateDebut(DATE);
        nouvelle.setDateFin(DATE.plusDays(5));
        nouvelle.setStatut("CONFIRMEE");
        nouvelle.setClient(client());
        nouvelle.setVehicule(new Vehicule());
        nouvelle.setContrat(new Contrat());
        assertSame(nouvelle, service.create(nouvelle));
        var existante = new Reservation();
        existante.setIdReservation(2L);
        when(repository.findById(2L)).thenReturn(Optional.of(existante));

        assertSame(existante, service.update(2L, nouvelle));
        assertEquals(2L, existante.getIdReservation());
        assertEquals(DATE, existante.getDateDebut());
        assertEquals(DATE.plusDays(5), existante.getDateFin());
        assertEquals("CONFIRMEE", existante.getStatut());
        assertSame(nouvelle.getClient(), existante.getClient());
        assertSame(nouvelle.getVehicule(), existante.getVehicule());
        assertSame(nouvelle.getContrat(), existante.getContrat());
        var invalide = new Reservation();
        assertThrows(IllegalArgumentException.class, () -> service.create(invalide));
    }

    @Test
    void maintenanceCreationEtModificationDesChamps() {
        var repository = mock(IMaintenanceRepository.class);
        var service = new BasicMaintenanceServiceImpl(repository);
        sauvegarderTelQuel(repository);
        var nouvelle = new Maintenance();
        nouvelle.setDateDebut(DATE);
        nouvelle.setDateFin(DATE.plusDays(1));
        nouvelle.setDescription("Vidange");
        nouvelle.setVehicule(new Vehicule());
        assertSame(nouvelle, service.create(nouvelle));
        var existante = new Maintenance();
        existante.setIdMaintenance(3L);
        when(repository.findById(3L)).thenReturn(Optional.of(existante));

        assertSame(existante, service.update(3L, nouvelle));
        assertEquals(3L, existante.getIdMaintenance());
        assertEquals(DATE, existante.getDateDebut());
        assertEquals(DATE.plusDays(1), existante.getDateFin());
        assertEquals("Vidange", existante.getDescription());
        assertSame(nouvelle.getVehicule(), existante.getVehicule());
        var invalide = new Maintenance();
        assertThrows(IllegalArgumentException.class, () -> service.create(invalide));
    }

    @Test
    void contratCreationEtModificationDuMontantEtDeLaValidation() {
        var repository = mock(IContratRepository.class);
        var service = new BasicContratServiceImpl(repository);
        sauvegarderTelQuel(repository);
        var nouveau = new Contrat();
        nouveau.setDateSignature(DATE);
        nouveau.setMontantTotal(BigDecimal.valueOf(500));
        nouveau.setValide(true);
        assertSame(nouveau, service.create(nouveau));
        var existant = new Contrat();
        existant.setIdContrat(4L);
        when(repository.findById(4L)).thenReturn(Optional.of(existant));

        assertSame(existant, service.update(4L, nouveau));
        assertEquals(4L, existant.getIdContrat());
        assertEquals(DATE, existant.getDateSignature());
        assertEquals(BigDecimal.valueOf(500), existant.getMontantTotal());
        assertTrue(existant.isValide());
        var invalide = new Contrat();
        assertThrows(IllegalArgumentException.class, () -> service.create(invalide));
    }

    @Test
    void paiementLectureSeuleEtCasIntrouvable() {
        var repository = mock(IPaiementRepository.class);
        var service = new BasicPaiementServiceImpl(repository);
        var paiement = new Paiement();
        paiement.setIdPaiement(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(paiement));
        when(repository.findAll()).thenReturn(List.of(paiement));

        assertSame(paiement, service.findById(5L));
        assertEquals(List.of(paiement), service.findAll());
        var erreur = assertThrows(ResourceNotFoundException.class, () -> service.findById(999L));
        assertTrue(erreur.getMessage().contains("Paiement"));
        verify(repository, never()).save(any());
        verify(repository, never()).deleteById(any());
    }
}
