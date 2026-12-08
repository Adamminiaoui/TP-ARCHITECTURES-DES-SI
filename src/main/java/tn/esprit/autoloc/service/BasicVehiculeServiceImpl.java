package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.calcul.ITarifStrategy;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

@Service
public class  BasicVehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long>
        implements IVehiculeService {

    private static final ZoneId TIME_ZONE = ZoneId.of("Africa/Tunis");
    private final IVehiculeRepository vehiculeRepository;
    private final Map<String, ITarifStrategy> strategies;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    public BasicVehiculeServiceImpl(IVehiculeRepository repository,
                                    Map<String, ITarifStrategy> strategies,
                                    IAgenceRepository agenceRepository,
                                    IEquipementRepository equipementRepository) {
        super(repository);
        this.vehiculeRepository = repository;
        this.strategies = strategies;
        this.agenceRepository = agenceRepository;
        this.equipementRepository = equipementRepository;
    }

    @Override
    public boolean check(Vehicule vehicule, boolean isNew) {
        return vehicule != null
                && (!isNew || vehicule.getIdVehicule() == null)
                && Utils.isNotEmpty(vehicule.getImmatriculation())
                && Utils.isNotEmpty(vehicule.getMarque())
                && Utils.isNotEmpty(vehicule.getModele())
                && vehicule.getCategorie() != null
                && vehicule.getTarifJournalier() != null
                && vehicule.getStatut() != null;
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule vehicule) {
        return vehicule.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
    }

    @Override
    public void desaffecter(Long id) {
        var vehicule = findById(id);
        vehicule.setAgence(null);
        repository.save(vehicule);
    }

    @Override
    public void affecter(Long idVehicule, Long idAgence) {
        var vehicule = findById(idVehicule);
        var agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", String.valueOf(idAgence)));
        vehicule.setAgence(agence);
        repository.save(vehicule);
    }

    @Override
    @Transactional
    public void affecterEquipement(Long idVehicule, Long idEquipement) {
        var vehicule = findById(idVehicule);
        var equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", String.valueOf(idEquipement)));
        vehicule.getEquipements().add(equipement);
        repository.save(vehicule);
    }

    @Override
    public double calculTarif(Vehicule vehicule, int nombreJours, VehiculeOffre offre) {
        if (vehicule == null || vehicule.getTarifJournalier() == null
                || nombreJours <= 0 || offre == null) {
            throw new IllegalArgumentException("Véhicule, nombre de jours ou offre invalide");
        }
        return strategies.get(offre.getBeanName()).calculer(vehicule, nombreJours);
    }

    @Override
    public List<Vehicule> chercherTarifMinimum(BigDecimal montant) {
        if (montant == null || montant.signum() < 0) throw new IllegalArgumentException("Tarif minimum invalide");
        return vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(montant);
    }

    @Override
    public Vehicule chercherParImmatriculation(String immatriculation) {
        if (!Utils.isNotEmpty(immatriculation)) throw new IllegalArgumentException("Immatriculation obligatoire");
        return vehiculeRepository.chercherParImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", "immatriculation", immatriculation));
    }

    @Override
    public List<Vehicule> chercherParEffectif(int effectif) {
        if (effectif < 0) throw new IllegalArgumentException("Effectif invalide");
        return vehiculeRepository.chercherParEffectif(effectif);
    }

    @Override
    public List<String> listerMarques() {
        return vehiculeRepository.listerMarques();
    }

    @Override
    public List<Vehicule> chercherAuDessusDeLaMoyenne() {
        return vehiculeRepository.chercherAuDessusDeLaMoyenne();
    }

    @Override
    public Vehicule ajouterParDefaut() {
        var vehicule = new Vehicule();
        var date = LocalDate.now(TIME_ZONE).format(DateTimeFormatter.BASIC_ISO_DATE);
        vehicule.setImmatriculation("DEF-" + date + "-" + UUID.randomUUID().toString().substring(0, 7));
        vehicule.setMarque("Standard");
        vehicule.setModele("Par défaut");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(BigDecimal.valueOf(100));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return create(vehicule);
    }
}
