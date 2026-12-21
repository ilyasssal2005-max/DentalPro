package ma.dentalPro.service.api;

import ma.dentalPro.domain.DossierMedical;

public interface DossierService {

    // Renvoie le dossier du patient, et le crée s'il n'existe pas encore
    DossierMedical dossierDuPatient(Long patientId);

    // Met à jour le groupe sanguin, les observations et le médecin traitant
    DossierMedical mettreAJour(DossierMedical dossier);
}