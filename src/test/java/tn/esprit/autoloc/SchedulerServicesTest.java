package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.ContratSchedulerService;
import tn.esprit.autoloc.service.VehiculeSchedulerService;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class SchedulerServicesTest {

    private ContratSchedulerService contratSchedulerService;
    private VehiculeSchedulerService vehiculeSchedulerService;

    private List<Contrat> contratDatabase;
    private List<Reservation> reservationDatabase;
    private Map<Long, Vehicule> vehiculeDatabase;

    @BeforeEach
    public void setUp() {
        contratDatabase = new ArrayList<>();
        reservationDatabase = new ArrayList<>();
        vehiculeDatabase = new HashMap<>();

        // Repository stub ContratRepository
        ContratRepository contratRepositoryStub = (ContratRepository) Proxy.newProxyInstance(
                ContratRepository.class.getClassLoader(),
                new Class<?>[]{ContratRepository.class},
                (proxy, method, args) -> {
                    String methodName = method.getName();
                    if ("findContratsArrivantAEcheance".equals(methodName)) {
                        LocalDate startDate = (LocalDate) args[0];
                        LocalDate endDate = (LocalDate) args[1];
                        List<Contrat> result = new ArrayList<>();
                        for (Contrat c : contratDatabase) {
                            if (Boolean.TRUE.equals(c.getValide()) && c.getReservation() != null) {
                                LocalDate dateFin = c.getReservation().getDateFin();
                                StatutReservation st = c.getReservation().getStatut();
                                boolean notCancelled = st != StatutReservation.ANNULEE && st != StatutReservation.TERMINEE;
                                if (notCancelled && dateFin != null && !dateFin.isBefore(startDate) && !dateFin.isAfter(endDate)) {
                                    result.add(c);
                                }
                            }
                        }
                        return result;
                    }
                    return null;
                }
        );

        // Repository stub ReservationRepository
        ReservationRepository reservationRepositoryStub = (ReservationRepository) Proxy.newProxyInstance(
                ReservationRepository.class.getClassLoader(),
                new Class<?>[]{ReservationRepository.class},
                (proxy, method, args) -> {
                    String methodName = method.getName();
                    if ("findReservationsTermineesNonCloturees".equals(methodName)) {
                        LocalDate today = (LocalDate) args[0];
                        List<Reservation> result = new ArrayList<>();
                        for (Reservation r : reservationDatabase) {
                            boolean notTerminee = r.getStatut() != StatutReservation.TERMINEE && r.getStatut() != StatutReservation.ANNULEE;
                            if (notTerminee && r.getDateFin() != null && r.getDateFin().isBefore(today)) {
                                result.add(r);
                            }
                        }
                        return result;
                    }
                    if ("save".equals(methodName)) {
                        Reservation r = (Reservation) args[0];
                        return r;
                    }
                    return null;
                }
        );

        // Repository stub VehiculeRepository
        VehiculeRepository vehiculeRepositoryStub = (VehiculeRepository) Proxy.newProxyInstance(
                VehiculeRepository.class.getClassLoader(),
                new Class<?>[]{VehiculeRepository.class},
                (proxy, method, args) -> {
                    String methodName = method.getName();
                    if ("save".equals(methodName)) {
                        Vehicule v = (Vehicule) args[0];
                        if (v.getIdVehicule() != null) {
                            vehiculeDatabase.put(v.getIdVehicule(), v);
                        }
                        return v;
                    }
                    return null;
                }
        );

        contratSchedulerService = new ContratSchedulerService();
        ReflectionTestUtils.setField(contratSchedulerService, "contratRepository", contratRepositoryStub);

        vehiculeSchedulerService = new VehiculeSchedulerService();
        ReflectionTestUtils.setField(vehiculeSchedulerService, "reservationRepository", reservationRepositoryStub);
        ReflectionTestUtils.setField(vehiculeSchedulerService, "vehiculeRepository", vehiculeRepositoryStub);
    }

    @Test
    @DisplayName("1. ContratSchedulerService - Identifie les contrats sous 48h")
    public void testIdentifierContratsSous48Heures() {
        LocalDate today = LocalDate.now();

        // Client & Véhicule de test
        Client client = new Client();
        client.setNom("Ben Salah");
        client.setPrenom("Mohamed");

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);
        vehicule.setImmatriculation("123-TN-456");
        vehicule.setModele("Clio 5");

        // Contrat 1: Échéance demain (+1 jour) -> DOIT ÊTRE IDENTIFIÉ
        Reservation res1 = new Reservation();
        res1.setIdReservation(101L);
        res1.setDateDebut(today.minusDays(5));
        res1.setDateFin(today.plusDays(1));
        res1.setStatut(StatutReservation.CONFIRMEE);
        res1.setClient(client);
        res1.setVehicule(vehicule);

        Contrat contrat1 = new Contrat();
        contrat1.setIdContrat(1L);
        contrat1.setValide(true);
        contrat1.setMontantTotal(new BigDecimal("350.00"));
        contrat1.setReservation(res1);

        // Contrat 2: Échéance dans 10 jours -> NE DOIT PAS ÊTRE IDENTIFIÉ
        Reservation res2 = new Reservation();
        res2.setIdReservation(102L);
        res2.setDateDebut(today);
        res2.setDateFin(today.plusDays(10));
        res2.setStatut(StatutReservation.CONFIRMEE);
        res2.setClient(client);
        res2.setVehicule(vehicule);

        Contrat contrat2 = new Contrat();
        contrat2.setIdContrat(2L);
        contrat2.setValide(true);
        contrat2.setMontantTotal(new BigDecimal("800.00"));
        contrat2.setReservation(res2);

        // Contrat 3: Déjà annulé -> NE DOIT PAS ÊTRE IDENTIFIÉ
        Reservation res3 = new Reservation();
        res3.setIdReservation(103L);
        res3.setDateDebut(today.minusDays(2));
        res3.setDateFin(today.plusDays(1));
        res3.setStatut(StatutReservation.ANNULEE);
        res3.setClient(client);
        res3.setVehicule(vehicule);

        Contrat contrat3 = new Contrat();
        contrat3.setIdContrat(3L);
        contrat3.setValide(true);
        contrat3.setMontantTotal(new BigDecimal("200.00"));
        contrat3.setReservation(res3);

        contratDatabase.add(contrat1);
        contratDatabase.add(contrat2);
        contratDatabase.add(contrat3);

        List<Contrat> contratsTrouves = contratSchedulerService.identifierContratsSous48Heures();

        assertNotNull(contratsTrouves);
        assertEquals(1, contratsTrouves.size(), "Un seul contrat doit être identifié sous 48h");
        assertEquals(1L, contratsTrouves.get(0).getIdContrat());
    }

    @Test
    @DisplayName("2. VehiculeSchedulerService - Remet véhicule à DISPONIBLE et clôture réservation à TERMINEE")
    public void testLibererVehiculesEtCloturerLocations() {
        LocalDate today = LocalDate.now();

        // Véhicule 1: Loué
        Vehicule v1 = new Vehicule();
        v1.setIdVehicule(1L);
        v1.setImmatriculation("200-TN-111");
        v1.setModele("Golf 8");
        v1.setStatut(StatutVehicule.LOUE);
        vehiculeDatabase.put(1L, v1);

        // Réservation 1: Finie hier -> Doit passer à TERMINEE et véhicule 1 à DISPONIBLE
        Reservation res1 = new Reservation();
        res1.setIdReservation(201L);
        res1.setDateDebut(today.minusDays(5));
        res1.setDateFin(today.minusDays(1)); // Finie hier
        res1.setStatut(StatutReservation.CONFIRMEE);
        res1.setVehicule(v1);

        // Véhicule 2: En cours de location (finit dans 3 jours)
        Vehicule v2 = new Vehicule();
        v2.setIdVehicule(2L);
        v2.setImmatriculation("200-TN-222");
        v2.setStatut(StatutVehicule.LOUE);
        vehiculeDatabase.put(2L, v2);

        Reservation res2 = new Reservation();
        res2.setIdReservation(202L);
        res2.setDateDebut(today.minusDays(2));
        res2.setDateFin(today.plusDays(3)); // Toujours en cours
        res2.setStatut(StatutReservation.CONFIRMEE);
        res2.setVehicule(v2);

        reservationDatabase.add(res1);
        reservationDatabase.add(res2);

        int traites = vehiculeSchedulerService.libererVehiculesEtCloturerLocations();

        assertEquals(1, traites, "Une seule réservation doit être clôturée");
        assertEquals(StatutReservation.TERMINEE, res1.getStatut(), "La réservation doit passer à TERMINEE");
        assertEquals(StatutVehicule.DISPONIBLE, v1.getStatut(), "Le véhicule doit repasser à DISPONIBLE");

        // Vérification que la réservation 2 et le véhicule 2 ne sont pas modifiés
        assertEquals(StatutReservation.CONFIRMEE, res2.getStatut());
        assertEquals(StatutVehicule.LOUE, v2.getStatut());
    }
}
