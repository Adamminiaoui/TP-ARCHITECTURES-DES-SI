package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findByNom(String nom);

    List<Agence> findByAdresseContainingIgnoreCase(String partie);

    @Query("select new tn.esprit.autoloc.repository.AgenceVehiculeCountDTO(a.idAgence, a.nom, count(v)) " +
            "from Agence a left join a.vehicules v group by a.idAgence, a.nom order by a.idAgence")
    List<AgenceVehiculeCountDTO> compterVehicules();

    @Query("select new tn.esprit.autoloc.repository.AgenceVehiculeCountDTO(a.idAgence, a.nom, a.effectif, count(e)) " +
            "from Agence a left join a.employes e group by a.idAgence, a.nom, a.effectif order by a.idAgence")
    List<AgenceVehiculeCountDTO> compterEmployes();
}
