package ma.dentalPro.service.impl;

import java.util.List;
import ma.dentalPro.domain.Antecedent;
import ma.dentalPro.domain.CategorieAntecedent;
import ma.dentalPro.repository.api.AntecedentRepo;
import ma.dentalPro.repository.api.PatientRepo;
import ma.dentalPro.service.api.AntecedentService;

public class AntecedentServiceImpl implements AntecedentService {

    private static final int LONGUEUR_MAX = 150;

    private final AntecedentRepo antecedentRepo;
    private final PatientRepo patientRepo;

    public AntecedentServiceImpl(AntecedentRepo antecedentRepo, PatientRepo patientRepo) {
        this.antecedentRepo = antecedentRepo;
        this.patientRepo = patientRepo;
    }

    @Override
    public List<Antecedent> lister(Long patientId) {
        return antecedentRepo.findByPatientId(patientId);
    }

    @Override
    public Antecedent ajouter(Long patientId, CategorieAntecedent categorie, String type) {
        if (patientId == null || patientRepo.findById(patientId) == null) {
            throw new IllegalArgumentException("Patient introuvable");
        }
        if (categorie == null) {
            throw new IllegalArgumentException("Choisissez une catégorie (allergie, pathologie ou intervention)");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Le libellé de l'antécédent est obligatoire");
        }
        String libelle = type.trim();
        if (libelle.length() > LONGUEUR_MAX) {
            throw new IllegalArgumentException(
                    "Le libellé est trop long (" + LONGUEUR_MAX + " caractères maximum)");
        }

        // Pas de doublon : même catégorie et même libellé (majuscules ignorées) pour ce patient
        boolean existeDeja = antecedentRepo.findByPatientId(patientId).stream()
                .anyMatch(a -> a.getCategorie() == categorie && a.getType().equalsIgnoreCase(libelle));
        if (existeDeja) {
            throw new IllegalArgumentException("Cet antécédent existe déjà pour ce patient");
        }

        return antecedentRepo.save(Antecedent.builder()
                .patientId(patientId)
                .categorie(categorie)
                .type(libelle)
                .build());
    }

    @Override
    public void supprimer(Long idAntecedent) {
        if (idAntecedent == null || antecedentRepo.findById(idAntecedent) == null) {
            throw new IllegalArgumentException("Antécédent introuvable");
        }
        antecedentRepo.deleteById(idAntecedent);
    }
}