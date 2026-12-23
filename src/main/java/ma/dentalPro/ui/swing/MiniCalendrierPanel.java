package ma.dentalPro.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Petit calendrier d'un mois : les jours avec rendez-vous sont en couleur, un clic choisit le jour
public class MiniCalendrierPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_MOIS =
            DateTimeFormatter.ofPattern("LLLL uuuu", Locale.FRENCH);
    private static final String[] JOURS = {"Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di"};

    private final Function<YearMonth, Set<LocalDate>> joursOccupes;
    private final Consumer<LocalDate> surChoix;
    private final JLabel titre = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel grille = new JPanel(new GridLayout(0, 7, 2, 2));
    private LocalDate choisi;
    private YearMonth mois;

    public MiniCalendrierPanel(LocalDate choisi,
                               Function<YearMonth, Set<LocalDate>> joursOccupes,
                               Consumer<LocalDate> surChoix) {
        super(new BorderLayout(0, 8));
        this.choisi = choisi;
        this.mois = YearMonth.from(choisi);
        this.joursOccupes = joursOccupes;
        this.surChoix = surChoix;
        setOpaque(false);
        grille.setOpaque(false);

        JButton precedent = petitBouton("‹");
        precedent.addActionListener(e -> changerMois(-1));
        JButton suivant = petitBouton("›");
        suivant.addActionListener(e -> changerMois(1));

        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 14f));
        titre.setForeground(Couleurs.TEXTE);

        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(precedent, BorderLayout.WEST);
        haut.add(titre, BorderLayout.CENTER);
        haut.add(suivant, BorderLayout.EAST);

        add(haut, BorderLayout.NORTH);
        add(grille, BorderLayout.CENTER);
        dessiner();
    }

    private void changerMois(int pas) {
        mois = mois.plusMonths(pas);
        dessiner();
    }

    private void dessiner() {
        String texte = mois.format(FORMAT_MOIS);
        titre.setText(texte.substring(0, 1).toUpperCase() + texte.substring(1));

        grille.removeAll();
        for (String j : JOURS) {
            JLabel l = new JLabel(j, SwingConstants.CENTER);
            l.setForeground(Couleurs.TEXTE2);
            grille.add(l);
        }
        // Cases vides avant le 1er du mois (lundi = 1)
        for (int i = 1; i < mois.atDay(1).getDayOfWeek().getValue(); i++) {
            grille.add(new JLabel());
        }

        Set<LocalDate> occupes = joursOccupes.apply(mois);
        for (int n = 1; n <= mois.lengthOfMonth(); n++) {
            LocalDate jour = mois.atDay(n);
            JButton b = petitBouton(String.valueOf(n));
            if (jour.equals(choisi)) {
                colorer(b, Couleurs.TURQUOISE, Color.WHITE);
            } else if (occupes.contains(jour)) {
                colorer(b, Couleurs.MENTHE, Couleurs.TEXTE);
            }
            if (jour.equals(LocalDate.now())) {
                b.setFont(b.getFont().deriveFont(Font.BOLD));
            }
            b.addActionListener(e -> {
                choisi = jour;
                dessiner();
                surChoix.accept(jour);
            });
            grille.add(b);
        }
        grille.revalidate();
        grille.repaint();
    }

    private JButton petitBouton(String texte) {
        JButton b = new JButton(texte);
        b.setMargin(new Insets(2, 2, 2, 2));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setForeground(Couleurs.TEXTE);
        return b;
    }

    private void colorer(JButton b, Color fond, Color texte) {
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        b.setBackground(fond);
        b.setForeground(texte);
    }
}
