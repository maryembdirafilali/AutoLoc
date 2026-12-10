package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

@Repository
public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montant);

    @Query("""
            select new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO(
                a.idAgence, a.nom, coalesce(sum(c.montantTotal), :zero)
            )
            from Agence a
            left join a.vehicules v
            left join v.reservations r
            left join r.contrat c
            group by a.idAgence, a.nom
            order by a.nom
            """)
    List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence(
            @Param("zero") BigDecimal zero);
}
