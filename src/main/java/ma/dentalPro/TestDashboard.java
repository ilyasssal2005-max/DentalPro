package ma.dentalPro;

import java.time.LocalDate;
import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.Patient;
import ma.dentalPro.service.api.DashboardService;
import ma.dentalPro.service.api.PatientService;
import ma.dentalPro.service.api.RdvService;

public class TestDashboard {

    public static void main(String[] args) {
        var ctx = ApplicationContext.getInstance();
        var patients = ctx.getBean(PatientService.class);
        var rdvs = ctx.getBean(RdvService.class);
        var dashboard = ctx.getBean(DashboardService.class);

        // Un jour lointain : la base de ce jour-là est vide, les chiffres sont prévisibles
        LocalDate jour = LocalDate.now().plusYears(1);

        Long idPatient = null;
        try {
            var p = patients.save(Patient.builder().nom("Test").prenom("Accueil").build());
            idPatient = p.getIdPatient();

            var r1 = rdvs.planifier(idPatient, jour.atTime(9, 0), 30, "Détartrage");
            rdvs.planifier(idPatient, jour.atTime(9, 30), 30, "Contrôle");
            var r3 = rdvs.planifier(idPatient, jour.atTime(10, 0), 30, "Extraction");
            rdvs.confirmer(r1.getIdRdv());   // 09:00 confirmé
            rdvs.annuler(r3.getIdRdv());     // 10:00 annulé ; 09:30 reste en attente

            var s = dashboard.synthese(jour);
            System.out.println("1. Rendez-vous listés ce jour (annulés compris) : " + s.rdvsDuJour().size() + "   (attendu : 3)");
            System.out.println("2. Rendez-vous du jour (sans les annulés)       : " + s.rdvDuJour() + "   (attendu : 2)");
            System.out.println("3. À confirmer sur 7 jours                      : " + s.aConfirmer() + "   (attendu : 1)");
            System.out.println("4. Prochain rendez-vous                         : "
                    + (s.prochainRdv() == null ? "aucun" : s.prochainRdv().getDateHeure().toLocalTime()) + "   (attendu : 09:00)");
            System.out.println("5. Demandes d'inscription en attente            : " + s.inscriptionsEnAttente());

            var vide = dashboard.synthese(jour.plusDays(30));
            System.out.println("6. Un jour sans rendez-vous : " + vide.rdvDuJour() + " rendez-vous, "
                    + vide.aConfirmer() + " à confirmer, prochain = "
                    + (vide.prochainRdv() == null ? "aucun" : "?") + "   (attendu : 0, 0, aucun)");

        } catch (Exception e) {
            System.out.println("ERREUR : " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (idPatient != null) {
                patients.deleteById(idPatient);
                System.out.println("7. Patient supprimé. Rendez-vous restants ce jour-là : " + rdvs.lister(jour).size());
            }
        }
    }
}