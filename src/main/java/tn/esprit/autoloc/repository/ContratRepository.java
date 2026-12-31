package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {
    Optional<Contrat> findByReservation(Reservation reservation);
    Optional<Contrat> findByReservationIdReservation(Long idReservation);

    // Keyword query: contrats d'un client par nom et prénom
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    @Query("SELECT c FROM Contrat c JOIN c.reservation r " +
           "WHERE c.valide = true " +
           "AND r.statut NOT IN (tn.esprit.autoloc.domain.StatutReservation.ANNULEE, tn.esprit.autoloc.domain.StatutReservation.TERMINEE) " +
           "AND r.dateFin >= :startDate AND r.dateFin <= :endDate")
    List<Contrat> findContratsArrivantAEcheance(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
