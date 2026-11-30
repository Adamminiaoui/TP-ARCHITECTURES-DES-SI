package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AutolocMapper {

    AgenceDTO toDto(Agence entity);

    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "employes", ignore = true)
    @Mapping(target = "effectif", ignore = true)
    Agence toEntity(AgenceDTO dto);

    List<AgenceDTO> toAgenceDtos(List<Agence> entities);

    ClientDTO toDto(Client entity);

    @Mapping(target = "reservations", ignore = true)
    Client toEntity(ClientDTO dto);

    List<ClientDTO> toClientDtos(List<Client> entities);

    ContratDTO toDto(Contrat entity);

    @Mapping(target = "reservation", ignore = true)
    @Mapping(target = "paiements", ignore = true)
    Contrat toEntity(ContratDTO dto);

    List<ContratDTO> toContratDtos(List<Contrat> entities);

    @Mapping(target = "idAgence", source = "agence.idAgence")
    EmployeDTO toDto(Employe entity);

    @Mapping(target = "agence", source = "idAgence")
    Employe toEntity(EmployeDTO dto);

    List<EmployeDTO> toEmployeDtos(List<Employe> entities);

    EquipementDTO toDto(Equipement entity);

    @Mapping(target = "vehicules", ignore = true)
    Equipement toEntity(EquipementDTO dto);

    List<EquipementDTO> toEquipementDtos(List<Equipement> entities);

    @Mapping(target = "idVehicule", source = "vehicule.idVehicule")
    MaintenanceDTO toDto(Maintenance entity);

    @Mapping(target = "vehicule", source = "idVehicule")
    Maintenance toEntity(MaintenanceDTO dto);

    List<MaintenanceDTO> toMaintenanceDtos(List<Maintenance> entities);

    @Mapping(target = "idContrat", source = "contrat.idContrat")
    PaiementDTO toDto(Paiement entity);

    @Mapping(target = "contrat", source = "idContrat")
    Paiement toEntity(PaiementDTO dto);

    List<PaiementDTO> toPaiementDtos(List<Paiement> entities);

    @Mapping(target = "idClient", source = "client.idClient")
    @Mapping(target = "idVehicule", source = "vehicule.idVehicule")
    @Mapping(target = "idContrat", source = "contrat.idContrat")
    ReservationDTO toDto(Reservation entity);

    @Mapping(target = "client", source = "idClient")
    @Mapping(target = "vehicule", source = "idVehicule")
    @Mapping(target = "contrat", source = "idContrat")
    Reservation toEntity(ReservationDTO dto);

    List<ReservationDTO> toReservationDtos(List<Reservation> entities);

    @Mapping(target = "idAgence", source = "agence.idAgence")
    VehiculeDTO toDto(Vehicule entity);

    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "agence", source = "idAgence")
    Vehicule toEntity(VehiculeDTO dto);

    List<VehiculeDTO> toVehiculeDtos(List<Vehicule> entities);

    List<Employe> toEmployes(List<EmployeDTO> dtos);

    default Agence agenceParId(Long id) {
        if (id == null) return null;
        var agence = new Agence();
        agence.setIdAgence(id);
        return agence;
    }

    default Vehicule vehiculeParId(Long id) {
        if (id == null) return null;
        var vehicule = new Vehicule();
        vehicule.setIdVehicule(id);
        return vehicule;
    }

    default Client clientParId(Long id) {
        if (id == null) return null;
        var client = new Client();
        client.setIdClient(id);
        return client;
    }

    default Contrat contratParId(Long id) {
        if (id == null) return null;
        var contrat = new Contrat();
        contrat.setIdContrat(id);
        return contrat;
    }
}
