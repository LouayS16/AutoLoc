package tn.esprit.autoloc.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class AgenceChiffreAffairesDTO {

    private Long idAgence;
    private String nomAgence;
    private String ville;
    private BigDecimal chiffreAffaires;
    private Long nombreContrats;

    public AgenceChiffreAffairesDTO(Long idAgence, String nomAgence, String ville, BigDecimal chiffreAffaires, Long nombreContrats) {
        this.idAgence = idAgence;
        this.nomAgence = nomAgence;
        this.ville = ville;
        this.chiffreAffaires = chiffreAffaires != null ? chiffreAffaires : BigDecimal.ZERO;
        this.nombreContrats = nombreContrats != null ? nombreContrats : 0L;
    }
}
