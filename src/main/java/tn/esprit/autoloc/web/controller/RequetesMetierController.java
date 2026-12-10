package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.IRequetesMetierService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.web.dto.TopClientReservationsDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Tag(name = "Requêtes métier", description = "Consultations dérivées et rapports JPQL")
@RestController
@RequestMapping("/requetes")
@RequiredArgsConstructor
@Validated
public class RequetesMetierController {

    private final IRequetesMetierService requetesMetierService;

    @Operation(summary = "Contrats d'un client recherché par nom et prénom")
    @GetMapping("/contrats/client")
    public List<ContratDTO> contratsDuClient(
            @RequestParam String nom, @RequestParam String prenom) {
        return requetesMetierService.contratsDuClient(nom, prenom);
    }

    @Operation(summary = "Réservations d'un client pour un véhicule, triées par date de fin décroissante")
    @GetMapping("/reservations/client-vehicule")
    public List<ReservationDTO> reservationsDuClientPourVehicule(
            @RequestParam Long clientId,
            @RequestParam Long vehiculeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return requetesMetierService.reservationsDuClientPourVehicule(clientId, vehiculeId, dateDebut, dateFin);
    }

    @Operation(summary = "Agences ayant au moins un contrat supérieur au montant indiqué")
    @GetMapping("/agences/contrats-superieurs")
    public List<AgenceDTO> agencesAvecContratSuperieurA(
            @RequestParam @DecimalMin("0.0") BigDecimal montant) {
        return requetesMetierService.agencesAvecContratSuperieurA(montant);
    }

    @Operation(summary = "Véhicules disponibles par ville, catégorie et période")
    @GetMapping("/vehicules/disponibles")
    public List<VehiculeDTO> vehiculesDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return requetesMetierService.vehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    }

    @Operation(summary = "Chiffre d'affaires total par agence")
    @GetMapping("/agences/chiffre-affaires")
    public List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence() {
        return requetesMetierService.chiffreAffairesParAgence();
    }

    @Operation(summary = "Contrats arrivant à échéance dans le nombre d'heures indiqué")
    @GetMapping("/contrats/echeance")
    public List<ContratDTO> contratsArrivantAEcheance(@RequestParam @Min(1) int heures) {
        return requetesMetierService.contratsArrivantAEcheance(heures);
    }

    @Operation(summary = "Top 5 des clients par nombre de réservations")
    @GetMapping("/clients/top-reservations")
    public List<TopClientReservationsDTO> topClientsParReservations() {
        return requetesMetierService.topClientsParReservations();
    }
}
