package ma.dentalPro.service.api;

import java.util.List;
import ma.dentalPro.domain.Antecedent;
import ma.dentalPro.domain.CategorieAntecedent;

public interface AntecedentService {
    List<Antecedent> lister(Long patientId);
    Antecedent ajouter(Long patientId, CategorieAntecedent categorie, String type);
    void supprimer(Long idAntecedent);
}