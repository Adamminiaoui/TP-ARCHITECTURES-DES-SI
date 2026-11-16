package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import tn.esprit.autoloc.calcul.*;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.io.*;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.*;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class SimulationTests {
    private AnnotationConfigApplicationContext contexte(boolean console) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.getEnvironment().getPropertySources().addFirst(
                new MapPropertySource("test", Map.of("autoloc.rapport.console", console)));
        context.registerBean(IAgenceRepository.class, () -> mock(IAgenceRepository.class));
        context.registerBean(IEmployeRepository.class, () -> mock(IEmployeRepository.class));
        context.registerBean(IEquipementRepository.class, () -> mock(IEquipementRepository.class));
        context.registerBean(IVehiculeRepository.class, () -> mock(IVehiculeRepository.class));
        context.register(TarifStandard.class, TarifWeekend.class, TarifLongueDuree.class,
                BasicVehiculeServiceImpl.class, BasicAgenceServiceImpl.class, AgenceServiceImpl.class,
                BasicEmployeServiceImpl.class,
                RapportTextuel.class, RapportConsoleDecorator.class, RapportFactory.class);
        context.refresh();
        return context;
    }

    private Vehicule vehicule(String tarif) {
        Vehicule vehicule = new Vehicule();
        vehicule.setTarifJournalier(new BigDecimal(tarif));
        return vehicule;
    }

    @Test
    void offresEtSeuilLongueDuree() {
        try (var context = contexte(false)) {
            IVehiculeService service = context.getBean(IVehiculeService.class);
            assertEquals(500, service.calculTarif(vehicule("100"), 5, VehiculeOffre.STANDARD), 0.001);
            assertEquals(400, service.calculTarif(vehicule("100"), 5, VehiculeOffre.WEEKEND), 0.001);
            assertEquals(375, service.calculTarif(vehicule("100"), 5, VehiculeOffre.LONGUE_DUREE), 0.001);
            assertEquals(1950, service.calculTarif(vehicule("100"), 26, VehiculeOffre.LONGUE_DUREE), 0.001);
            assertEquals(1923.75, service.calculTarif(vehicule("100"), 27, VehiculeOffre.LONGUE_DUREE), 0.001);
            assertEquals(2137.5, service.calculTarif(vehicule("100"), 30, VehiculeOffre.LONGUE_DUREE), 0.001);
        }
    }

    @Test
    void rapportCompletEtRapportConsole() {
        Agence agence = new Agence();
        agence.setIdAgence(2L);
        agence.setNom("Agence test");
        agence.setTelephone("71111111");
        agence.getVehicules().add(vehicule("100"));
        agence.getVehicules().add(vehicule("80"));
        for (boolean console : new boolean[]{false, true}) {
            try (var context = contexte(console)) {
                assertInstanceOf(AgenceServiceImpl.class, context.getBean(IAgenceService.class));
                String rapport = context.getBean(ISimulationAgenceService.class)
                        .simuler(agence, 30, VehiculeOffre.LONGUE_DUREE);
                assertTrue(rapport.endsWith("Total tarif : 3937.5"));
                if (console) {
                    assertEquals("Total tarif : 3937.5", rapport);
                } else {
                    assertTrue(rapport.contains("Id : 2, Nom : Agence test, Num tel : 71111111"));
                }
            }
        }
    }
}
