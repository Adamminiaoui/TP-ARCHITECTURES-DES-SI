package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface  IContratRepository extends JpaRepository<Contrat, Long> {
    @Query("select c from Contrat c where function('year', c.dateSignature) = " +
            "function('year', current_date) order by c.dateSignature desc")
    List<Contrat> chercherSignesCetteAnnee();
}
