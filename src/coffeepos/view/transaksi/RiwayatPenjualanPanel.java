package coffeepos.view.transaksi;

import coffeepos.controller.SalesHistoryController;
import coffeepos.utils.AppConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Riwayat Penjualan dengan live search (ketik langsung, tanpa perlu Enter/klik CARI). */
public class RiwayatPenjualanPanel extends JPanel {

    private final SalesHistoryController controller = new SalesHistoryController();
    private final Consumer<JPanel> showPanel;
    private final NumberFormat currency;
    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel model;

    public RiwayatPenjualanPanel(Consumer<JPanel> showPanel) {
        this.showPanel = showPanel;
        currency = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        currency.setMaximumFractionDigits(0);

        setBackground(AppConstants.BACKGROUND);
        setLayout(new BorderLayout());
        add(coffeepos.component.PanelHeader.build("Riwayat Penjualan", "receipt", null), BorderLayout.NORTH);

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        txtSearch = new JTextField();
        coffeepos.utils.UIStyler.styleTextField(txtSearch);
        JButton order = new JButton("ORDER BARU");
        coffeepos.utils.UIStyler.secondary(order);
        top.add(txtSearch, BorderLayout.CENTER);
        top.add(order, BorderLayout.WEST);
        root.add(top, BorderLayout.PAGE_START);

        model = new DefaultTableModel(new Object[][]{}, new String[]{"No Order", "Tanggal", "Customer", "Total", "Status"}) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(32);
        table.getColumnModel().getColumn(4).setCellRenderer(new coffeepos.component.StatusBadge.Renderer());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(232, 222, 214)));
        root.add(scroll, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                load();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                load();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                load();
            }
        });
        order.addActionListener(e -> showPanel.accept(new OrderPanel(showPanel)));

        load();
    }

    private void load() {
        model.setRowCount(0);
        List<Object[]> rows = controller.search(txtSearch.getText());
        for (Object[] r : rows) {
            Object total = r[3];
            String formatted = total instanceof BigDecimal ? currency.format(total) : String.valueOf(total);
            model.addRow(new Object[]{r[0], r[1], r[2], formatted, r[4]});
        }
    }

    public static void main(String[] args) {
        coffeepos.utils.PanelTestHarness.show(new RiwayatPenjualanPanel(p -> {
        }), "Riwayat Penjualan");
    }
}
