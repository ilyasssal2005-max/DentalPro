package ma.dentalPro.ui.swing;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Petite pastille arrondie, avec une croix pour la supprimer si une action est donnée
public class BadgePanel extends JPanel {

    private final Color fond;

    public BadgePanel(String texte, Color fond, Color couleurTexte, Runnable surSuppression) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        this.fond = fond;
        setOpaque(false);

        JLabel label = new JLabel(texte);
        label.setForeground(couleurTexte);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
        label.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, surSuppression == null ? 12 : 4));
        add(label);

        if (surSuppression != null) {
            JButton croix = new JButton("×");
            croix.setForeground(couleurTexte);
            croix.setFont(croix.getFont().deriveFont(Font.BOLD, 16f));
            croix.setBorderPainted(false);
            croix.setContentAreaFilled(false);
            croix.setFocusPainted(false);
            croix.setMargin(new Insets(0, 2, 0, 10));
            croix.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            croix.setToolTipText("Supprimer");
            croix.addActionListener(e -> surSuppression.run());
            add(croix);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fond);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}