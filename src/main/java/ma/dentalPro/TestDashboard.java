package ma.dentalPro;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Objects;
import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.Patient;
import ma.dentalPro.service.api.DashboardService;
import ma.dentalPro.service.api.PatientService;
import ma.dentalPro.service.api.RdvService;
import ma.dentalPro.service.api.UtilisateurService;
import ma.dentalPro.service.impl.DashboardServiceImpl;

public class TestDashboard {

    private static int echecs = 0;

    public static void main(String[] args) {
        var ctx = ApplicationContext.getInstance();
        var patients = ctx.getBean(PatientService.class);
        var rdvs = ctx.getBean(RdvService.class);
        var utilisateurs = ctx.getBean(UtilisateurService.class);

        // Un mois lointain, pour ne pas mélanger avec les vrais rendez-vous
        LocalDate jour = LocalDate.now().plusYears(1).withDayOfMonth(10);
        LocalDate jourAnnule = jour.plusDays(1);

        Long idPatient = null;
        try {
            var p = patients.save(Patient.builder().nom("Test").prenom("Accueil").build());
            idPatient = p.getIdPatient();

            var r1 = rdvs.planifier(idPatient, jour.atTime(9, 0), 30, "Détartrage");
            rdvs.planifier(idPatient, jour.atTime(9, 30), 30, "Contrôle");
            var r3 = rdvs.planifier(idPatient, jour.atTime(10, 0), 30, "Extraction");
            var r4 = rdvs.planifier(idPatient, jourAnnule.atTime(9, 0), 30, "Annulé");
            rdvs.confirmer(r1.getIdRdv());   // 09:00 confirmé
            rdvs.annuler(r3.getIdRdv());     // 10:00 annulé ; 09:30 reste en attente
            rdvs.annuler(r4.getIdRdv());     // le lendemain n'a qu'un rendez-vous annulé

            // À 08:00 : rien n'est encore passé
            var matin = service(rdvs, utilisateurs, jour, LocalTime.of(8, 0)).synthese(jour);
            verifier("Rendez-vous listés (annulés compris)", matin.rdvsDuJour().size(), 3);
            verifier("Rendez-vous du jour (sans les annulés)", matin.rdvDuJour(), 2);
            verifier("À confirmer sur 7 jours", matin.aConfirmer(), 1);
            verifier("Prochain rendez-vous", heure(matin), LocalTime.of(9, 0));
            verifier("Alerte : à confirmer ce jour", matin.aConfirmerCeJour(), 1);
            verifier("Alerte : passés en attente", matin.enAttentePasses(), 0);
            verifier("Demandes d'inscription", matin.inscriptionsEnAttente(),
                    utilisateurs.listerEnAttente().size());

            // À 09:30 pile : le rendez-vous de 09:30 n'est pas encore passé
            var pile = service(rdvs, utilisateurs, jour, LocalTime.of(9, 30)).synthese(jour);
            verifier("À l'heure exacte : à confirmer", pile.aConfirmerCeJour(), 1);
            verifier("À l'heure exacte : prochain", heure(pile), LocalTime.of(9, 30));

            // À 09:45 : le rendez-vous de 09:30 est passé et toujours en attente
            var dashboard = service(rdvs, utilisateurs, jour, LocalTime.of(9, 45));
            var apres = dashboard.synthese(jour);
            verifier("Après l'heure : à confirmer sur 7 jours", apres.aConfirmer(), 0);
            verifier("Après l'heure : à confirmer ce jour", apres.aConfirmerCeJour(), 0);
            verifier("Après l'heure : passés en attente", apres.enAttentePasses(), 1);
            verifier("Après l'heure : prochain", heure(apres), null);

            var jours = dashboard.joursAvecRdv(YearMonth.from(jour));
            verifier("Calendrier : jour avec rendez-vous", jours.contains(jour), true);
            verifier("Calendrier : jour seulement annulé", jours.contains(jourAnnule), false);

            var vide = dashboard.synthese(jour.plusDays(10));
            verifier("Jour sans rendez-vous", vide.rdvDuJour(), 0);
            verifier("Jour sans rendez-vous : prochain", heure(vide), null);

        } catch (Exception e) {
            echecs++;
            System.out.println("ERREUR : " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (idPatient != null) {
                patients.deleteById(idPatient);
                verifier("Nettoyage : rendez-vous restants", rdvs.lister(jour).size(), 0);
            }
        }

        System.out.println(echecs == 0 ? "TOUS LES TESTS SONT PASSÉS" : echecs + " TEST(S) EN ÉCHEC");
    }

    // Un tableau de bord qui croit qu'il est « heure », le jour testé
    private static DashboardService service(RdvService rdvs, UtilisateurService utilisateurs,
                                            LocalDate jour, LocalTime heure) {
        ZoneId zone = ZoneId.systemDefault();
        Clock horloge = Clock.fixed(jour.atTime(heure).atZone(zone).toInstant(), zone);
        return new DashboardServiceImpl(rdvs, utilisateurs, horloge);
    }

    private static LocalTime heure(DashboardService.Synthese s) {
        return s.prochainRdv() == null ? null : s.prochainRdv().getDateHeure().toLocalTime();
    }

    private static void verifier(String nom, Object obtenu, Object attendu) {
        boolean ok = Objects.equals(obtenu, attendu);
        if (!ok) {
            echecs++;
        }
        System.out.println((ok ? "OK    " : "ECHEC ") + nom + " : " + obtenu + " (attendu : " + attendu + ")");
    }
}
