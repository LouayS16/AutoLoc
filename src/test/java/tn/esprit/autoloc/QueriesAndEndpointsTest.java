package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.parser.PartTree;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.mapper.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.*;
import tn.esprit.autoloc.web.controller.*;
import tn.esprit.autoloc.web.exception.GlobalExceptionHandler;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class QueriesAndEndpointsTest {

    private ContratServiceImpl contratService;
    private ReservationServiceImpl reservationService;
    private AgenceServiceImpl agenceService;
    private VehiculeServiceImpl vehiculeService;
    private ClientServiceImpl clientService;

    private MockMvc mockMvcContrat;
    private MockMvc mockMvcReservation;
    private MockMvc mockMvcAgence;
    private MockMvc mockMvcVehicule;
    private MockMvc mockMvcClient;

    private List<Contrat> contratsDb;
    private List<Reservation> reservationsDb;
    private List<Agence> agencesDb;
    private List<Vehicule> vehiculesDb;
    private List<Client> clientsDb;

    @BeforeEach
    public void setUp() {
        contratsDb = new ArrayList<>();
        reservationsDb = new ArrayList<>();
        agencesDb = new ArrayList<>();
        vehiculesDb = new ArrayList<>();
        clientsDb = new ArrayList<>();

        // Données de test
        Agence agenceTunis = new Agence();
        agenceTunis.setIdAgence(1L);
        agenceTunis.setNom("AutoLoc Tunis");
        agenceTunis.setVille("Tunis");
        agenceTunis.setAdresse("Avenue Habib Bourguiba");
        agenceTunis.setTelephone("71000111");

        Agence agenceSousse = new Agence();
        agenceSousse.setIdAgence(2L);
        agenceSousse.setNom("AutoLoc Sousse");
        agenceSousse.setVille("Sousse");
        agenceSousse.setAdresse("Boulevard 14 Janvier");
        agenceSousse.setTelephone("73000222");

        Vehicule v1 = new Vehicule();
        v1.setIdVehicule(1L);
        v1.setImmatriculation("123-TN-456");
        v1.setMarque("Peugeot");
        v1.setModele("208");
        v1.setCategorie(CategorieVehicule.CITADINE);
        v1.setTarifJournalier(new BigDecimal("100.00"));
        v1.setStatut(StatutVehicule.DISPONIBLE);
        v1.setAgence(agenceTunis);

        Vehicule v2 = new Vehicule();
        v2.setIdVehicule(2L);
        v2.setImmatriculation("200-TN-999");
        v2.setMarque("Volkswagen");
        v2.setModele("Golf 8");
        v2.setCategorie(CategorieVehicule.CITADINE);
        v2.setTarifJournalier(new BigDecimal("150.00"));
        v2.setStatut(StatutVehicule.DISPONIBLE);
        v2.setAgence(agenceTunis);

        agenceTunis.setVehicules(List.of(v1, v2));
        agenceSousse.setVehicules(new ArrayList<>());

        Client client1 = new Client();
        client1.setIdClient(1L);
        client1.setNom("Ben Salah");
        client1.setPrenom("Ahmed");
        client1.setEmail("ahmed@esprit.tn");
        client1.setTelephone("98111222");
        client1.setNumPermis("P100");

        Client client2 = new Client();
        client2.setIdClient(2L);
        client2.setNom("Trabelsi");
        client2.setPrenom("Sarra");
        client2.setEmail("sarra@esprit.tn");
        client2.setTelephone("22333444");
        client2.setNumPermis("P200");

        Reservation res1 = new Reservation();
        res1.setIdReservation(10L);
        res1.setDateDebut(LocalDate.of(2026, 12, 1));
        res1.setDateFin(LocalDate.of(2026, 12, 5));
        res1.setStatut(StatutReservation.CONFIRMEE);
        res1.setClient(client1);
        res1.setVehicule(v1);

        Reservation res2 = new Reservation();
        res2.setIdReservation(11L);
        res2.setDateDebut(LocalDate.of(2026, 12, 10));
        res2.setDateFin(LocalDate.of(2026, 12, 15));
        res2.setStatut(StatutReservation.CONFIRMEE);
        res2.setClient(client1);
        res2.setVehicule(v1);

        Reservation resEcheance = new Reservation();
        resEcheance.setIdReservation(12L);
        resEcheance.setDateDebut(LocalDate.now().minusDays(2));
        resEcheance.setDateFin(LocalDate.now().plusDays(1));
        resEcheance.setStatut(StatutReservation.CONFIRMEE);
        resEcheance.setClient(client2);
        resEcheance.setVehicule(v2);

        Contrat c1 = new Contrat();
        c1.setIdContrat(100L);
        c1.setDateSignature(LocalDate.of(2026, 11, 25));
        c1.setMontantTotal(new BigDecimal("600.00"));
        c1.setValide(true);
        c1.setReservation(res1);
        res1.setContrat(c1);

        Contrat c2 = new Contrat();
        c2.setIdContrat(101L);
        c2.setDateSignature(LocalDate.now().minusDays(2));
        c2.setMontantTotal(new BigDecimal("450.00"));
        c2.setValide(true);
        c2.setReservation(resEcheance);
        resEcheance.setContrat(c2);

        v1.setReservations(List.of(res1, res2));
        v2.setReservations(List.of(resEcheance));
        client1.setReservations(List.of(res1, res2));
        client2.setReservations(List.of(resEcheance));

        agencesDb.addAll(List.of(agenceTunis, agenceSousse));
        vehiculesDb.addAll(List.of(v1, v2));
        clientsDb.addAll(List.of(client1, client2));
        reservationsDb.addAll(List.of(res1, res2, resEcheance));
        contratsDb.addAll(List.of(c1, c2));

        // Repository Stubs
        ContratRepository contratRepo = (ContratRepository) Proxy.newProxyInstance(
                ContratRepository.class.getClassLoader(),
                new Class<?>[]{ContratRepository.class},
                (proxy, method, args) -> {
                    if ("findByReservationClientNomAndReservationClientPrenom".equals(method.getName())) {
                        String nom = (String) args[0];
                        String prenom = (String) args[1];
                        return contratsDb.stream()
                                .filter(c -> c.getReservation() != null && c.getReservation().getClient() != null
                                        && nom.equals(c.getReservation().getClient().getNom())
                                        && prenom.equals(c.getReservation().getClient().getPrenom()))
                                .toList();
                    }
                    if ("findContratsArrivantAEcheance".equals(method.getName())) {
                        LocalDate start = (LocalDate) args[0];
                        LocalDate end = (LocalDate) args[1];
                        return contratsDb.stream()
                                .filter(c -> Boolean.TRUE.equals(c.getValide()) && c.getReservation() != null)
                                .filter(c -> c.getReservation().getStatut() != StatutReservation.ANNULEE
                                        && c.getReservation().getStatut() != StatutReservation.TERMINEE)
                                .filter(c -> !c.getReservation().getDateFin().isBefore(start)
                                        && !c.getReservation().getDateFin().isAfter(end))
                                .toList();
                    }
                    return null;
                }
        );

        ReservationRepository reservationRepo = (ReservationRepository) Proxy.newProxyInstance(
                ReservationRepository.class.getClassLoader(),
                new Class<?>[]{ReservationRepository.class},
                (proxy, method, args) -> {
                    if ("findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc".equals(method.getName())) {
                        Long idClient = (Long) args[0];
                        Long idVehicule = (Long) args[1];
                        LocalDate d1 = (LocalDate) args[2];
                        LocalDate d2 = (LocalDate) args[3];
                        return reservationsDb.stream()
                                .filter(r -> r.getClient().getIdClient().equals(idClient)
                                        && r.getVehicule().getIdVehicule().equals(idVehicule)
                                        && !r.getDateFin().isBefore(d1)
                                        && !r.getDateFin().isAfter(d2))
                                .sorted(Comparator.comparing(Reservation::getDateFin).reversed())
                                .toList();
                    }
                    return null;
                }
        );

        AgenceRepository agenceRepo = (AgenceRepository) Proxy.newProxyInstance(
                AgenceRepository.class.getClassLoader(),
                new Class<?>[]{AgenceRepository.class},
                (proxy, method, args) -> {
                    if ("findDistinctByVehiculesReservationsContratMontantTotalGreaterThan".equals(method.getName())) {
                        BigDecimal montant = (BigDecimal) args[0];
                        return agencesDb.stream()
                                .filter(a -> a.getVehicules().stream()
                                        .flatMap(v -> v.getReservations().stream())
                                        .map(Reservation::getContrat)
                                        .filter(Objects::nonNull)
                                        .anyMatch(c -> c.getMontantTotal().compareTo(montant) > 0))
                                .toList();
                    }
                    if ("calculateChiffreAffairesParAgence".equals(method.getName())) {
                        return agencesDb.stream().map(a -> {
                            List<Contrat> agenceContrats = a.getVehicules().stream()
                                    .flatMap(v -> v.getReservations().stream())
                                    .map(Reservation::getContrat)
                                    .filter(Objects::nonNull)
                                    .toList();
                            BigDecimal sum = agenceContrats.stream()
                                    .map(Contrat::getMontantTotal)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                            return new AgenceChiffreAffairesDTO(a.getIdAgence(), a.getNom(), a.getVille(), sum, (long) agenceContrats.size());
                        }).sorted(Comparator.comparing(AgenceChiffreAffairesDTO::getChiffreAffaires).reversed()).toList();
                    }
                    return null;
                }
        );

        VehiculeRepository vehiculeRepo = (VehiculeRepository) Proxy.newProxyInstance(
                VehiculeRepository.class.getClassLoader(),
                new Class<?>[]{VehiculeRepository.class},
                (proxy, method, args) -> {
                    if ("findVehiculesDisponibles".equals(method.getName())) {
                        String ville = (String) args[0];
                        CategorieVehicule cat = (CategorieVehicule) args[1];
                        LocalDate debut = (LocalDate) args[2];
                        LocalDate fin = (LocalDate) args[3];
                        return vehiculesDb.stream()
                                .filter(v -> v.getAgence().getVille().equalsIgnoreCase(ville)
                                        && v.getCategorie() == cat
                                        && v.getStatut() == StatutVehicule.DISPONIBLE)
                                .filter(v -> v.getReservations().stream()
                                        .filter(r -> r.getStatut() != StatutReservation.ANNULEE
                                                && r.getStatut() != StatutReservation.TERMINEE)
                                        .noneMatch(r -> !r.getDateDebut().isAfter(fin) && !r.getDateFin().isBefore(debut)))
                                .toList();
                    }
                    return null;
                }
        );

        ClientRepository clientRepo = (ClientRepository) Proxy.newProxyInstance(
                ClientRepository.class.getClassLoader(),
                new Class<?>[]{ClientRepository.class},
                (proxy, method, args) -> {
                    if ("findTopClientsByReservations".equals(method.getName())) {
                        Pageable pageable = (Pageable) args[0];
                        return clientsDb.stream()
                                .map(c -> new TopClientDTO(c.getIdClient(), c.getNom(), c.getPrenom(),
                                        c.getEmail(), c.getTelephone(), c.getNumPermis(),
                                        (long) c.getReservations().size()))
                                .sorted(Comparator.comparing(TopClientDTO::getNombreReservations).reversed())
                                .limit(pageable.getPageSize())
                                .toList();
                    }
                    return null;
                }
        );

        // Services
        contratService = new ContratServiceImpl();
        ReflectionTestUtils.setField(contratService, "contratRepository", contratRepo);
        ReflectionTestUtils.setField(contratService, "contratMapper", new ContratMapper());

        reservationService = new ReservationServiceImpl();
        ReflectionTestUtils.setField(reservationService, "reservationRepository", reservationRepo);
        ReflectionTestUtils.setField(reservationService, "reservationMapper", new ReservationMapper());

        agenceService = new AgenceServiceImpl();
        ReflectionTestUtils.setField(agenceService, "agenceRepository", agenceRepo);
        ReflectionTestUtils.setField(agenceService, "agenceMapper", new AgenceMapper());

        vehiculeService = new VehiculeServiceImpl();
        ReflectionTestUtils.setField(vehiculeService, "vehiculeRepository", vehiculeRepo);
        ReflectionTestUtils.setField(vehiculeService, "vehiculeMapper", new VehiculeMapper());

        clientService = new ClientServiceImpl();
        ReflectionTestUtils.setField(clientService, "clientRepository", clientRepo);
        ReflectionTestUtils.setField(clientService, "clientMapper", new ClientMapper());

        // Controllers + MockMvc
        ContratController contratController = new ContratController();
        ReflectionTestUtils.setField(contratController, "contratService", contratService);
        mockMvcContrat = MockMvcBuilders.standaloneSetup(contratController).setControllerAdvice(new GlobalExceptionHandler()).build();

        ReservationController reservationController = new ReservationController();
        ReflectionTestUtils.setField(reservationController, "reservationService", reservationService);
        mockMvcReservation = MockMvcBuilders.standaloneSetup(reservationController).setControllerAdvice(new GlobalExceptionHandler()).build();

        AgenceController agenceController = new AgenceController();
        ReflectionTestUtils.setField(agenceController, "agenceService", agenceService);
        mockMvcAgence = MockMvcBuilders.standaloneSetup(agenceController).setControllerAdvice(new GlobalExceptionHandler()).build();

        VehiculeController vehiculeController = new VehiculeController();
        ReflectionTestUtils.setField(vehiculeController, "vehiculeService", vehiculeService);
        mockMvcVehicule = MockMvcBuilders.standaloneSetup(vehiculeController).setControllerAdvice(new GlobalExceptionHandler()).build();

        ClientController clientController = new ClientController();
        ReflectionTestUtils.setField(clientController, "clientService", clientService);
        mockMvcClient = MockMvcBuilders.standaloneSetup(clientController).setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    @DisplayName("Validation syntaxique PartTree des 3 requêtes Keyword Spring Data JPA")
    public void testSpringDataKeywordPartTreeValidation() {
        PartTree p1 = new PartTree("findByReservationClientNomAndReservationClientPrenom", Contrat.class);
        assertNotNull(p1);

        PartTree p2 = new PartTree("findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc", Reservation.class);
        assertNotNull(p2);

        PartTree p3 = new PartTree("findDistinctByVehiculesReservationsContratMontantTotalGreaterThan", Agence.class);
        assertNotNull(p3);
    }

    @Test
    @DisplayName("Keyword 1: GET /api/contrats/client")
    public void testKeyword1_ContratsByClientNomAndPrenom() throws Exception {
        mockMvcContrat.perform(get("/api/contrats/client")
                        .param("nom", "Ben Salah")
                        .param("prenom", "Ahmed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idContrat").value(100));
    }

    @Test
    @DisplayName("Keyword 2: GET /api/reservations/search")
    public void testKeyword2_ReservationsByClientAndVehiculeBetweenDates() throws Exception {
        mockMvcReservation.perform(get("/api/reservations/search")
                        .param("idClient", "1")
                        .param("idVehicule", "1")
                        .param("dateDebut", "2026-12-01")
                        .param("dateFin", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idReservation").value(11)) // 2026-12-15 avant 2026-12-05 (DESC)
                .andExpect(jsonPath("$[1].idReservation").value(10));
    }

    @Test
    @DisplayName("Keyword 3: GET /api/agences/contrat-montant-superieur")
    public void testKeyword3_AgencesContratMontantSuperieur() throws Exception {
        mockMvcAgence.perform(get("/api/agences/contrat-montant-superieur")
                        .param("montant", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("AutoLoc Tunis"));
    }

    @Test
    @DisplayName("JPQL 1: GET /api/vehicules/disponibles")
    public void testJpql1_VehiculesDisponibles() throws Exception {
        // Sur 2026-12-02 .. 2026-12-04, v1 est réservé (res1: 12-01..12-05), seul v2 est disponible
        mockMvcVehicule.perform(get("/api/vehicules/disponibles")
                        .param("ville", "Tunis")
                        .param("categorie", "CITADINE")
                        .param("dateDebut", "2026-12-02")
                        .param("dateFin", "2026-12-04"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].immatriculation").value("200-TN-999"));
    }

    @Test
    @DisplayName("JPQL 2: GET /api/agences/chiffre-affaires")
    public void testJpql2_ChiffreAffairesParAgence() throws Exception {
        mockMvcAgence.perform(get("/api/agences/chiffre-affaires"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nomAgence").value("AutoLoc Tunis"))
                .andExpect(jsonPath("$[0].chiffreAffaires").value(1050.0))
                .andExpect(jsonPath("$[1].nomAgence").value("AutoLoc Sousse"))
                .andExpect(jsonPath("$[1].chiffreAffaires").value(0));
    }

    @Test
    @DisplayName("JPQL 3: GET /api/contrats/echeance?heures=48")
    public void testJpql3_ContratsArrivantAEcheance() throws Exception {
        mockMvcContrat.perform(get("/api/contrats/echeance")
                        .param("heures", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idContrat").value(101));
    }

    @Test
    @DisplayName("JPQL 4: GET /api/clients/top5-reservations")
    public void testJpql4_Top5ClientsByReservations() throws Exception {
        mockMvcClient.perform(get("/api/clients/top5-reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nom").value("Ben Salah"))
                .andExpect(jsonPath("$[0].nombreReservations").value(2));
    }
}
