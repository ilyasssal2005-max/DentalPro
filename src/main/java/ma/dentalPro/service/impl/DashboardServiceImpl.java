package ma.dentalPro.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import ma.dentalPro.domain.Rdv;
import ma.dentalPro.domain.StatutRdv;
import ma.dentalPro.service.api.DashboardService;
import ma.dentalPro.service.api.RdvService;
import ma.dentalPro.service.api.UtilisateurService;

public class DashboardServiceImpl implements DashboardService {

    private final RdvService rdvService;
    private final UtilisateurService utilisateurService;

    public DashboardServiceImpl(RdvService rdvService, UtilisateurService utilisateurService) {
        this.rdvService = rdvService;
        this.utilisateurService = utilisateurService;
    }

    @Override
    public Set<LocalDate> joursAvecRdv(YearMonth mois) {
        return rdvService.listerEntre(mois.atDay(1), mois.atEndOfMonth()).stream()
                .filter(r -> r.getStatut() != StatutRdv.ANNULE)
                .map(r -> r.getDateHeure().toLocalDate())
                .collect(Collectors.toSet());
    }

    @Override
    public Synthese synthese(LocalDate jour) {
        if (jour == null) {
            throw new IllegalArgumentException("Le jour est obligatoire");
        }

        List<Rdv> duJour = rdvService.lister(jour);
        List<Rdv> nonAnnules = duJour.stream()
                .filter(r -> r.getStatut() != StatutRdv.ANNULE)
                .toList();

        int aConfirmer = (int) rdvService.listerEntre(jour, jour.plusDays(6)).stream()
                .filter(r -> r.getStatut() == StatutRdv.EN_ATTENTE)
                .count();

        // La liste est déjà triée par heure : le premier rendez-vous qui n'est pas passé est le prochain
        LocalDateTime maintenant = LocalDateTime.now();
        Rdv prochain = nonAnnules.stream()
                .filter(r -> !r.getDateHeure().isBefore(maintenant))
                .findFirst()
                .orElse(null);

        int inscriptions = utilisateurService.listerEnAttente().size();

        return new Synthese(duJour, nonAnnules.size(), aConfirmer, prochain, inscriptions);
    }
}