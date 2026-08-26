package coffeepos.view.laporan;

import coffeepos.component.DatePickerField;
import coffeepos.dao.ReportDao;
import coffeepos.report.PdfReportUtil;
import coffeepos.utils.AppConstants;
import coffeepos.utils.UIStyler;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.sql.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Laporan Penjualan: filter tanggal + preview langsung di layar. */
public class LaporanPenjualanPanel extends JPanel {

    private final ReportDao dao = new ReportDao();
    private DatePickerField from, to;
    private DefaultTableModel model;
    private List<Object[]> currentRows;

    public LaporanPenjualanPanel() {
        setBackground(AppConstants.BACKGROUND);
        setLayout(new BorderLayout(0, 16));
        add(coffeepos.component.PanelHeader.build("Laporan Penjualan", "receipt", null), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JPanel toolbar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.add(new JLabel("Dari"));
        from = new DatePickerField(java.time.LocalDate.now().withDayOfMonth(1));
        from.setPreferredSize(new java.awt.Dimension(160, 34));
        toolbar.add(from);
        toolbar.add(new JLabel("Sampai"));
        to = new DatePickerField(java.time.LocalDate.now());
        to.setPreferredSize(new java.awt.Dimension(160, 34));
        toolbar.add(to);
        JButton btnLoad = new JButton("TAMPILKAN");
        JButton btnExport = new JButton("EKSPOR PDF");
        UIStyler.primary(btnLoad);
        UIStyler.secondary(btnExport);
        toolbar.add(btnLoad);
        toolbar.add(btnExport);
        body.add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[][]{}, new String[]{"No. Order", "Tanggal", "Customer", "Tipe", "Total", "Status"}) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.getColumnModel().getColumn(5).setCellRenderer(new coffeepos.component.StatusBadge.Renderer());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(232, 222, 214)));
        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        btnLoad.addActionListener(e -> loadPreview());
        btnExport.addActionListener(e -> export());

        loadPreview();
    }

    private void loadPreview() {
        Date fromDate = Date.valueOf(from.getDate());
        Date toDate = Date.valueOf(to.getDate());
        if (fromDate.after(toDate)) {
            JOptionPane.showMessageDialog(this, "Tanggal mulai tidak boleh setelah tanggal akhir.", "CoffeePOS", JOptionPane.WARNING_MESSAGE);
            return;
        }
        currentRows = dao.penjualan(fromDate, toDate);
        model.setRowCount(0);
        for (Object[] row : currentRows) model.addRow(row);
    }

    private void export() {
        if (currentRows == null) loadPreview();
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-penjualan.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try {
            PdfReportUtil.export(file, "Laporan Penjualan", "Periode " + from.getDate() + " s/d " + to.getDate(),
                    new String[]{"No. Order", "Tanggal", "Customer", "Tipe", "Total", "Status"}, currentRows);
            int open = JOptionPane.showConfirmDialog(this, "PDF tersimpan di " + file.getAbsolutePath() + "\nBuka sekarang?",
                    "CoffeePOS", JOptionPane.YES_NO_OPTION);
            if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuat PDF: " + ex.getMessage(), "CoffeePOS", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        coffeepos.utils.PanelTestHarness.show(new LaporanPenjualanPanel(), "Laporan Penjualan");
    }
}
