package ma.dentalPro.ui.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.DossierMedical;
import ma.dentalPro.domain.Role;
import ma.dentalPro.domain.StatutCompte;
import ma.dentalPro.domain.Utilisateur;
import ma.dentalPro.service.api.DossierService;
import ma.dentalPro.service.api.UtilisateurService;

// Fenêtre de modification du dossier médical (groupe sanguin, médecin traitant, observations)
public class DossierDialog extends JDialog {

    private static final String[] GROUPES =
            {"Non renseigné", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    // Un médecin dans la liste déroulante : on affiche le nom, on garde l'id
    private record ChoixMedecin(Long id, String libelle) {
        @Override
        public String toString() {
            return libelle;
        }
    }

    private final DossierService dossierService =
            ApplicationContext.getInstance().getBean(DossierService.class);
    private final UtilisateurService utilisateurService =
            ApplicationContext.getInstance().getBean(UtilisateurService.class);

    private final DossierMedical dossier;
    private final JComboBox<String> choixGroupe = new JComboBox<>(GROUPES);
    private final JComboBox<ChoixMedecin> choixMedecin = new JComboBox<>();
    private final JTextArea observations = new JTextArea(6, 30);
    private final JLabel message = new JLabel(" ");
    private boolean enregistre = false;

    public DossierDialog(Window parent, DossierMedical dossier) {
        super(parent, "Dossier médical", Dialog.ModalityType.APPLICATION_MODAL);
        this.dossier = dossier;

        // Liste des médecins actifs, avec « Aucun » en premier
        ChoixMedecin aucun = new ChoixMedecin(null, "Aucun");
        choixMedecin.addItem(aucun);
        ChoixMedecin selection = aucun;
        for (Utilisateur u : utilisateurService.listerTous()) {
            if (u.getRole() == Role.MEDECIN && u.getStatutCompte() == StatutCompte.ACTIF) {
                ChoixMedecin c = new ChoixMedecin(u.getIdUtilisateur(),
                        "Dr " + u.getPrenom() + " " + u.getNom());
                choixMedecin.addItem(c);
                if (u.getIdUtilisateur().equals(dossier.getMedecinTraitantId())) {
                    selection = c;
                }
            }
        }
        choixMedecin.setSelectedItem(selection);

        if (dossier.getGroupeSanguin() != null) {
            choixGroupe.setSelectedItem(dossier.getGroupeSanguin());
        }
        observations.setLineWrap(true);
        observations.setWrapStyleWord(true);
        observations.setText(dossier.getObservationsGenerales());

        JPanel contenu = new JPanel();
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setBackground(Couleurs.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        ajouter(contenu, "Groupe sanguin", choixGroupe, 34);
        ajouter(contenu, "Médecin traitant", choixMedecin, 34);
        ajouter(contenu, "Observations générales", new JScrollPane(observations), 140);

        message.setForeground(Couleurs.TEXTE_ERREUR);
        message.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenu.add(message);
        contenu.add(Box.createVerticalStrut(8));

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boutons.setOpaque(false);
        boutons.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton annuler = new JButton("Annuler");
        annuler.addActionListener(e -> dispose());
        JButton valider = new JButton("Enregistrer");
        valider.setBackground(Couleurs.TURQUOISE);
        valider.setForeground(Color.WHITE);
        valider.setOpaque(true);
        valider.setBorderPainted(false);
        valider.setFocusPainted(false);
        valider.addActionListener(e -> enregistrer());
        boutons.add(annuler);
        boutons.add(valider);
        contenu.add(boutons);

        setContentPane(contenu);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public boolean estEnregistre() {
        return enregistre;
    }

    private void enregistrer() {
        String groupe = choixGroupe.getSelectedIndex() == 0
                ? null : (String) choixGroupe.getSelectedItem();
        ChoixMedecin medecin = (ChoixMedecin) choixMedecin.getSelectedItem();
        String texte = observations.getText().trim();

        dossier.setGroupeSanguin(groupe);
        dossier.setMedecinTraitantId(medecin == null ? null : medecin.id());
        dossier.setObservationsGenerales(texte.isEmpty() ? null : texte);

        try {
            dossierService.mettreAJour(dossier);   // le service valide et enregistre
            enregistre = true;
            dispose();
        } catch (IllegalArgumentException | IllegalStateException e) {
            message.setText("<html>" + e.getMessage() + "</html>");
            pack();
        } catch (RuntimeException e) {
            message.setText("<html>Erreur technique : " + e.getMessage() + "</html>");
            pack();
        }
    }

    private void ajouter(JPanel parent, String libelle, JComponent champ, int hauteurMax) {
        JLabel etiquette = new JLabel(libelle);
        etiquette.setForeground(Couleurs.TEXTE2);
        etiquette.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiquette.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        parent.add(etiquette);

        champ.setAlignmentX(Component.LEFT_ALIGNMENT);
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, hauteurMax));
        parent.add(champ);
        parent.add(Box.createVerticalStrut(10));
    }
}