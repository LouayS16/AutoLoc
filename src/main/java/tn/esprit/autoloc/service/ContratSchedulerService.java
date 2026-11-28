package tn.esprit.autoloc.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.ContratRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class ContratSchedulerService {

    @Autowired
    private ContratRepository contratRepository;

    /**
     * Tâche planifiée exécutée tous les jours de la semaine à 7h00 du matin.
     * Expression cron: "0 0 7 * * MON-FRI" (du lundi au vendredi à 07:00:00).
     * Note: pour exécuter tous les jours (7j/7), utiliser "0 0 7 * * *".
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void identifierContratsSous48HeuresScheduled() {
        identifierContratsSous48Heures();
    }

    /**
     * Méthode métier réutilisable et testable unitairement :
     * Identifie et journalise tous les contrats arrivant à échéance sous 48 heures.
     */
    @Transactional(readOnly = true)
    public List<Contrat> identifierContratsSous48Heures() {
        LocalDate today = LocalDate.now();
        LocalDate dans48Heures = today.plusDays(2);

        log.info("[ContratScheduler] Début de la vérification des contrats arrivant à échéance entre le {} et le {}", today, dans48Heures);

        List<Contrat> contratsAEcheance = contratRepository.findContratsArrivantAEcheance(today, dans48Heures);

        if (contratsAEcheance.isEmpty()) {
            log.info("[ContratScheduler] Aucun contrat n'arrive à échéance sous 48 heures.");
        } else {
            log.warn("[ContratScheduler] {} contrat(s) arrivent à échéance sous 48 heures :", contratsAEcheance.size());
            for (Contrat contrat : contratsAEcheance) {
                String nomClient = (contrat.getReservation() != null && contrat.getReservation().getClient() != null)
                        ? contrat.getReservation().getClient().getNom() : "N/A";
                String prenomClient = (contrat.getReservation() != null && contrat.getReservation().getClient() != null)
                        ? contrat.getReservation().getClient().getPrenom() : "N/A";
                String immatVehicule = (contrat.getReservation() != null && contrat.getReservation().getVehicule() != null)
                        ? contrat.getReservation().getVehicule().getImmatriculation() : "N/A";
                LocalDate dateFin = (contrat.getReservation() != null)
                        ? contrat.getReservation().getDateFin() : null;

                log.warn("  --> Contrat ID: {} | Date Fin Réservation: {} | Client: {} {} | Véhicule: {} | Montant: {} TND",
                        contrat.getIdContrat(),
                        dateFin,
                        nomClient,
                        prenomClient,
                        immatVehicule,
                        contrat.getMontantTotal());
            }
        }

        return contratsAEcheance;
    }
}
