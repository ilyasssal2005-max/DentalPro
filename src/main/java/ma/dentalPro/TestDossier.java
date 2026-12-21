package ma.dentalPro;

import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.Patient;
import ma.dentalPro.repository.api.DossierMedicalRepo;
import ma.dentalPro.repository.api.UtilisateurRepo;
import ma.dentalPro.service.api.DossierService;
import ma.dentalPro.service.api.PatientService;

public class TestDossier {

    public static void main(String[] args) {
        var ctx = ApplicationContext.getInstance();
        var patients = ctx.getBean(PatientService.class);
        var dossiers = ctx.getBean(DossierService.class);
        var dossierRepo = ctx.getBean(DossierMedicalRepo.class);
        var utilisateurs = ctx.getBean(UtilisateurRepo.class);

        Long idPatient = null;
        try {
            var p = patients.save(Patient.builder().nom("Test").prenom("Dossier").build());
            final Long id = p.getIdPatient();
            idPatient = id;

            var d1 = dossiers.dossierDuPatient(id);
            System.out.println("1. Dossier créé automatiquement : id=" + d1.getIdDossier()
                    + ", date=" + d1.getDateCreation());

            var d2 = dossiers.dossierDuPatient(id);
            System.out.println("2. Deuxième appel : même dossier ? "
                    + d1.getIdDossier().equals(d2.getIdDossier()));

            d1.setGroupeSanguin("a+");
            d1.setObservationsGenerales("Allergie à la pénicilline");
            var maj = dossiers.mettreAJour(d1);
            System.out.println("3. Mis à jour : groupe=" + maj.getGroupeSanguin()
                    + ", observations=" + maj.getObservationsGenerales());

            doitEtreRefuse("4. Groupe sanguin Z+", () -> {
                var d = dossiers.dossierDuPatient(id);
                d.setGroupeSanguin("Z+");
                dossiers.mettreAJour(d);
            });

            var karim = utilisateurs.findByLogin("karim");
            var sara = utilisateurs.findByLogin("sara");
            if (karim == null || sara == null) {
                System.out.println("(Lance d'abord App une fois pour créer les comptes karim et sara)");
            } else {
                var d = dossiers.dossierDuPatient(id);
                d.setMedecinTraitantId(karim.getIdUtilisateur());
                System.out.println("5. Médecin traitant = karim, id enregistré : "
                        + dossiers.mettreAJour(d).getMedecinTraitantId());

                doitEtreRefuse("6. Secrétaire comme médecin traitant", () -> {
                    var x = dossiers.dossierDuPatient(id);
                    x.setMedecinTraitantId(sara.getIdUtilisateur());
                    dossiers.mettreAJour(x);
                });
            }

            doitEtreRefuse("7. Médecin inexistant", () -> {
                var x = dossiers.dossierDuPatient(id);
                x.setMedecinTraitantId(999999L);
                dossiers.mettreAJour(x);
            });

            doitEtreRefuse("8. Patient inexistant", () -> dossiers.dossierDuPatient(999999L));

        } catch (Exception e) {
            System.out.println("ERREUR : " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Nettoyage : en supprimant le patient, son dossier disparaît aussi
            if (idPatient != null) {
                patients.deleteById(idPatient);
                System.out.println("9. Patient supprimé. Son dossier existe encore ? "
                        + (dossierRepo.findByPatientId(idPatient) != null));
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