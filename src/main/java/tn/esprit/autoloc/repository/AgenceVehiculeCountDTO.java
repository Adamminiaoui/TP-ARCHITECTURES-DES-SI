package tn.esprit.autoloc.repository;

public record AgenceVehiculeCountDTO(Long idAgence, String nom, Long nombreVehicules,
                                    Integer effectif, Long nbEmployes) {

    public AgenceVehiculeCountDTO(Long idAgence, String nom, Long nombreVehicules) {
        this(idAgence, nom, nombreVehicules, null, null);
    }

    public AgenceVehiculeCountDTO(Long idAgence, String nom, Integer effectif, Long nbEmployes) {
        this(idAgence, nom, null, effectif, nbEmployes);
    }
}
