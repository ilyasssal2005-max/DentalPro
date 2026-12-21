package ma.dentalPro.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.Patient;
import ma.dentalPro.domain.Role;
import ma.dentalPro.domain.Utilisateur;
import ma.dentalPro.service.api.PatientService;

public class PatientsPanel extends JPanel {

    private final PatientService service =
            ApplicationContext.getInstance().getBean(PatientService.class);

    private final Utilisateur utilisateur;
    private final Consumer<JPanel> navigation;
    private final boolean secretaire;   // seule la secrétaire gère les patients

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Nom", "Prénom", "Téléphone", "E-mail", "Date de naissance"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);
    private final JTextField champRecherche = new JTextField();
    private final JLabel compteur = new JLabel(" ");
    private final JLabel message = new JLabel(" ");

    // Les patients affichés, dans le même ordre que les lignes du tableau
    private List<Patient> affiches = new ArrayList<>();

    public PatientsPanel(Utilisateur utilisateur, Consumer<JPanel> navigation) {
        this.utilisateur = utilisateur;
        this.navigation = navigation;
        this.secretaire = utilisateur.getRole() == Role.SECRETAIRE;

        setLayout(new BorderLayout(0, 12));
        setBackground(Couleurs.FOND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(creerHaut(), BorderLayout.NORTH);

        table.setRowHeight(30);
        table.setSelectionBackground(Couleurs.MENTHE);
        table.setSelectionForeground(Couleurs.TEXTE);
        table.getTableHeader().setBackground(Couleurs.MENTHE);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ouvrirFiche();   // double-clic = ouvrir la fiche
                }
            }
        });
        JScrollPane defilement = new JScrollPane(table);
        defilement.getViewport().setBackground(Couleurs.CARTE);
        add(defilement, BorderLayout.CENTER);

        add(creerBas(), BorderLayout.SOUTH);
        charger();
    }

    private JPanel creerHaut() {
        JPanel haut = new JPanel(new BorderLayout(0, 12));
        haut.setOpaque(false);

        JPanel ligneTitre = new JPanel(new BorderLayout());
        ligneTitre.setOpaque(false);
        JPanel textes = new JPanel(new BorderLayout());
        textes.setOpaque(false);
        JLabel titre = new JLabel("Patients et dossiers");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 24f));
        titre.setForeground(Couleurs.TEXTE);
        compteur.setForeground(Couleurs.TEXTE2);
        textes.add(titre, BorderLayout.NORTH);
        textes.add(compteur, BorderLayout.SOUTH);
        ligneTitre.add(textes, BorderLayout.WEST);
        if (secretaire) {
            JButton nouveau = bouton("Nouveau patient", Couleurs.TURQUOISE);
            nouveau.addActionListener(e -> nouveau());
            ligneTitre.add(nouveau, BorderLayout.EAST);
        }
        haut.add(ligneTitre, BorderLayout.NORTH);

        JPanel recherche = new JPanel(new BorderLayout(8, 0));
        recherche.setOpaque(false);
        JLabel etiquette = new JLabel("Rechercher par nom :");
        etiquette.setForeground(Couleurs.TEXTE2);
        recherche.add(etiquette, BorderLayout.WEST);
        recherche.add(champRecherche, BorderLayout.CENTER);
        champRecherche.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                charger();   // la liste se met à jour à chaque lettre tapée
            }
        });
        haut.add(recherche, BorderLayout.SOUTH);
        return haut;
    }

    private JPanel creerBas() {
        JPanel bas = new JPanel(new BorderLayout(0, 8));
        bas.setOpaque(false);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        boutons.setOpaque(false);
        JButton ouvrir = bouton("Ouvrir la fiche", Couleurs.BLEU_NUIT);
        ouvrir.addActionListener(e -> ouvrirFiche());
        boutons.add(ouvrir);
        if (secretaire) {
            JButton modifier = bouton("Modifier", Couleurs.TURQUOISE);
            modifier.addActionListener(e -> modifier());
            JButton supprimer = bouton("Supprimer", Couleurs.ERREUR);
            supprimer.addActionListener(e -> supprimer());
            boutons.add(modifier);
            boutons.add(supprimer);
        }

        bas.add(boutons, BorderLayout.NORTH);
        bas.add(message, BorderLayout.SOUTH);
        return bas;
    }

    // Relit les patients dans la base (avec la recherche) et remplit le tableau
    private void charger() {
        try {
            String texte = champRecherche.getText().trim();
            affiches = texte.isEmpty()
                    ? service.getPatientsSortedByName()
                    : service.findByNomLike(texte);
            modele.setRowCount(0);
            for (Patient p : affiches) {
                modele.addRow(new Object[]{
                        p.getNom(), p.getPrenom(),
                        vide(p.getTelephone()), vide(p.getEmail()),
                        p.getDateNaissance() == null ? "" : p.getDateNaissance().format(PatientDialog.FORMAT)});
            }
            compteur.setText(affiches.size() + " patient(s)");
        } catch (RuntimeException e) {
            afficher("Erreur technique : " + e.getMessage(), true);
        }
    }

    private void ouvrirFiche() {
        Patient patient = patientSelectionne();
        if (patient == null) {
            return;
        }
        navigation.accept(new FichePatientPanel(patient, utilisateur, navigation));
    }

    private void nouveau() {
        var dialogue = new PatientDialog(SwingUtilities.getWindowAncestor(this), null,
                patient -> service.save(patient));
        dialogue.setVisible(true);   // attend la fermeture du formulaire
        if (dialogue.estEnregistre()) {
            charger();
            afficher("Patient enregistré", false);
        }
    }

    private void modifier() {
        Patient patient = patientSelectionne();
        if (patient == null) {
            return;
        }
        var dialogue = new PatientDialog(SwingUtilities.getWindowAncestor(this), patient,
                modifie -> {
                    if (!service.update(modifie)) {
                        throw new IllegalStateException("Patient introuvable");
                    }
                });
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            charger();
            afficher("Patient modifié", false);
        }
    }

    private void supprimer() {
        Patient patient = patientSelectionne();
        if (patient == null) {
            return;
        }
        int reponse = JOptionPane.showConfirmDialog(this,
                "Supprimer " + patient.getPrenom() + " " + patient.getNom()
                        + " ? Son dossier médical et ses antécédents seront supprimés aussi.",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (reponse != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteById(patient.getIdPatient());
            charger();
            afficher("Patient supprimé", false);
        } catch (RuntimeException e) {
            afficher("Suppression impossible : " + e.getMessage(), true);
        }
    }

    // Renvoie le patient de la ligne sélectionnée, ou null (avec un message) s'il n'y en a pas
    private Patient patientSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            afficher("Sélectionnez d'abord un patient dans la liste", true);
            return null;
        }
        return affiches.get(ligne);
    }

    private void afficher(String texte, boolean erreur) {
        message.setForeground(erreur ? Couleurs.TEXTE_ERREUR : Couleurs.SUCCES);
        message.setText("<html>" + texte + "</html>");
    }

    private String vide(String texte) {
        return texte == null ? "" : texte;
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