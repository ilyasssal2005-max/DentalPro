package ma.dentalPro.repository.api;

import java.util.List;
import ma.dentalPro.domain.Antecedent;

public interface AntecedentRepo extends CrudRepo<Antecedent, Long> {
    List<Antecedent> findByPatientId(Long patientId);
}