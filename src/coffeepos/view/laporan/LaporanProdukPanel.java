package coffeepos.view.laporan;

import coffeepos.component.IconPainter;
import coffeepos.dao.ReportDao;
import coffeepos.report.PdfReportUtil;
import coffeepos.utils.AppConstants;
import coffeepos.utils.UIStyler;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.io.File;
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

/** Laporan Produk: preview langsung di layar, ekspor PDF opsional. */
public class LaporanProdukPanel extends JPanel {

    private final ReportDao dao = new ReportDao();
    private DefaultTableModel model;
    private List<Object[]> currentRows;

    public LaporanProdukPanel() {
        setBackground(AppConstants.BACKGROUND);
        setLayout(new BorderLayout(0, 16));

        JPanel header = coffeepos.component.PanelHeader.build("Laporan Produk", "coffee", null);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JPanel toolbar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        JButton btnLoad = new JButton("TAMPILKAN");
        JButton btnExport = new JButton("EKSPOR PDF");
        UIStyler.primary(btnLoad);
        UIStyler.secondary(btnExport);
        toolbar.add(btnLoad);
        toolbar.add(btnExport);
        body.add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[][]{}, new String[]{"Kode", "Nama Produk", "Kategori", "Harga", "Stok", "Satuan"}) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(232, 222, 214)));
        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        btnLoad.addActionListener(e -> loadPreview());
        btnExport.addActionListener(e -> export());

        loadPreview();
    }

    private void loadPreview() {
        currentRows = dao.produk();
        model.setRowCount(0);
        for (Object[] row : currentRows) model.addRow(row);
    }

    private void export() {
        if (currentRows == null) loadPreview();
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-produk.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try {
            PdfReportUtil.export(file, "Laporan Produk", null,
                    new String[]{"Kode", "Nama Produk", "Kategori", "Harga", "Stok", "Satuan"}, currentRows);
            int open = JOptionPane.showConfirmDialog(this, "PDF tersimpan di " + file.getAbsolutePath() + "\nBuka sekarang?",
                    "CoffeePOS", JOptionPane.YES_NO_OPTION);
            if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuat PDF: " + ex.getMessage(), "CoffeePOS", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        coffeepos.utils.PanelTestHarness.show(new LaporanProdukPanel(), "Laporan Produk");
    }
}
