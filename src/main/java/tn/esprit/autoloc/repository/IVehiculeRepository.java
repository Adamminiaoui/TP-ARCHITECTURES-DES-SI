package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(BigDecimal montant);

    @Query("select v from Vehicule v where v.immatriculation = :immatriculation")
    Optional<Vehicule> chercherParImmatriculation(@Param("immatriculation") String immatriculation);

    @Query("select v from Vehicule v where v.agence.effectif >= :effectif")
    List<Vehicule> chercherParEffectif(@Param("effectif") int effectif);

    @Query("select distinct v.marque from Vehicule v order by v.marque")
    List<String> listerMarques();

    @Query("select v from Vehicule v where v.tarifJournalier > " +
            "(select avg(autre.tarifJournalier) from Vehicule autre) order by v.tarifJournalier desc")
    List<Vehicule> chercherAuDessusDeLaMoyenne();
}
