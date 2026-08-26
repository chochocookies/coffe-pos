package coffeepos.view.transaksi;

import coffeepos.controller.OrderController;
import coffeepos.service.AuthService;
import coffeepos.utils.AppConstants;
import coffeepos.utils.UIStyler;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Panel Order Baru (kasir). Kasir mengetik nama/kode produk untuk mencari
 * (live search ke tabel produk), lalu memasukkannya ke keranjang. Qty bisa
 * diubah langsung di tabel keranjang; subtotal/pajak/total terhitung ulang
 * otomatis, dengan digit grouping (RpXX.XXX).
 *
 * Ditempel ke area konten Dashboard (bukan jendela sendiri). Untuk pindah
 * ke panel Riwayat Penjualan dipakai callback showPanel yang dikirim dari
 * DashboardForm.
 */
public class OrderPanel extends JPanel {

    private final OrderController controller = new OrderController();
    private final AuthService authService = AuthService.getInstance();
    private final List<CartItem> cart = new ArrayList<>();
    private final Consumer<JPanel> showPanel;
    private List<Object[]> lastResults = new ArrayList<>();

    private JTextField txtSearch;
    private DefaultTableModel resultModel;
    private JTable resultTable;
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JTextField txtSubtotal, txtDiskon, txtPajak, txtTotal;
    private JComboBox<String> cmbType;

    public OrderPanel(Consumer<JPanel> showPanel) {
        this.showPanel = showPanel;
        setBackground(AppConstants.BACKGROUND);
        setLayout(new BorderLayout());
        add(coffeepos.component.PanelHeader.build("Transaksi", "cart", null), BorderLayout.NORTH);

        JPanel root = new JPanel(new BorderLayout(20, 0));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildSide(), BorderLayout.EAST);
        add(root, BorderLayout.CENTER);
    }

    // ==================== TENGAH: PENCARIAN + KERANJANG ====================

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel searchLabel = new JLabel("Cari Produk");
        searchLabel.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 13));
        searchLabel.setForeground(AppConstants.SIDEBAR);
        searchLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(searchLabel);
        body.add(Box.createVerticalStrut(6));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtSearch = new JTextField();
        UIStyler.styleTextField(txtSearch);
        JButton btnAdd = new JButton("+ TAMBAH");
        UIStyler.primary(btnAdd);
        searchRow.add(txtSearch, BorderLayout.CENTER);
        searchRow.add(btnAdd, BorderLayout.EAST);
        body.add(searchRow);
        body.add(Box.createVerticalStrut(8));

        resultModel = new DefaultTableModel(new Object[][]{}, new String[]{"Kode", "Produk", "Harga", "Stok"}) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(28);
        JScrollPane resultScroll = new JScrollPane(resultTable);
        resultScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        resultScroll.setPreferredSize(new Dimension(10, 130));
        resultScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        resultScroll.setBorder(BorderFactory.createLineBorder(new Color(232, 222, 214)));
        body.add(resultScroll);
        body.add(Box.createVerticalStrut(4));

        JLabel hint = new JLabel("Ketik untuk mencari, lalu klik dua kali hasil (atau pilih + \"TAMBAH\") untuk masuk keranjang.");
        hint.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 11));
        hint.setForeground(AppConstants.BUTTON);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(hint);
        body.add(Box.createVerticalStrut(16));

        JLabel cartLabel = new JLabel("Keranjang");
        cartLabel.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 15));
        cartLabel.setForeground(AppConstants.SIDEBAR);
        cartLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(cartLabel);
        body.add(Box.createVerticalStrut(6));

        cartModel = new DefaultTableModel(new Object[][]{}, new String[]{"Kode", "Produk", "Qty", "Harga", "Subtotal"}) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 2;
            }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(30);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        cartScroll.setPreferredSize(new Dimension(10, 220));
        cartScroll.setBorder(BorderFactory.createLineBorder(new Color(232, 222, 214)));
        body.add(cartScroll);
        body.add(Box.createVerticalStrut(8));

        JPanel cartActions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        cartActions.setOpaque(false);
        cartActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnRemove = new JButton("HAPUS ITEM TERPILIH");
        UIStyler.danger(btnRemove);
        JButton btnDemo = new JButton("ISI DEMO ORDER");
        UIStyler.secondary(btnDemo);
        cartActions.add(btnRemove);
        cartActions.add(btnDemo);
        body.add(cartActions);

        center.add(body, BorderLayout.CENTER);

        wireSearch(btnAdd);
        btnRemove.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0 && row < cart.size()) {
                cart.remove(row);
                renderCart();
            }
        });
        btnDemo.addActionListener(e -> fillDemo());
        cartModel.addTableModelListener(e -> {
            if (e.getColumn() == 2) recalc();
        });

        return center;
    }

    private void wireSearch(JButton btnAdd) {
        Runnable doSearch = () -> {
            String keyword = txtSearch.getText().trim();
            resultModel.setRowCount(0);
            lastResults = keyword.isEmpty() ? new ArrayList<>() : controller.searchProduk(keyword);
            for (Object[] r : lastResults) {
                resultModel.addRow(new Object[]{r[1], r[2], formatRupiah((BigDecimal) r[3]), r[4]});
            }
        };
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                doSearch.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                doSearch.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                doSearch.run();
            }
        });
        btnAdd.addActionListener(e -> {
            int row = resultTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih dulu produk dari hasil pencarian.", "CoffeePOS", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            addToCart(row);
        });
        resultTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = resultTable.rowAtPoint(e.getPoint());
                    if (row >= 0) addToCart(row);
                }
            }
        });
    }

    private void addToCart(int resultRow) {
        if (resultRow >= lastResults.size()) return;
        Object[] r = lastResults.get(resultRow);
        int id = (int) r[0];
        String kode = (String) r[1];
        String nama = (String) r[2];
        BigDecimal harga = (BigDecimal) r[3];
        for (CartItem item : cart) {
            if (item.produkId == id) {
                item.qty++;
                renderCart();
                return;
            }
        }
        CartItem item = new CartItem();
        item.produkId = id;
        item.kode = kode;
        item.nama = nama;
        item.harga = harga;
        item.qty = 1;
        cart.add(item);
        renderCart();
    }

    private void fillDemo() {
        cart.clear();
        cart.add(demoItem(9001, "PRD-DEMO1", "Cappuccino", new BigDecimal("28000"), 2));
        cart.add(demoItem(9002, "PRD-DEMO2", "Croissant", new BigDecimal("18000"), 1));
        renderCart();
    }

    private CartItem demoItem(int id, String kode, String nama, BigDecimal harga, int qty) {
        CartItem item = new CartItem();
        item.produkId = id;
        item.kode = kode;
        item.nama = nama;
        item.harga = harga;
        item.qty = qty;
        return item;
    }

    private void renderCart() {
        cartModel.setRowCount(0);
        for (CartItem item : cart) {
            cartModel.addRow(new Object[]{item.kode, item.nama, item.qty, formatRupiah(item.harga), formatRupiah(item.subtotal())});
        }
        recalc();
    }

    private void recalc() {
        for (int i = 0; i < cart.size() && i < cartModel.getRowCount(); i++) {
            int qty = 1;
            try {
                qty = Integer.parseInt(String.valueOf(cartModel.getValueAt(i, 2)).trim());
            } catch (Exception ignored) {
            }
            if (qty < 1) qty = 1;
            cart.get(i).qty = qty;
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart) subtotal = subtotal.add(item.subtotal());
        BigDecimal diskon = parseAmount(txtDiskon.getText());
        if (diskon.compareTo(subtotal) > 0) diskon = subtotal;
        BigDecimal afterDiskon = subtotal.subtract(diskon);
        BigDecimal pajak = afterDiskon.multiply(new BigDecimal("10")).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        BigDecimal total = afterDiskon.add(pajak);
        txtSubtotal.setText(formatRupiah(subtotal));
        txtPajak.setText(formatRupiah(pajak));
        txtTotal.setText(formatRupiah(total));
        for (int i = 0; i < cart.size() && i < cartModel.getRowCount(); i++) {
            cartModel.setValueAt(formatRupiah(cart.get(i).subtotal()), i, 4);
        }
    }

    // ==================== KANAN: RINGKASAN & AKSI ====================

    private JPanel buildSide() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(260, 10));

        txtSubtotal = addField(side, "Subtotal");
        txtDiskon = addField(side, "Diskon");
        txtPajak = addField(side, "Pajak (10%)");
        txtTotal = addField(side, "Total");
        txtSubtotal.setEditable(false);
        txtPajak.setEditable(false);
        txtTotal.setEditable(false);
        txtTotal.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 16));

        side.add(new JLabel("Tipe Order"));
        cmbType = new JComboBox<>(new String[]{"Dine In", "Take Away", "Delivery"});
        cmbType.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbType.setMaximumSize(new Dimension(230, 34));
        side.add(cmbType);
        side.add(Box.createVerticalStrut(24));

        JButton save = new JButton("SIMPAN & BAYAR");
        JButton clear = new JButton("RESET");
        JButton history = new JButton("RIWAYAT PENJUALAN");
        for (JButton btn : new JButton[]{save, clear, history}) {
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setMaximumSize(new Dimension(230, 38));
        }
        UIStyler.primary(save);
        UIStyler.warning(clear);
        UIStyler.secondary(history);
        side.add(save);
        side.add(Box.createVerticalStrut(8));
        side.add(clear);
        side.add(Box.createVerticalStrut(8));
        side.add(history);

        txtDiskon.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                recalc();
            }
        });
        save.addActionListener(e -> saveAndPay());
        clear.addActionListener(e -> {
            cart.clear();
            txtDiskon.setText("0");
            renderCart();
        });
        history.addActionListener(e -> showPanel.accept(new RiwayatPenjualanPanel(showPanel)));

        return side;
    }

    private JTextField addField(JPanel p, String label) {
        p.add(new JLabel(label));
        JTextField f = new JTextField("0");
        f.setMaximumSize(new Dimension(230, 34));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        UIStyler.styleTextField(f);
        p.add(f);
        p.add(Box.createVerticalStrut(10));
        return f;
    }

    private void saveAndPay() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong. Cari dan tambahkan produk dulu.", "CoffeePOS", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart) subtotal = subtotal.add(item.subtotal());
        BigDecimal diskon = parseAmount(txtDiskon.getText());
        BigDecimal pajak = parseAmount(txtPajak.getText());
        BigDecimal total = parseAmount(txtTotal.getText());
        int userId = authService.getCurrentUser() != null ? authService.getCurrentUser().getId() : 0;
        int orderId = controller.saveOrder((String) cmbType.getSelectedItem(), subtotal, diskon, pajak, total, userId);
        if (orderId > 0) {
            java.awt.Window owner = SwingUtilities.getWindowAncestor(this);
            PembayaranDialog dialog = new PembayaranDialog(owner, orderId, total);
            dialog.setVisible(true);
            cart.clear();
            txtDiskon.setText("0");
            renderCart();
        } else {
            JOptionPane.showMessageDialog(this, "Order gagal disimpan. Pastikan database aktif.", "CoffeePOS", JOptionPane.ERROR_MESSAGE);
        }
    }

    private BigDecimal parseAmount(String s) {
        if (s == null) return BigDecimal.ZERO;
        String digits = s.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(digits);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private String formatRupiah(BigDecimal amount) {
        if (amount == null) amount = BigDecimal.ZERO;
        return "Rp" + String.format("%,d", amount.longValue()).replace(',', '.');
    }

    private static class CartItem {
        int produkId;
        String kode;
        String nama;
        BigDecimal harga;
        int qty;

        BigDecimal subtotal() {
            return harga.multiply(BigDecimal.valueOf(qty));
        }
    }

    public static void main(String[] args) {
        coffeepos.utils.PanelTestHarness.show(new OrderPanel(p -> {
        }), "Transaksi");
    }
}
