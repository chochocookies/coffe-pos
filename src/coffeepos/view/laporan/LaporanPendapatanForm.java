package coffeepos.view.laporan;

import coffeepos.dao.ReportDao;
import coffeepos.report.PdfReportUtil;
import coffeepos.utils.AppConstants;
import coffeepos.utils.UIStyler;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Beda dengan Laporan Penjualan (daftar transaksi mentah), laporan ini
 * merekap pendapatan PER TANGGAL (jumlah transaksi + total), jadi lebih
 * cocok untuk melihat tren harian.
 */
public class LaporanPendapatanForm extends JFrame {

    private final ReportDao dao = new ReportDao();
    private coffeepos.component.DatePickerField from, to;

    public LaporanPendapatanForm() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("CoffeePOS - Laporan Pendapatan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(520, 380);
        JPanel p = new JPanel();
        p.setBackground(AppConstants.BACKGROUND);
        p.setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel t = new JLabel("Laporan Pendapatan");
        t.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 24));
        t.setForeground(AppConstants.PRIMARY);
        p.add(t);
        JLabel sub = new JLabel("Direkap per tanggal (order berstatus batal tidak dihitung).");
        sub.setForeground(AppConstants.BUTTON);
        p.add(sub);
        p.add(Box.createVerticalStrut(16));

        p.add(new JLabel("Tanggal mulai"));
        from = new coffeepos.component.DatePickerField(java.time.LocalDate.now().withDayOfMonth(1));
        from.setAlignmentX(Component.LEFT_ALIGNMENT);
        from.setMaximumSize(new Dimension(300, 38));
        p.add(from);
        p.add(Box.createVerticalStrut(10));
        p.add(new JLabel("Tanggal akhir"));
        to = new coffeepos.component.DatePickerField(java.time.LocalDate.now());
        to.setAlignmentX(Component.LEFT_ALIGNMENT);
        to.setMaximumSize(new Dimension(300, 38));
        p.add(to);
        p.add(Box.createVerticalStrut(16));

        JButton b = new JButton("EKSPOR PDF");
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        UIStyler.primary(b);
        p.add(b);
        setContentPane(p);

        b.addActionListener(e -> export());
    }

    private void export() {
        Date fromDate = Date.valueOf(from.getDate());
        Date toDate = Date.valueOf(to.getDate());
        if (fromDate.after(toDate)) {
            JOptionPane.showMessageDialog(this, "Tanggal mulai tidak boleh setelah tanggal akhir.", "CoffeePOS", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Object[]> rows = dao.pendapatanHarian(fromDate, toDate);
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-pendapatan.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try {
            PdfReportUtil.export(file, "Laporan Pendapatan", "Periode " + fromDate + " s/d " + toDate,
                    new String[]{"Tanggal", "Jumlah Transaksi", "Total Pendapatan"}, rows);
            BigDecimal grandTotal = BigDecimal.ZERO;
            for (Object[] row : rows) grandTotal = grandTotal.add((BigDecimal) row[2]);
            int open = JOptionPane.showConfirmDialog(this,
                    "PDF tersimpan di " + file.getAbsolutePath() + "\nTotal pendapatan periode ini: Rp"
                            + String.format("%,d", grandTotal.longValue()).replace(',', '.') + "\nBuka sekarang?",
                    "CoffeePOS", JOptionPane.YES_NO_OPTION);
            if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuat PDF: " + ex.getMessage(), "CoffeePOS", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new LaporanPendapatanForm().setVisible(true));
    }
}
