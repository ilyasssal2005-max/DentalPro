package ma.dentalPro.service.impl;

import java.time.LocalDate;
import java.util.Set;
import ma.dentalPro.domain.DossierMedical;
import ma.dentalPro.domain.Role;
import ma.dentalPro.repository.api.DossierMedicalRepo;
import ma.dentalPro.repository.api.PatientRepo;
import ma.dentalPro.repository.api.UtilisateurRepo;
import ma.dentalPro.service.api.DossierService;

public class DossierServiceImpl implements DossierService {

    private static final Set<String> GROUPES_SANGUINS =
            Set.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    private final DossierMedicalRepo dossierRepo;
    private final PatientRepo patientRepo;
    private final UtilisateurRepo utilisateurRepo;

    public DossierServiceImpl(DossierMedicalRepo dossierRepo, PatientRepo patientRepo,
                              UtilisateurRepo utilisateurRepo) {
        this.dossierRepo = dossierRepo;
        this.patientRepo = patientRepo;
        this.utilisateurRepo = utilisateurRepo;
    }

    @Override
    public DossierMedical dossierDuPatient(Long patientId) {
        if (patientId == null || patientRepo.findById(patientId) == null) {
            throw new IllegalArgumentException("Patient introuvable");
        }
        var dossier = dossierRepo.findByPatientId(patientId);
        if (dossier != null) {
            return dossier;
        }
        // Pas encore de dossier : on le crée
        return dossierRepo.save(DossierMedical.builder()
                .patientId(patientId)
                .dateCreation(LocalDate.now())
                .build());
    }

    @Override
    public DossierMedical mettreAJour(DossierMedical dossier) {
        if (dossier == null || dossier.getIdDossier() == null) {
            throw new IllegalArgumentException("Dossier invalide");
        }
        var existant = dossierRepo.findById(dossier.getIdDossier());
        if (existant == null) {
            throw new IllegalArgumentException("Dossier introuvable");
        }

        // Groupe sanguin : vide autorisé, sinon une valeur de la liste
        String groupe = dossier.getGroupeSanguin() == null || dossier.getGroupeSanguin().isBlank()
                ? null
                : dossier.getGroupeSanguin().trim().toUpperCase();
        if (groupe != null && !GROUPES_SANGUINS.contains(groupe)) {
            throw new IllegalArgumentException(
                    "Groupe sanguin invalide (valeurs : A+, A-, B+, B-, AB+, AB-, O+, O-)");
        }

        // Médecin traitant : facultatif, mais il doit exister et être médecin
        if (dossier.getMedecinTraitantId() != null) {
            var medecin = utilisateurRepo.findById(dossier.getMedecinTraitantId());
            if (medecin == null) {
                throw new IllegalArgumentException("Médecin traitant introuvable");
            }
            if (medecin.getRole() != Role.MEDECIN) {
                throw new IllegalArgumentException("Le médecin traitant doit avoir le profil Médecin");
            }
        }

        // Le patient et la date de création ne changent jamais
        dossier.setGroupeSanguin(groupe);
        dossier.setPatientId(existant.getPatientId());
        dossier.setDateCreation(existant.getDateCreation());

        dossierRepo.update(dossier);
        return dossierRepo.findById(dossier.getIdDossier());
    }
}