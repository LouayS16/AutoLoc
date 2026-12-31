package tn.esprit.autoloc.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class TopClientDTO {

    private Long idClient;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String numPermis;
    private Long nombreReservations;

    public TopClientDTO(Long idClient, String nom, String prenom, String email, String telephone, String numPermis, Long nombreReservations) {
        this.idClient = idClient;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.numPermis = numPermis;
        this.nombreReservations = nombreReservations != null ? nombreReservations : 0L;
    }
}
