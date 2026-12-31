package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.service.IContratService;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Contrats", description = "API de gestion des contrats de location")
@RestController
@RequestMapping("/api/contrats")
public class ContratController {

    @Autowired
    private IContratService contratService;

    @Operation(summary = "Récupérer tous les contrats", description = "Retourne la liste complète de tous les contrats de location")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès")
    })
    @GetMapping
    public List<ContratDTO> retrieveAllContrats() {
        return contratService.retrieveAllContrats();
    }

    @Operation(summary = "Récupérer un contrat par ID", description = "Retourne les détails d'un contrat en fonction de son identifiant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contrat trouvé avec succès"),
            @ApiResponse(responseCode = "404", description = "Contrat non trouvé")
    })
    @GetMapping("/{id}")
    public ContratDTO retrieveContrat(@PathVariable("id") Long id) {
        return contratService.retrieveContrat(id);
    }

    @Operation(summary = "Ajouter un nouveau contrat", description = "Crée et enregistre un nouveau contrat de location")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Contrat créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données du contrat invalides")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO addContrat(@Valid @RequestBody ContratDTO contratDTO) {
        return contratService.addContrat(contratDTO);
    }

    @Operation(summary = "Mettre à jour un contrat", description = "Met à jour les informations d'un contrat existant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contrat mis à jour avec succès"),
            @ApiResponse(responseCode = "400", description = "Données du contrat invalides"),
            @ApiResponse(responseCode = "404", description = "Contrat non trouvé")
    })
    @PutMapping({ "", "/{id}" })
    public ContratDTO updateContrat(@Valid @RequestBody ContratDTO contratDTO,
            @PathVariable(name = "id", required = false) Long id) {
        if (id != null) {
            contratDTO.setIdContrat(id);
        }
        return contratService.updateContrat(contratDTO);
    }

    @Operation(summary = "Supprimer un contrat", description = "Supprime un contrat selon son identifiant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Contrat supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Contrat non trouvé")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeContrat(@PathVariable("id") Long id) {
        contratService.removeContrat(id);
    }

    @Operation(summary = "Affecter un contrat à une réservation", description = "Crée ou met à jour le contrat associé à une réservation définie par ses dates de début et de fin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contrat affecté à la réservation avec succès"),
            @ApiResponse(responseCode = "404", description = "Réservation non trouvée pour la période spécifiée")
    })
    @PostMapping("/affecterContratAReservation")
    public ContratDTO affecterContratAReservation(
            @RequestParam("dateSignature") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Récupérer les contrats d'un client par nom et prénom", description = "Requête Keyword : retourne tous les contrats associés à un client désigné par son nom et prénom")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès")
    })
    @GetMapping("/client")
    public List<ContratDTO> getContratsByClientNomAndPrenom(
            @RequestParam("nom") String nom,
            @RequestParam("prenom") String prenom) {
        return contratService.getContratsByClientNomAndPrenom(nom, prenom);
    }

    @Operation(summary = "Récupérer les contrats arrivant à échéance sous N heures", description = "Requête JPQL : retourne les contrats valides dont la réservation se termine dans les N prochaines heures")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des contrats à échéance récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètre heures invalide")
    })
    @GetMapping("/echeance")
    public List<ContratDTO> getContratsArrivantAEcheance(
            @RequestParam(value = "heures", defaultValue = "48") int heures) {
        return contratService.getContratsArrivantAEcheance(heures);
    }
}
