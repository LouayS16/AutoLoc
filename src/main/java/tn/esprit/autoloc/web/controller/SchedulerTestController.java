package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.service.ContratSchedulerService;
import tn.esprit.autoloc.service.VehiculeSchedulerService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "Schedulers Test", description = "Endpoints de test et de démonstration des tâches planifiées")
@RestController
@RequestMapping("/api/schedulers")
public class SchedulerTestController {

    @Autowired
    private ContratSchedulerService contratSchedulerService;

    @Autowired
    private VehiculeSchedulerService vehiculeSchedulerService;

    @Autowired
    private ContratMapper contratMapper;

    @Operation(summary = "Tester manuellement le scheduler des contrats à échéance sous 48h")
    @GetMapping("/test-contrats-48h")
    public ResponseEntity<Map<String, Object>> testContratsSous48h() {
        List<Contrat> contrats = contratSchedulerService.identifierContratsSous48Heures();
        List<ContratDTO> dtos = contrats.stream()
                .map(contratMapper::toDto)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Exécution du ContratSchedulerService effectuée avec succès");
        response.put("cronConfigure", "0 0 7 * * MON-FRI (Chaque jour de la semaine à 7h)");
        response.put("nombreContratsIdentifies", contrats.size());
        response.put("contrats", dtos);

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Tester manuellement le scheduler de libération des véhicules et clôture des locations")
    @PostMapping("/test-liberation-vehicules")
    public ResponseEntity<Map<String, Object>> testLiberationVehicules() {
        int clotures = vehiculeSchedulerService.libererVehiculesEtCloturerLocations();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Exécution du VehiculeSchedulerService effectuée avec succès");
        response.put("cronConfigure", "0 0 1 * * * (Chaque jour à 1h du matin)");
        response.put("nombreLocationsCloturees", clotures);
        response.put("statutVehiculeApplique", "DISPONIBLE");
        response.put("statutReservationApplique", "TERMINEE");

        return ResponseEntity.ok(response);
    }
}
