package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.AgenceChiffreAffairesDTO;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface AgenceRepository extends JpaRepository<Agence, Long> {

    // Keyword query: agences ayant au moins un contrat avec montantTotal > montant
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    // JPQL: chiffre d'affaires (somme des montants de contrats) par agence
    @Query("SELECT new tn.esprit.autoloc.dto.AgenceChiffreAffairesDTO(" +
           "a.idAgence, a.nom, a.ville, SUM(c.montantTotal), COUNT(c)) " +
           "FROM Agence a " +
           "LEFT JOIN a.vehicules v " +
           "LEFT JOIN v.reservations r " +
           "LEFT JOIN r.contrat c " +
           "GROUP BY a.idAgence, a.nom, a.ville " +
           "ORDER BY SUM(c.montantTotal) DESC")
    List<AgenceChiffreAffairesDTO> calculateChiffreAffairesParAgence();
}
