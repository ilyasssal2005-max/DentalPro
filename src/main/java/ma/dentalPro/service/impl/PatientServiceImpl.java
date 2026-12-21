package ma.dentalPro.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.dentalPro.domain.Patient;
import ma.dentalPro.repository.api.PatientRepo;
import ma.dentalPro.service.api.PatientService;
import java.sql.SQLIntegrityConstraintViolationException;
import ma.dentalPro.shared.RepositoryException;

@Data @AllArgsConstructor
public class PatientServiceImpl implements PatientService {
    // Couplage faible avec repository
    private final PatientRepo repo;

    @Override
    public List<Patient> getPatientsSortedByName() {
        return repo.findAll()
                .stream()
                .sorted()
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public Patient save(Patient patient) {
        valider(patient);
        return repo.save(patient);
    }

    @Override
    public boolean update(Patient patient) {
        valider(patient);
        return repo.update(patient);
    }

    @Override
    public boolean delete(Patient patient) {
        return patient != null && deleteById(patient.getIdPatient());
    }

    @Override
    public boolean deleteById(Long idPatient) {
        try {
            return repo.deleteById(idPatient);
        } catch (RepositoryException e) {
            // MySQL refuse : le dossier du patient contient des consultations
            if (e.getCause() instanceof SQLIntegrityConstraintViolationException) {
                throw new IllegalStateException(
                        "Ce patient ne peut pas être supprimé : son dossier contient des consultations ou des certificats");
            }
            throw e;
        }
    }

    @Override
    public List<Patient> findByNomLike(String nom) {
        return repo.findByNomLike(nom);
    }

    // ---------- Règles de gestion ----------

    private void valider(Patient p) {
        if (p == null) {
            throw new IllegalArgumentException("Le patient ne peut pas être null");
        }
        if (estVide(p.getNom()) || estVide(p.getPrenom())) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires");
        }
        p.setNom(p.getNom().trim());
        p.setPrenom(p.getPrenom().trim());

        if (!estVide(p.getEmail())
                && !p.getEmail().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Adresse e-mail invalide");
        }
        if (!estVide(p.getTelephone())
                && !p.getTelephone().trim().matches("^[0-9+ ]{8,15}$")) {
            throw new IllegalArgumentException("Numéro de téléphone invalide");
        }
        if (p.getDateNaissance() != null && p.getDateNaissance().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date de naissance ne peut pas être dans le futur");
        }
    }

    private boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }
}