package ma.dentalPro.service.api;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import ma.dentalPro.domain.Rdv;

public interface DashboardService {

    // Les chiffres de l'écran d'accueil pour un jour donné
    Synthese synthese(LocalDate jour);

    // Les jours du mois qui ont au moins un rendez-vous non annulé (mini-calendrier)
    Set<LocalDate> joursAvecRdv(YearMonth mois);

    record Synthese(
            List<Rdv> rdvsDuJour,        // tous les rendez-vous du jour, annulés compris
            int rdvDuJour,               // ceux qui ne sont pas annulés
            int aConfirmer,              // en attente et pas encore passés, sur 7 jours à partir de « jour »
            Rdv prochainRdv,             // le prochain rendez-vous du jour (ou null)
            int inscriptionsEnAttente,   // demandes de compte à valider (pour l'administrateur)
            int aConfirmerCeJour,        // alerte : en attente ce jour, pas encore passés
            int enAttentePasses          // alerte : restés en attente ce jour, heure dépassée
    ) {}
}