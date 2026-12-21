package ma.dentalPro.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor
@NoArgsConstructor @Builder
public class Antecedent {
    private Long idAntecedent;
    private Long patientId;
    private CategorieAntecedent categorie;
    private String type;
}