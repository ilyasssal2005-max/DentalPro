package ma.dentalPro.domain;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor
@NoArgsConstructor @Builder
public class DossierMedical {
    private Long idDossier;
    private Long patientId;            // le patient à qui appartient ce dossier
    private Long medecinTraitantId;    // peut rester vide (null)
    private LocalDate dateCreation;
    private String groupeSanguin;
    private String observationsGenerales;
}