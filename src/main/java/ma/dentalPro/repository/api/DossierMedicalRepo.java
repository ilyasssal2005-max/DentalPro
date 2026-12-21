package ma.dentalPro.repository.api;

import ma.dentalPro.domain.DossierMedical;

public interface DossierMedicalRepo extends CrudRepo<DossierMedical, Long> {
    DossierMedical findByPatientId(Long patientId);
}