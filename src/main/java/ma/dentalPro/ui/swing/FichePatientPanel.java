package ma.dentalPro.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.Antecedent;
import ma.dentalPro.domain.CategorieAntecedent;
import ma.dentalPro.domain.Consultation;
import ma.dentalPro.domain.ConsultationActe;
import ma.dentalPro.domain.DossierMedical;
import ma.dentalPro.domain.Patient;
import ma.dentalPro.domain.Role;
import ma.dentalPro.domain.Utilisateur;
import ma.dentalPro.repository.api.UtilisateurRepo;
import ma.dentalPro.service.api.AntecedentService;
import ma.dentalPro.service.api.ConsultationService;
import ma.dentalPro.service.api.DossierService;

public class FichePatientPanel extends JPanel {

    private final Patient patient;
    private final Utilisateur utilisateur;
    private final Consumer<JPanel> navigation;
    private final boolean peutModifier;   // seul le médecin modifie le dossier médical

    private final DossierService dossierService =
            ApplicationContext.getInstance().getBean(DossierService.class);
    private final AntecedentService antecedentService =
            ApplicationContext.getInstance().getBean(AntecedentService.class);
    private final UtilisateurRepo utilisateurRepo =
            ApplicationContext.getInstance().getBean(UtilisateurRepo.class);
    private final ConsultationService consultationService =
            ApplicationContext.getInstance().getBean(ConsultationService.class);

    private DossierMedical dossier;
    private List<Consultation> consultations = new ArrayList<>();
    private final DefaultTableModel modeleConsultations = new DefaultTableModel(
            new String[]{"Date", "Diagnostic", "Actes réalisés", "Total (DH)"}, 0) {
        @Override public boolean isCellEditable(int ligne, int colonne) { return false; }
    };
    private final JTable tableauConsultations = new JTable(modeleConsultations);

    private final JPanel zoneBadges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private final JComboBox<String> choixCategorie =
            new JComboBox<>(new String[]{"Allergie", "Pathologie", "Intervention"});
    private final JTextField champType = new JTextField(24);

    private final JLabel valGroupe = new JLabel();
    private final JLabel valMedecin = new JLabel();
    private final JLabel valDate = new JLabel();
    private final JTextArea valObservations = new JTextArea();
    private final JLabel message = new JLabel(" ");

    public FichePatientPanel(Patient patient, Utilisateur utilisateur, Consumer<JPanel> navigation) {
        this.patient = patient;
        this.utilisateur = utilisateur;
        this.navigation = navigation;
        this.peutModifier = utilisateur.getRole() == Role.MEDECIN;

        setLayout(new BorderLayout(0, 12));
        setBackground(Couleurs.FOND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(creerEntete(), BorderLayout.NORTH);

        JPanel colonne = new JPanel();
        colonne.setLayout(new BoxLayout(colonne, BoxLayout.Y_AXIS));
        colonne.setOpaque(false);
        colonne.add(creerCarteAntecedents());
        colonne.add(Box.createVerticalStrut(16));
        colonne.add(creerCarteDossier());
        colonne.add(Box.createVerticalStrut(16));
        colonne.add(creerCarteConsultations());
        colonne.add(Box.createVerticalStrut(16));
        colonne.add(creerCartesAVenir());

        JPanel enveloppe = new JPanel(new BorderLayout());
        enveloppe.setOpaque(false);
        enveloppe.add(colonne, BorderLayout.NORTH);
        JScrollPane defilement = new JScrollPane(enveloppe);
        defilement.setBorder(null);
        defilement.getViewport().setOpaque(false);
        defilement.setOpaque(false);
        defilement.getVerticalScrollBar().setUnitIncrement(16);
        add(defilement, BorderLayout.CENTER);

        add(message, BorderLayout.SOUTH);
        charger();
    }

    // ---------- Construction de l'écran ----------

    private JPanel creerEntete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);

        JPanel textes = new JPanel(new BorderLayout(0, 4));
        textes.setOpaque(false);
        JLabel nom = new JLabel(patient.getPrenom() + " " + patient.getNom());
        nom.setFont(nom.getFont().deriveFont(Font.BOLD, 28f));
        nom.setForeground(Couleurs.TEXTE);

        List<String> infos = new ArrayList<>();
        if (patient.getDateNaissance() != null) {
            infos.add("Né(e) le " + patient.getDateNaissance().format(PatientDialog.FORMAT));
        }
        if (patient.getTelephone() != null) infos.add(patient.getTelephone());
        if (patient.getEmail() != null) infos.add(patient.getEmail());
        if (patient.getAdresse() != null) infos.add(patient.getAdresse());
        JLabel sousTitre = new JLabel(infos.isEmpty()
                ? "Aucune information complémentaire" : String.join("   ·   ", infos));
        sousTitre.setForeground(Couleurs.TEXTE2);
        textes.add(nom, BorderLayout.NORTH);
        textes.add(sousTitre, BorderLayout.SOUTH);
        entete.add(textes, BorderLayout.WEST);

        JButton retour = bouton("← Retour à la liste", Couleurs.BLEU_NUIT);
        retour.addActionListener(e -> navigation.accept(new PatientsPanel(utilisateur, navigation)));
        entete.add(retour, BorderLayout.EAST);
        return entete;
    }

    private JPanel creerCarteAntecedents() {
        JPanel contenu = new JPanel(new BorderLayout(0, 10));
        contenu.setOpaque(false);
        zoneBadges.setOpaque(false);
        contenu.add(zoneBadges, BorderLayout.CENTER);

        if (peutModifier) {
            JPanel ajout = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            ajout.setOpaque(false);
            JButton ajouter = bouton("Ajouter", Couleurs.TURQUOISE);
            ajouter.addActionListener(e -> ajouterAntecedent());
            champType.addActionListener(e -> ajouterAntecedent());   // Entrée valide aussi
            ajout.add(choixCategorie);
            ajout.add(champType);
            ajout.add(ajouter);
            contenu.add(ajout, BorderLayout.SOUTH);
        }
        return carte("Antécédents", contenu, null);
    }

    private JPanel creerCarteDossier() {
        valObservations.setEditable(false);
        valObservations.setLineWrap(true);
        valObservations.setWrapStyleWord(true);
        valObservations.setOpaque(false);
        valObservations.setForeground(Couleurs.TEXTE);
        JScrollPane zoneObs = new JScrollPane(valObservations);
        zoneObs.setPreferredSize(new Dimension(100, 90));
        zoneObs.setBorder(BorderFactory.createLineBorder(Couleurs.LIGNE));
        zoneObs.getViewport().setOpaque(false);
        zoneObs.setOpaque(false);

        valGroupe.setForeground(Couleurs.TEXTE);
        valMedecin.setForeground(Couleurs.TEXTE);
        valDate.setForeground(Couleurs.TEXTE);

        JPanel contenu = new JPanel();
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setOpaque(false);
        contenu.add(ligne("Groupe sanguin", valGroupe));
        contenu.add(ligne("Médecin traitant", valMedecin));
        contenu.add(ligne("Dossier créé le", valDate));
        contenu.add(ligne("Observations", zoneObs));

        JButton modifier = null;
        if (peutModifier) {
            modifier = bouton("Modifier le dossier", Couleurs.TURQUOISE);
            modifier.addActionListener(e -> modifierDossier());
        }
        return carte("Dossier médical", contenu, modifier);
    }

    // Historique des consultations : le médecin les consulte et en ajoute, la secrétaire n'y a pas accès
    private JPanel creerCarteConsultations() {
        if (!peutModifier) {
            JLabel texte = new JLabel("Réservé au médecin");
            texte.setForeground(Couleurs.TEXTE2);
            return carte("Historique des consultations", texte, null);
        }

        tableauConsultations.setRowHeight(26);
        tableauConsultations.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableauConsultations.setFillsViewportHeight(true);
        tableauConsultations.getColumnModel().getColumn(0).setPreferredWidth(120);
        tableauConsultations.getColumnModel().getColumn(1).setPreferredWidth(300);
        tableauConsultations.getColumnModel().getColumn(2).setPreferredWidth(300);
        tableauConsultations.getColumnModel().getColumn(3).setPreferredWidth(90);
        DefaultTableCellRenderer droite = new DefaultTableCellRenderer();
        droite.setHorizontalAlignment(SwingConstants.RIGHT);
        tableauConsultations.getColumnModel().getColumn(3).setCellRenderer(droite);
        tableauConsultations.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    voirConsultation();
                }
            }
        });

        JScrollPane defilement = new JScrollPane(tableauConsultations);
        defilement.setBorder(BorderFactory.createLineBorder(Couleurs.LIGNE));
        defilement.setPreferredSize(new Dimension(100, 170));

        JLabel aide = new JLabel("Double-cliquez sur une consultation pour voir son détail");
        aide.setForeground(Couleurs.TEXTE2);

        JPanel contenu = new JPanel(new BorderLayout(0, 8));
        contenu.setOpaque(false);
        contenu.add(defilement, BorderLayout.CENTER);
        contenu.add(aide, BorderLayout.SOUTH);

        JButton nouvelle = bouton("Nouvelle consultation", Couleurs.TURQUOISE);
        nouvelle.addActionListener(e -> nouvelleConsultation());
        return carte("Historique des consultations", contenu, nouvelle);
    }

    // Les parties prévues dans les sprints suivants
    private JPanel creerCartesAVenir() {
        JPanel grille = new JPanel(new GridLayout(1, 2, 12, 0));
        grille.setOpaque(false);
        for (String titre : new String[]{"Situation financière", "Documents PDF"}) {
            JLabel texte = new JLabel("Disponible dans un prochain sprint");
            texte.setForeground(Couleurs.TEXTE2);
            grille.add(carte(titre, texte, null));
        }
        return grille;
    }

    // ---------- Chargement et actions ----------

    // Relit le dossier, les antécédents et les consultations dans la base, puis met l'affichage à jour
    private void charger() {
        try {
            dossier = dossierService.dossierDuPatient(patient.getIdPatient());   // le crée si besoin

            valGroupe.setText(dossier.getGroupeSanguin() == null ? "Non renseigné" : dossier.getGroupeSanguin());
            valDate.setText(dossier.getDateCreation() == null
                    ? "" : dossier.getDateCreation().format(PatientDialog.FORMAT));
            valObservations.setText(dossier.getObservationsGenerales() == null
                    ? "" : dossier.getObservationsGenerales());

            String medecin = "Non renseigné";
            if (dossier.getMedecinTraitantId() != null) {
                Utilisateur m = utilisateurRepo.findById(dossier.getMedecinTraitantId());
                if (m != null) {
                    medecin = "Dr " + m.getPrenom() + " " + m.getNom();
                }
            }
            valMedecin.setText(medecin);

            rafraichirAntecedents();
            rafraichirConsultations();
        } catch (RuntimeException e) {
            afficher("Erreur technique : " + e.getMessage(), true);
        }
    }

    private void rafraichirConsultations() {
        if (!peutModifier) {
            return;
        }
        consultations = consultationService.historique(patient.getIdPatient());
        modeleConsultations.setRowCount(0);
        for (Consultation c : consultations) {
            List<String> noms = new ArrayList<>();
            for (ConsultationActe a : c.getActes()) {
                noms.add(a.getQuantite() > 1 ? a.getNom() + " x" + a.getQuantite() : a.getNom());
            }
            modeleConsultations.addRow(new Object[]{
                    c.getDateConsultation().format(ConsultationDetailDialog.DATE_HEURE),
                    c.getDiagnostic(),
                    String.join(", ", noms),
                    ActeDialog.formaterPrix(c.getTotal())});
        }
    }

    private void rafraichirAntecedents() {
        zoneBadges.removeAll();
        List<Antecedent> liste = antecedentService.lister(patient.getIdPatient());
        if (liste.isEmpty()) {
            JLabel vide = new JLabel("Aucun antécédent enregistré");
            vide.setForeground(Couleurs.TEXTE2);
            zoneBadges.add(vide);
        }
        for (Antecedent a : liste) {
            zoneBadges.add(creerBadge(a));
        }
        zoneBadges.revalidate();
        zoneBadges.repaint();
    }

    private BadgePanel creerBadge(Antecedent a) {
        String texte = a.getCategorie() == CategorieAntecedent.ALLERGIE
                ? "Allergie : " + a.getType() : a.getType();
        Color fond;
        Color couleurTexte;
        if (a.getCategorie() == CategorieAntecedent.ALLERGIE) {
            fond = new Color(0xFCEFD6);
            couleurTexte = new Color(0xA06414);
        } else if (a.getCategorie() == CategorieAntecedent.PATHOLOGIE) {
            fond = Couleurs.MENTHE;
            couleurTexte = Couleurs.TEXTE;
        } else {
            fond = new Color(0xE8EEF0);
            couleurTexte = Couleurs.ARDOISE;
        }
        Runnable suppression = peutModifier ? () -> supprimerAntecedent(a) : null;
        return new BadgePanel(texte, fond, couleurTexte, suppression);
    }

    private void ajouterAntecedent() {
        // L'ordre de la liste déroulante est celui de l'énumération
        CategorieAntecedent categorie = CategorieAntecedent.values()[choixCategorie.getSelectedIndex()];
        try {
            antecedentService.ajouter(patient.getIdPatient(), categorie, champType.getText());
            champType.setText("");
            rafraichirAntecedents();
            afficher("Antécédent ajouté", false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            afficher(e.getMessage(), true);
        } catch (RuntimeException e) {
            afficher("Erreur technique : " + e.getMessage(), true);
        }
    }

    private void supprimerAntecedent(Antecedent a) {
        int reponse = JOptionPane.showConfirmDialog(this,
                "Supprimer l'antécédent « " + a.getType() + " » ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (reponse != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            antecedentService.supprimer(a.getIdAntecedent());
            rafraichirAntecedents();
            afficher("Antécédent supprimé", false);
        } catch (RuntimeException e) {
            afficher(e.getMessage(), true);
        }
    }

    private void nouvelleConsultation() {
        var dialogue = new ConsultationDialog(SwingUtilities.getWindowAncestor(this), patient, utilisateur);
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            try {
                rafraichirConsultations();
                afficher("Consultation enregistrée", false);
            } catch (RuntimeException e) {
                afficher("Erreur technique : " + e.getMessage(), true);
            }
        }
    }

    private void voirConsultation() {
        int ligne = tableauConsultations.getSelectedRow();
        if (ligne < 0 || ligne >= consultations.size()) {
            return;
        }
        new ConsultationDetailDialog(SwingUtilities.getWindowAncestor(this),
                consultations.get(ligne)).setVisible(true);
    }

    private void modifierDossier() {
        var dialogue = new DossierDialog(SwingUtilities.getWindowAncestor(this), dossier);
        dialogue.setVisible(true);
        charger();   // on relit toujours la base, même si on a annulé
        if (dialogue.estEnregistre()) {
            afficher("Dossier mis à jour", false);
        }
    }

    // ---------- Petits outils d'affichage ----------

    private JPanel carte(String titre, JComponent contenu, JComponent actionDroite) {
        JPanel carte = new JPanel(new BorderLayout(0, 12));
        carte.setBackground(Couleurs.CARTE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Couleurs.LIGNE),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        JLabel t = new JLabel(titre);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 17f));
        t.setForeground(Couleurs.TEXTE);
        haut.add(t, BorderLayout.WEST);
        if (actionDroite != null) {
            haut.add(actionDroite, BorderLayout.EAST);
        }
        carte.add(haut, BorderLayout.NORTH);
        carte.add(contenu, BorderLayout.CENTER);
        return carte;
    }

    private JPanel ligne(String libelle, JComponent valeur) {
        JPanel l = new JPanel(new BorderLayout(12, 0));
        l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        JLabel etiquette = new JLabel(libelle);
        etiquette.setForeground(Couleurs.TEXTE2);
        etiquette.setVerticalAlignment(SwingConstants.TOP);
        etiquette.setPreferredSize(new Dimension(150, 22));
        l.add(etiquette, BorderLayout.WEST);
        l.add(valeur, BorderLayout.CENTER);
        return l;
    }

    private void afficher(String texte, boolean erreur) {
        message.setForeground(erreur ? Couleurs.TEXTE_ERREUR : Couleurs.SUCCES);
        message.setText("<html>" + texte + "</html>");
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