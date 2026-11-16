package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.repository.IEquipementRepository;

@Service
public class BasicEquipementServiceImpl extends GenericServiceImpl<Equipement, Long>
        implements IEquipementService {

    public BasicEquipementServiceImpl(IEquipementRepository repository) {
        super(repository);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        var equipement = findById(id);
        equipement.getVehicules().forEach(vehicule -> vehicule.getEquipements().remove(equipement));
        repository.delete(equipement);
    }

    @Override
    public boolean check(Equipement equipement, boolean isNew) {
        return equipement != null
                && (!isNew || equipement.getIdEquipement() == null)
                && Utils.isNotEmpty(equipement.getLibelle());
    }

    @Override
    protected String getEntityName() {
        return "Equipement";
    }

    @Override
    protected Long getId(Equipement equipement) {
        return equipement.getIdEquipement();
    }

    @Override
    protected void setFields(Equipement source, Equipement target) {
        target.setLibelle(source.getLibelle());
    }
}
