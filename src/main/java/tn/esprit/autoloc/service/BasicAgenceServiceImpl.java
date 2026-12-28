package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import java.util.List;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.exception.MultipleResultsException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

@Service
public class BasicAgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final IEmployeService employeService;

    public BasicAgenceServiceImpl(IAgenceRepository repository, IEmployeService employeService) {
        super(repository);
        this.agenceRepository = repository;
        this.employeService = employeService;
    }

    @Override
    @ReportBehavior(type = ReportType.LOGGER)
    public void checkEffictif() {
        var reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader("Contrôle de l'effectif des agences");
        for (var agence : agenceRepository.compterEmployes()) {
            if (agence.effectif().longValue() != agence.nbEmployes()) {
                reporter.putEffectif("Id : " + agence.idAgence() + ", Nom : " + agence.nom()
                        + ", Effectif déclaré : " + agence.effectif()
                        + ", Nombre d'employés : " + agence.nbEmployes());
            }
        }
    }

    @Override
    public Agence chercherParNom(String nom) {
        if (!Utils.isNotEmpty(nom)) throw new IllegalArgumentException("Le nom est obligatoire");
        var agences = agenceRepository.findByNom(nom);
        if (agences.isEmpty()) throw new ResourceNotFoundException("Agence", "nom", nom);
        if (agences.size() > 1) throw new MultipleResultsException("agences", "nom", nom);
        return agences.get(0);
    }

    @Override
    public List<Agence> chercherParAdresse(String partie) {
        if (!Utils.isNotEmpty(partie)) throw new IllegalArgumentException("L'adresse est obligatoire");
        return agenceRepository.findByAdresseContainingIgnoreCase(partie);
    }

    @Override
    public List<AgenceVehiculeCountDTO> compterVehicules() {
        return agenceRepository.compterVehicules();
    }

    @Override
    @Transactional
    public Agence updateAvecEmployes(Long id, Agence agence, List<Employe> employes) {
        var agenceExistante = update(id, agence);
        for (var employe : employes) {
            agenceExistante.addEmploye(employe);
            employeService.create(employe);
        }
        agenceExistante.setEffectif(agenceExistante.getEmployes().size());
        return repository.save(agenceExistante);
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return agence != null
                && (!isNew || agence.getIdAgence() == null)
                && Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getVille())
                && Utils.isNotEmpty(agence.getAdresse())
                && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }
}
