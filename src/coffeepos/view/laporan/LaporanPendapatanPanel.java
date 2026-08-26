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
import java.math.BigDecimal;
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

/** Laporan Pendapatan: direkap per tanggal (beda dari Penjualan yg mentah per transaksi). */
public class LaporanPendapatanPanel extends JPanel {

    private final ReportDao dao = new ReportDao();
    private DatePickerField from, to;
    private DefaultTableModel model;
    private JLabel lblTotal;
    private List<Object[]> currentRows;

    public LaporanPendapatanPanel() {
        setBackground(AppConstants.BACKGROUND);
        setLayout(new BorderLayout(0, 16));
        add(coffeepos.component.PanelHeader.build("Laporan Pendapatan", "wallet", null), BorderLayout.NORTH);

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

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        model = new DefaultTableModel(new Object[][]{}, new String[]{"Tanggal", "Jumlah Transaksi", "Total Pendapatan"}) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(232, 222, 214)));
        center.add(scroll, BorderLayout.CENTER);

        lblTotal = new JLabel("Total periode ini: Rp0");
        lblTotal.setFont(AppConstants.FONT_SUBTITLE);
        lblTotal.setForeground(AppConstants.PRIMARY);
        lblTotal.setBorder(BorderFactory.createEmptyBorder(8, 4, 0, 0));
        center.add(lblTotal, BorderLayout.SOUTH);

        body.add(center, BorderLayout.CENTER);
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
        currentRows = dao.pendapatanHarian(fromDate, toDate);
        model.setRowCount(0);
        BigDecimal grand = BigDecimal.ZERO;
        for (Object[] row : currentRows) {
            model.addRow(row);
            grand = grand.add((BigDecimal) row[2]);
        }
        lblTotal.setText("Total periode ini: Rp" + String.format("%,d", grand.longValue()).replace(',', '.'));
    }

    private void export() {
        if (currentRows == null) loadPreview();
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-pendapatan.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try {
            PdfReportUtil.export(file, "Laporan Pendapatan", "Periode " + from.getDate() + " s/d " + to.getDate(),
                    new String[]{"Tanggal", "Jumlah Transaksi", "Total Pendapatan"}, currentRows);
            int open = JOptionPane.showConfirmDialog(this, "PDF tersimpan di " + file.getAbsolutePath() + "\nBuka sekarang?",
                    "CoffeePOS", JOptionPane.YES_NO_OPTION);
            if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuat PDF: " + ex.getMessage(), "CoffeePOS", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        coffeepos.utils.PanelTestHarness.show(new LaporanPendapatanPanel(), "Laporan Pendapatan");
    }
}
