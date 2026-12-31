package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findFirstByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);
    Optional<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    // Keyword query: réservations d'un client pour un véhicule dont la dateFin est entre deux dates, triée par dateFin décroissant
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate dateDebut, LocalDate dateFin);

    @Query("SELECT r FROM Reservation r " +
           "WHERE r.statut NOT IN (tn.esprit.autoloc.domain.StatutReservation.TERMINEE, tn.esprit.autoloc.domain.StatutReservation.ANNULEE) " +
           "AND r.dateFin < :today")
    List<Reservation> findReservationsTermineesNonCloturees(@Param("today") LocalDate today);
}
