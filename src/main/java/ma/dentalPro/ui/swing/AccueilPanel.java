package ma.dentalPro.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.Patient;
import ma.dentalPro.domain.Rdv;
import ma.dentalPro.domain.Role;
import ma.dentalPro.domain.StatutRdv;
import ma.dentalPro.domain.Utilisateur;
import ma.dentalPro.service.api.DashboardService;
import ma.dentalPro.service.api.PatientService;

public class AccueilPanel extends JPanel {


    private static final DateTimeFormatter FORMAT_JOUR =
            DateTimeFormatter.ofPattern("EEEE d MMMM uuuu", Locale.FRENCH);
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMAT_COURT =
            DateTimeFormatter.ofPattern("d MMMM", Locale.FRENCH);

    private final DashboardService dashboard =
            ApplicationContext.getInstance().getBean(DashboardService.class);
    private final PatientService patientService =
            ApplicationContext.getInstance().getBean(PatientService.class);

    private final Utilisateur utilisateur;
    private final Consumer<JPanel> navigation;

    private final LocalDate aujourdhui = LocalDate.now();
    private LocalDate jourChoisi = aujourdhui;              // jour affiché dans la liste
    private final Map<Long, String> noms = new HashMap<>();  // id patient -> « Prénom Nom »
    private final JPanel zoneListe = new JPanel(new BorderLayout());

    public AccueilPanel(Utilisateur utilisateur, Consumer<JPanel> navigation) {
        this.utilisateur = utilisateur;
        this.navigation = navigation;

        setLayout(new BorderLayout(0, 16));
        setBackground(Couleurs.FOND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        zoneListe.setOpaque(false);
        charger();
    }

    // Construit (ou reconstruit) tout l'écran à partir de la base
    private void charger() {
        removeAll();
        add(creerEntete(aujourdhui), BorderLayout.NORTH);

        try {
            var synthese = dashboard.synthese(aujourdhui);
            JPanel contenu = new JPanel();
            contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
            contenu.setOpaque(false);

            if (utilisateur.getRole() == Role.ADMIN) {
                contenu.add(creerCartesAdmin(synthese));
            } else {
                noms.clear();
                for (Patient p : patientService.getPatientsSortedByName()) {
                    noms.put(p.getIdPatient(), p.getPrenom() + " " + p.getNom());
                }
                contenu.add(creerCartes(synthese));
                contenu.add(Box.createVerticalStrut(12));
                JPanel alertes = creerAlertes(synthese);
                if (alertes != null) {
                    contenu.add(alertes);
                    contenu.add(Box.createVerticalStrut(12));
                }
                contenu.add(creerZoneDuJour());
            }

            JPanel enveloppe = new JPanel(new BorderLayout());
            enveloppe.setOpaque(false);
            enveloppe.add(contenu, BorderLayout.NORTH);
            JScrollPane defilement = new JScrollPane(enveloppe);
            defilement.setBorder(null);
            defilement.setOpaque(false);
            defilement.getViewport().setOpaque(false);
            defilement.getVerticalScrollBar().setUnitIncrement(16);
            add(defilement, BorderLayout.CENTER);
        } catch (RuntimeException e) {
            JLabel erreur = new JLabel("Erreur technique : " + e.getMessage());
            erreur.setForeground(Couleurs.TEXTE_ERREUR);
            add(erreur, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    // ---------- Construction ----------

    private JPanel creerEntete(LocalDate jour) {
        String bonjour = utilisateur.getRole() == Role.MEDECIN
                ? "Bonjour, Dr " + utilisateur.getNom()
                : "Bonjour, " + utilisateur.getPrenom();
        String date = jour.format(FORMAT_JOUR);

        JPanel entete = new JPanel(new BorderLayout(0, 4));
        entete.setOpaque(false);
        JLabel titre = new JLabel(bonjour);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 28f));
        titre.setForeground(Couleurs.TEXTE);
        JLabel sousTitre = new JLabel(date.substring(0, 1).toUpperCase() + date.substring(1));
        sousTitre.setForeground(Couleurs.TEXTE2);
        entete.add(titre, BorderLayout.NORTH);
        entete.add(sousTitre, BorderLayout.SOUTH);

        // Seule la secrétaire gère l'agenda (même règle que l'écran Agenda)
        if (utilisateur.getRole() == Role.SECRETAIRE) {
            JButton nouveau = bouton("Nouveau rendez-vous", Couleurs.TURQUOISE);
            nouveau.addActionListener(e -> nouveauRendezVous());
            JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            droite.setOpaque(false);
            droite.add(nouveau);
            entete.add(droite, BorderLayout.EAST);
        }
        return entete;
    }

    // Médecin et secrétaire : trois indicateurs
    private JPanel creerCartes(DashboardService.Synthese s) {
        String prochain = "Aucun";
        String detail = "Pas d'autre rendez-vous aujourd'hui";
        if (s.prochainRdv() != null) {
            Rdv r = s.prochainRdv();
            prochain = r.getDateHeure().format(HEURE);
            detail = noms.getOrDefault(r.getPatientId(), "?");
        }

        JPanel grille = new JPanel(new GridLayout(1, 3, 12, 0));
        grille.setOpaque(false);
        grille.add(carteIndicateur("Rendez-vous du jour", String.valueOf(s.rdvDuJour()), "Hors rendez-vous annulés"));
        grille.add(carteIndicateur("À confirmer", String.valueOf(s.aConfirmer()), "Sur les 7 prochains jours"));
        grille.add(carteIndicateur("Prochain patient", prochain, detail));
        return grille;
    }

    // Administrateur : demandes d'inscription
    private JPanel creerCartesAdmin(DashboardService.Synthese s) {
        JPanel grille = new JPanel(new GridLayout(1, 2, 12, 0));
        grille.setOpaque(false);
        grille.add(carteIndicateur("Demandes d'inscription", String.valueOf(s.inscriptionsEnAttente()),
                s.inscriptionsEnAttente() == 0 ? "Aucune demande à valider" : "À valider dans Administration"));

        JButton ouvrir = bouton("Ouvrir l'administration", Couleurs.TURQUOISE);
        ouvrir.addActionListener(e -> navigation.accept(new AdministrationPanel()));
        JPanel action = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        action.setOpaque(false);
        action.add(ouvrir);
        grille.add(carte("Accès rapide", action));
        return grille;
    }

    // Pastilles d'alerte ; null s'il n'y a rien à signaler
    private JPanel creerAlertes(DashboardService.Synthese s) {
        long aConfirmerAujourdhui = s.rdvsDuJour().stream()
                .filter(r -> r.getStatut() == StatutRdv.EN_ATTENTE)
                .filter(r -> !r.getDateHeure().isBefore(LocalDateTime.now()))
                .count();
        long nonConfirmesPasses = s.rdvsDuJour().stream()
                .filter(r -> r.getStatut() == StatutRdv.EN_ATTENTE)
                .filter(r -> r.getDateHeure().isBefore(LocalDateTime.now()))
                .count();

        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        ligne.setOpaque(false);
        if (aConfirmerAujourdhui > 0) {
            ligne.add(new BadgePanel(aConfirmerAujourdhui + " rendez-vous à confirmer aujourd'hui",
                    Couleurs.MENTHE, Couleurs.ATTENTE, null));
        }
        if (nonConfirmesPasses > 0) {
            ligne.add(new BadgePanel(nonConfirmesPasses + " rendez-vous passé(s) resté(s) en attente",
                    Couleurs.MENTHE, Couleurs.TEXTE_ERREUR, null));
        }
        return ligne.getComponentCount() == 0 ? null : ligne;
    }

    // La liste du jour choisi à gauche, le mini-calendrier à droite
    private JPanel creerZoneDuJour() {
        MiniCalendrierPanel calendrier = new MiniCalendrierPanel(
                jourChoisi, dashboard::joursAvecRdv, this::choisirJour);
        JPanel droite = new JPanel(new BorderLayout());
        droite.setOpaque(false);
        droite.add(carte("Calendrier", calendrier), BorderLayout.NORTH);

        remplirListe();

        JPanel zone = new JPanel(new BorderLayout(12, 0));
        zone.setOpaque(false);
        zone.add(zoneListe, BorderLayout.CENTER);
        zone.add(droite, BorderLayout.EAST);
        return zone;
    }

    private void choisirJour(LocalDate jour) {
        jourChoisi = jour;
        remplirListe();
    }

    // Les rendez-vous du jour choisi
    private void remplirListe() {
        JPanel liste = new JPanel();
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        liste.setOpaque(false);

        var rdvs = dashboard.synthese(jourChoisi).rdvsDuJour();
        if (rdvs.isEmpty()) {
            JLabel vide = new JLabel(jourChoisi.equals(aujourdhui)
                    ? "Aucun rendez-vous aujourd'hui" : "Aucun rendez-vous ce jour");
            vide.setForeground(Couleurs.TEXTE2);
            liste.add(vide);
        }
        for (Rdv r : rdvs) {
            liste.add(ligneRdv(r, noms.getOrDefault(r.getPatientId(), "?")));
            liste.add(Box.createVerticalStrut(8));
        }

        JButton voir = bouton("Voir l'agenda", Couleurs.BLEU_NUIT);
        voir.addActionListener(e -> navigation.accept(new RdvPanel(utilisateur)));
        String titre = jourChoisi.equals(aujourdhui)
                ? "Rendez-vous du jour" : "Rendez-vous du " + jourChoisi.format(FORMAT_COURT);

        zoneListe.removeAll();
        zoneListe.add(carte(titre, liste, voir), BorderLayout.NORTH);
        zoneListe.revalidate();
        zoneListe.repaint();
    }

    private void nouveauRendezVous() {
        LocalDate propose = jourChoisi.isBefore(aujourdhui) ? aujourdhui : jourChoisi;
        var dialogue = new RdvDialog(SwingUtilities.getWindowAncestor(this), propose);
        dialogue.setVisible(true);   // attend la fermeture du formulaire
        if (dialogue.estEnregistre()) {
            charger();
        }
    }

    private JPanel ligneRdv(Rdv r, String nom) {
        JPanel ligne = new JPanel(new BorderLayout(14, 0));
        ligne.setBackground(Couleurs.FOND);
        ligne.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Couleurs.LIGNE),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JLabel heure = new JLabel(r.getDateHeure().format(HEURE));
        heure.setFont(heure.getFont().deriveFont(Font.BOLD, 16f));
        heure.setForeground(Couleurs.TEXTE);
        heure.setPreferredSize(new Dimension(60, 20));

        JPanel textes = new JPanel(new GridLayout(2, 1));
        textes.setOpaque(false);
        JLabel lNom = new JLabel(nom);
        lNom.setFont(lNom.getFont().deriveFont(Font.BOLD, 14f));
        lNom.setForeground(Couleurs.TEXTE);
        JLabel lMotif = new JLabel(r.getMotif() + "  ·  " + r.getDureeMinutes() + " min");
        lMotif.setForeground(Couleurs.TEXTE2);
        textes.add(lNom);
        textes.add(lMotif);

        JLabel statut = new JLabel();
        statut.setFont(statut.getFont().deriveFont(Font.BOLD, 13f));
        switch (r.getStatut()) {
            case CONFIRME -> { statut.setText("Confirmé"); statut.setForeground(Couleurs.SUCCES); }
            case EN_ATTENTE -> { statut.setText("En attente"); statut.setForeground(Couleurs.ATTENTE); }
            default -> { statut.setText("Annulé"); statut.setForeground(Couleurs.TEXTE_ERREUR); }
        }

        ligne.add(heure, BorderLayout.WEST);
        ligne.add(textes, BorderLayout.CENTER);
        ligne.add(statut, BorderLayout.EAST);
        return ligne;
    }

    // ---------- Petits outils d'affichage ----------

    private JPanel carteIndicateur(String titre, String valeur, String detail) {
        JPanel contenu = new JPanel(new BorderLayout(0, 2));
        contenu.setOpaque(false);
        JLabel v = new JLabel(valeur);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 34f));
        v.setForeground(Couleurs.TEXTE);
        JLabel d = new JLabel(detail);
        d.setForeground(Couleurs.TEXTE2);
        contenu.add(v, BorderLayout.CENTER);
        contenu.add(d, BorderLayout.SOUTH);
        return carte(titre, contenu);
    }

    private JPanel carte(String titre, JComponent contenu) {
        return carte(titre, contenu, null);
    }

    private JPanel carte(String titre, JComponent contenu, JComponent actionDroite) {
        JPanel carte = new JPanel(new BorderLayout(0, 12));
        carte.setBackground(Couleurs.CARTE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Couleurs.LIGNE),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        JLabel t = new JLabel(titre);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 15f));
        t.setForeground(Couleurs.TEXTE2);
        haut.add(t, BorderLayout.WEST);
        if (actionDroite != null) {
            haut.add(actionDroite, BorderLayout.EAST);
        }
        carte.add(haut, BorderLayout.NORTH);
        carte.add(contenu, BorderLayout.CENTER);
        return carte;
    }

    private JButton bouton(String texte, Color fond) {
        JButton b = new JButton(texte);
        b.setBackground(fond);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        return b;
    }
}