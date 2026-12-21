package ma.dentalPro.ui.swing;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import ma.dentalPro.domain.Utilisateur;

public class MainFrame extends JFrame {

    private final Utilisateur utilisateur;

    // Une ligne par écran
    private JPanel creerEcran(String entree) {
        return switch (entree) {
            case "Patients et dossiers" -> new PatientsPanel(utilisateur, this::afficher);
        };
    }

}
