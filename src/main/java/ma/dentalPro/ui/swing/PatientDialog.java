package ma.dentalPro.ui.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import ma.dentalPro.domain.Patient;

// Fenêtre de saisie d'un patient (création ou modification)
public class PatientDialog extends JDialog {

    // Format d'affichage et de saisie des dates : jj/mm/aaaa (STRICT refuse le 30/02)
    static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final Long idPatient;
    private final Consumer<Patient> action;   // ce qu'on fait avec le patient saisi

    private final JTextField champNom = new JTextField(26);
    private final JTextField champPrenom = new JTextField(26);
    private final JTextField champTelephone = new JTextField(26);
    private final JTextField champEmail = new JTextField(26);
    private final JTextField champAdresse = new JTextField(26);
    private final JTextField champDate = new JTextField(26);
    private final JLabel message = new JLabel(" ");

    private boolean enregistre = false;

    public PatientDialog(Window parent, Patient existant, Consumer<Patient> action) {
        super(parent, existant == null ? "Nouveau patient" : "Modifier le patient",
                Dialog.ModalityType.APPLICATION_MODAL);
        this.action = action;
        this.idPatient = existant == null ? null : existant.getIdPatient();

        JPanel contenu = new JPanel();
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setBackground(Couleurs.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        ajouter(contenu, "Nom *", champNom);
        ajouter(contenu, "Prénom *", champPrenom);
        ajouter(contenu, "Téléphone", champTelephone);
        ajouter(contenu, "Adresse e-mail", champEmail);
        ajouter(contenu, "Adresse", champAdresse);
        ajouter(contenu, "Date de naissance (jj/mm/aaaa)", champDate);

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
        getRootPane().setDefaultButton(valider);   // la touche Entrée enregistre

        if (existant != null) {
            champNom.setText(existant.getNom());
            champPrenom.setText(existant.getPrenom());
            champTelephone.setText(existant.getTelephone());
            champEmail.setText(existant.getEmail());
            champAdresse.setText(existant.getAdresse());
            if (existant.getDateNaissance() != null) {
                champDate.setText(existant.getDateNaissance().format(FORMAT));
            }
        }

        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    // Vrai si le patient a bien été enregistré (et non annulé)
    public boolean estEnregistre() {
        return enregistre;
    }

    private void enregistrer() {
        message.setText(" ");

        LocalDate date = null;
        String texteDate = champDate.getText().trim();
        if (!texteDate.isEmpty()) {
            try {
                date = LocalDate.parse(texteDate, FORMAT);
            } catch (DateTimeParseException e) {
                erreur("Date invalide : utilisez jj/mm/aaaa (exemple 14/03/1991)");
                return;
            }
        }

        Patient patient = Patient.builder()
                .idPatient(idPatient)
                .nom(champNom.getText())
                .prenom(champPrenom.getText())
                .telephone(nullSiVide(champTelephone))
                .email(nullSiVide(champEmail))
                .adresse(nullSiVide(champAdresse))
                .dateNaissance(date)
                .build();

        try {
            action.accept(patient);   // le service valide et enregistre
            enregistre = true;
            dispose();
        } catch (IllegalArgumentException | IllegalStateException e) {
            erreur(e.getMessage());   // règle non respectée : le formulaire reste ouvert
        } catch (RuntimeException e) {
            erreur("Erreur technique : " + e.getMessage());
        }
    }

    private void erreur(String texte) {
        message.setText("<html>" + texte + "</html>");
        pack();
    }

    private String nullSiVide(JTextField champ) {
        String texte = champ.getText().trim();
        return texte.isEmpty() ? null : texte;
    }

    private void ajouter(JPanel parent, String libelle, JComponent champ) {
        JLabel etiquette = new JLabel(libelle);
        etiquette.setForeground(Couleurs.TEXTE2);
        etiquette.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiquette.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        parent.add(etiquette);

        champ.setAlignmentX(Component.LEFT_ALIGNMENT);
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        parent.add(champ);
        parent.add(Box.createVerticalStrut(10));
    }
}