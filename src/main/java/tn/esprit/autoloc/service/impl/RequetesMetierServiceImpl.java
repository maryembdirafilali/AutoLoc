package tn.esprit.autoloc.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IRequetesMetierService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.web.dto.TopClientReservationsDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.ReservationMapper;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

@Service
@RequiredArgsConstructor
public class RequetesMetierServiceImpl implements IRequetesMetierService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public List<ContratDTO> contratsDuClient(String nom, String prenom) {
        return contratRepository.findByReservation_Client_NomAndReservation_Client_Prenom(nom, prenom)
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    public List<ReservationDTO> reservationsDuClientPourVehicule(
            Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin) {
        verifierPeriode(dateDebut, dateFin);
        return reservationRepository
                .findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        clientId, vehiculeId, dateDebut, dateFin)
                .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<AgenceDTO> agencesAvecContratSuperieurA(BigDecimal montant) {
        return agenceRepository.findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toDto).toList();
    }

    @Override
    public List<VehiculeDTO> vehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin) {
        verifierPeriode(dateDebut, dateFin);
        return vehiculeRepository.findVehiculesDisponibles(
                        ville, categorie, dateDebut, dateFin, StatutVehicule.DISPONIBLE, StatutReservation.ANNULEE)
                .stream().map(vehiculeMapper::toDto).toList();
    }

    @Override
    public List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence() {
        return agenceRepository.calculerChiffreAffairesParAgence(BigDecimal.ZERO);
    }

    @Override
    public List<ContratDTO> contratsArrivantAEcheance(int heures) {
        LocalDateTime maintenant = LocalDateTime.now();
        return contratRepository.findContratsArrivantAEcheance(maintenant, maintenant.plusHours(heures))
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    public List<TopClientReservationsDTO> topClientsParReservations() {
        return clientRepository.topClientsParReservations(PageRequest.of(0, 5));
    }

    private void verifierPeriode(LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être postérieure ou égale à la date de début");
        }
    }
}
