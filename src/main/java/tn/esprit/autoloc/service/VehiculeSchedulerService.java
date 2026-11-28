package tn.esprit.autoloc.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class VehiculeSchedulerService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private VehiculeRepository vehiculeRepository;

    /**
     * Tâche planifiée exécutée chaque jour à 1h du matin (01:00:00).
     * Expression cron: "0 0 1 * * *" (chaque jour à 01h00).
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void libererVehiculesEtCloturerLocationsScheduled() {
        libererVehiculesEtCloturerLocations();
    }

    /**
     * Méthode métier réutilisable et testable unitairement :
     * Remet le statut du véhicule à DISPONIBLE à la fin de la location
     * et clôture la réservation (StatutReservation.TERMINEE).
     */
    @Transactional
    public int libererVehiculesEtCloturerLocations() {
        LocalDate today = LocalDate.now();
        log.info("[VehiculeScheduler] Début de la vérification des locations échues à la date du {}", today);

        List<Reservation> reservationsTerminees = reservationRepository.findReservationsTermineesNonCloturees(today);

        if (reservationsTerminees.isEmpty()) {
            log.info("[VehiculeScheduler] Aucune location terminée à clôturer.");
            return 0;
        }

        int count = 0;
        for (Reservation reservation : reservationsTerminees) {
            // 1. Clôturer la réservation (StatutReservation.TERMINEE)
            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            // 2. Remettre le statut du véhicule à DISPONIBLE
            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null) {
                // Si le véhicule était loué, on le remet à DISPONIBLE
                // Si le véhicule est en MAINTENANCE, on conserve son statut de maintenance
                if (vehicule.getStatut() == null || vehicule.getStatut() == StatutVehicule.LOUE) {
                    vehicule.setStatut(StatutVehicule.DISPONIBLE);
                    vehiculeRepository.save(vehicule);
                    log.info("[VehiculeScheduler] Véhicule {} ({}) remis à DISPONIBLE.",
                            vehicule.getImmatriculation(), vehicule.getModele());
                } else {
                    log.info("[VehiculeScheduler] Véhicule {} conserve son statut {}",
                            vehicule.getImmatriculation(), vehicule.getStatut());
                }
            }

            log.info("[VehiculeScheduler] Réservation ID {} clôturée avec le statut TERMINEE (Date fin: {}).",
                    reservation.getIdReservation(), reservation.getDateFin());
            count++;
        }

        log.info("[VehiculeScheduler] Clôture terminée : {} location(s) traitée(s).", count);
        return count;
    }
}
