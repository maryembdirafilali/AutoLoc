package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.web.dto.TopClientReservationsDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

public interface IRequetesMetierService {

    List<ContratDTO> contratsDuClient(String nom, String prenom);

    List<ReservationDTO> reservationsDuClientPourVehicule(
            Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin);

    List<AgenceDTO> agencesAvecContratSuperieurA(BigDecimal montant);

    List<VehiculeDTO> vehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);

    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();

    List<ContratDTO> contratsArrivantAEcheance(int heures);

    List<TopClientReservationsDTO> topClientsParReservations();
}
