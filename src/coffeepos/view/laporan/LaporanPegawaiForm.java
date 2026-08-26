package coffeepos.view.laporan;

import coffeepos.dao.ReportDao;
import coffeepos.report.PdfReportUtil;
import coffeepos.utils.AppConstants;
import coffeepos.utils.UIStyler;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Font;
import java.io.File;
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

public class LaporanPegawaiForm extends JFrame {

    private final ReportDao dao = new ReportDao();

    public LaporanPegawaiForm() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("CoffeePOS - Laporan Pegawai");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(460, 300);
        JPanel p = new JPanel();
        p.setBackground(AppConstants.BACKGROUND);
        p.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel t = new JLabel("Laporan Pegawai");
        t.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 24));
        t.setForeground(AppConstants.PRIMARY);
        p.add(t);
        JLabel sub = new JLabel("Daftar seluruh pegawai aktif, diekspor sebagai PDF.");
        sub.setForeground(AppConstants.BUTTON);
        p.add(sub);
        p.add(Box.createVerticalStrut(24));

        JButton b = new JButton("EKSPOR PDF");
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        UIStyler.primary(b);
        p.add(b);
        setContentPane(p);

        b.addActionListener(e -> export());
    }

    private void export() {
        List<Object[]> rows = dao.pegawai();
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-pegawai.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try {
            PdfReportUtil.export(file, "Laporan Pegawai", null,
                    new String[]{"Nama", "Jabatan", "No. HP", "Alamat", "Gaji", "Tanggal Masuk"}, rows);
            int open = JOptionPane.showConfirmDialog(this, "PDF tersimpan di " + file.getAbsolutePath() + "\nBuka sekarang?",
                    "CoffeePOS", JOptionPane.YES_NO_OPTION);
            if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuat PDF: " + ex.getMessage(), "CoffeePOS", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new LaporanPegawaiForm().setVisible(true));
    }
}
