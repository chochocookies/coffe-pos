package coffeepos.component;

import coffeepos.utils.AppConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Kartu ringkasan Dashboard: ikon dalam badge bulat pastel (warna aksen
 * dilembutkan otomatis), label, dan nilai besar. Dibangun di atas
 * RoundedPanel yang sudah ada supaya dapat sudut membulat + shadow halus
 * tanpa bergantung FlatLaf. Ikon digambar lewat IconPainter (vector).
 */
public class StatCard extends RoundedPanel {

    private final JLabel valueLabel;

    public StatCard(String caption, String iconName, Color accent) {
        super(AppConstants.CARD_RADIUS);
        setDrawShadow(true);
        setBackground(AppConstants.WHITE);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        JLabel iconBadge = new JLabel(IconPainter.icon(iconName, 18, accent));
        iconBadge.setHorizontalAlignment(SwingConstants.CENTER);
        iconBadge.setVerticalAlignment(SwingConstants.CENTER);

        JPanel iconWrap = new RoundedIconWrap(pastel(accent));
        iconWrap.setLayout(new BorderLayout());
        iconWrap.setPreferredSize(new Dimension(36, 36));
        iconWrap.setMaximumSize(new Dimension(36, 36));
        iconWrap.add(iconBadge, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(iconWrap, BorderLayout.WEST);
        add(top, BorderLayout.NORTH);

        JLabel captionLabel = new JLabel(caption.toUpperCase());
        captionLabel.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 11));
        captionLabel.setForeground(AppConstants.BUTTON);
        captionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel = new JLabel("0");
        valueLabel.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 25));
        valueLabel.setForeground(AppConstants.SIDEBAR);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        bottom.add(captionLabel);
        bottom.add(valueLabel);
        add(bottom, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    /** Melembutkan warna aksen jadi versi pastel untuk latar badge ikon. */
    private static Color pastel(Color accent) {
        int r = accent.getRed(), g = accent.getGreen(), b = accent.getBlue();
        return new Color(
                Math.min(255, r + (255 - r) * 80 / 100),
                Math.min(255, g + (255 - g) * 80 / 100),
                Math.min(255, b + (255 - b) * 80 / 100));
    }

    /** Badge ikon bulat kecil, dipakai internal saja. */
    private static class RoundedIconWrap extends JPanel {
        private final Color fill;

        RoundedIconWrap(Color fill) {
            this.fill = fill;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
