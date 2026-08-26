package coffeepos.component;

import coffeepos.utils.AppConstants;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Header bar seragam (ikon + judul, opsional subjudul kanan) dipakai di
 * semua panel konten (Master Data, Laporan, Transaksi, Pengaturan) supaya
 * tampilannya konsisten satu sama lain -- dulu tiap form JFrame punya
 * gaya judul sendiri-sendiri (ada yang polos, ada yang kotak mengambang).
 */
public final class PanelHeader {

    private PanelHeader() {
    }

    public static JPanel build(String title, String icon, String rightText) {
        JPanel header = new JPanel(new java.awt.BorderLayout());
        header.setBackground(AppConstants.SIDEBAR);
        header.setPreferredSize(new java.awt.Dimension(10, 64));
        header.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        JLabel iconLabel = new JLabel(IconPainter.icon(icon, 24, Color.WHITE));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppConstants.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        left.add(iconLabel);
        left.add(titleLabel);
        header.add(left, java.awt.BorderLayout.WEST);

        if (rightText != null) {
            JLabel right = new JLabel(rightText);
            right.setForeground(AppConstants.SECONDARY);
            right.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 12));
            header.add(right, java.awt.BorderLayout.EAST);
        }
        return header;
    }
}
