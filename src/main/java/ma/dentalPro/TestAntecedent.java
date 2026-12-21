package ma.dentalPro;

import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.CategorieAntecedent;
import ma.dentalPro.domain.Patient;
import ma.dentalPro.repository.api.AntecedentRepo;
import ma.dentalPro.service.api.AntecedentService;
import ma.dentalPro.service.api.PatientService;

public class TestAntecedent {

    public static void main(String[] args) {
        var ctx = ApplicationContext.getInstance();
        var patients = ctx.getBean(PatientService.class);
        var service = ctx.getBean(AntecedentService.class);
        var repo = ctx.getBean(AntecedentRepo.class);

        Long idPatient = null;
        try {
            var p = patients.save(Patient.builder().nom("Test").prenom("Antecedents").build());
            final Long id = p.getIdPatient();
            idPatient = id;

            var a1 = service.ajouter(id, CategorieAntecedent.ALLERGIE, "Pénicilline");
            service.ajouter(id, CategorieAntecedent.PATHOLOGIE, "Diabète de type 2");
            service.ajouter(id, CategorieAntecedent.INTERVENTION, "  Extraction dent 48 en 2022  ");
            System.out.println("1. Trois antécédents ajoutés : " + service.lister(id).size());

            service.lister(id).forEach(a ->
                    System.out.println("   - [" + a.getCategorie() + "] " + a.getType()));

            doitEtreRefuse("2. Doublon (casse différente)", () ->
                    service.ajouter(id, CategorieAntecedent.ALLERGIE, "pénicilline"));
            doitEtreRefuse("3. Libellé vide", () ->
                    service.ajouter(id, CategorieAntecedent.ALLERGIE, "   "));
            doitEtreRefuse("4. Catégorie manquante", () ->
                    service.ajouter(id, null, "Asthme"));
            doitEtreRefuse("5. Patient inexistant", () ->
                    service.ajouter(999999L, CategorieAntecedent.ALLERGIE, "Latex"));
            doitEtreRefuse("6. Libellé trop long", () ->
                    service.ajouter(id, CategorieAntecedent.PATHOLOGIE, "x".repeat(151)));

            service.supprimer(a1.getIdAntecedent());
            System.out.println("7. Après suppression de l'allergie : " + service.lister(id).size() + " antécédent(s)");

            doitEtreRefuse("8. Suppression d'un antécédent inexistant", () -> service.supprimer(999999L));

        } catch (Exception e) {
            System.out.println("ERREUR : " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (idPatient != null) {
                patients.deleteById(idPatient);
                System.out.println("9. Patient supprimé. Antécédents restants en base : "
                        + repo.findByPatientId(idPatient).size());
            }
        }
    }

    private static void doitEtreRefuse(String test, Runnable action) {
        try {
            action.run();
            System.out.println(test + " -> PROBLEME : accepté");
        } catch (IllegalArgumentException e) {
            System.out.println(test + " -> refusé (normal) : " + e.getMessage());
        }
    }
}