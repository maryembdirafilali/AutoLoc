package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Contrat;

@Repository
public interface IContratRepository extends JpaRepository<Contrat, Long> {

    Optional<Contrat> findFirstByDateSignature(LocalDate dateSignature);

    List<Contrat> findByReservation_DateFinBetween(LocalDate debut, LocalDate fin);

    List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(String nom, String prenom);

    @Query("""
            select c from Contrat c
            where c.dateEcheance >= :maintenant
              and c.dateEcheance <= :limite
            order by c.dateEcheance asc
            """)
    List<Contrat> findContratsArrivantAEcheance(
            @Param("maintenant") LocalDateTime maintenant,
            @Param("limite") LocalDateTime limite);
}
