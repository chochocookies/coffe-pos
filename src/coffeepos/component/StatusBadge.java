package coffeepos.component;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Pill/badge berwarna untuk status (Selesai/Pending/Batal, dst). Warna
 * ditentukan otomatis dari isi teks (cocok untuk status transaksi & order),
 * dengan custom painting sendiri (bukan lewat FlatLaf) supaya tetap tampil
 * benar di Look and Feel apa pun.
 */
public class StatusBadge extends JLabel {

    private Color bg = new Color(238, 235, 233);

    public StatusBadge() {
        setHorizontalAlignment(SwingConstants.CENTER);
        setOpaque(false);
        setFont(getFont().deriveFont(Font.BOLD, 11f));
        setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 12));
    }

    public StatusBadge(String status) {
        this();
        setStatus(status);
    }

    public void setStatus(String status) {
        setText(status == null || status.isEmpty() ? "-" : status);
        Tone tone = toneFor(status);
        this.bg = tone.bg;
        setForeground(tone.fg);
        repaint();
    }

    private static Tone toneFor(String status) {
        if (status == null) return new Tone(new Color(238, 235, 233), new Color(111, 78, 55));
        String s = status.toLowerCase();
        if (s.contains("selesai") || s.contains("lunas") || s.contains("sukses") || s.contains("berhasil") || s.contains("aktif"))
            return new Tone(new Color(234, 243, 222), new Color(59, 109, 17));
        if (s.contains("pending") || s.contains("proses") || s.contains("menunggu"))
            return new Tone(new Color(250, 238, 218), new Color(133, 79, 11));
        if (s.contains("batal") || s.contains("gagal") || s.contains("tolak") || s.contains("nonaktif"))
            return new Tone(new Color(252, 235, 235), new Color(163, 45, 45));
        return new Tone(new Color(238, 235, 233), new Color(111, 78, 55));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        java.awt.Dimension d = super.getPreferredSize();
        return new java.awt.Dimension(Math.max(d.width, 76), Math.max(d.height, 22));
    }

    private static class Tone {
        final Color bg, fg;

        Tone(Color bg, Color fg) {
            this.bg = bg;
            this.fg = fg;
        }
    }

    /** TableCellRenderer siap pakai: table.getColumnModel().getColumn(i).setCellRenderer(new StatusBadge.Renderer()); */
    public static class Renderer extends DefaultTableCellRenderer {
        private final StatusBadge badge = new StatusBadge();

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            badge.setStatus(value == null ? "" : value.toString());
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            wrap.setOpaque(true);
            wrap.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            wrap.add(badge);
            return wrap;
        }
    }
}
