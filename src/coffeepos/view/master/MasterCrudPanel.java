package coffeepos.view.master;

import coffeepos.component.IconPainter;
import coffeepos.controller.MasterDataController;
import coffeepos.utils.AppConstants;
import java.awt.Color;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Panel CRUD generik dipakai oleh semua layar Master Data (Produk, Kategori,
 * Pegawai, Customer, Meja). Sebelumnya class ini JFrame terpisah (jendela
 * sendiri dengan ukuran tetap 820x650) -- sekarang jadi JPanel yang ditempel
 * ke area konten Dashboard, dan tinggi area field MENYESUAIKAN jumlah kolom
 * (dulu tinggi field dipatok 150px utk semua form, jadi Produk yang 6 kolom
 * kepencet dan Kategori yang cuma 2 kolom malah lowong).
 */
public class MasterCrudPanel extends javax.swing.JPanel {
    protected final MasterDataController controller = new MasterDataController();
    protected String table;
    protected String[] columns;
    protected String[] headers;
    protected javax.swing.JTextField[] fields;
    private int editingId = -1;

    public MasterCrudPanel(String title, String icon, String table, String[] columns, String[] headers) {
        this.table = table;
        this.columns = columns;
        this.headers = headers;
        initComponents(icon);
        lblTitle.setText(title);
        buildFields();
        loadData();
    }

    private void buildFields() {
        fields = new javax.swing.JTextField[columns.length];
        for (int i = 0; i < columns.length; i++) {
            fields[i] = new javax.swing.JTextField();
            coffeepos.utils.UIStyler.styleTextField(fields[i]);
            javax.swing.JLabel lbl = new javax.swing.JLabel(headers[i]);
            lbl.setFont(AppConstants.FONT_BODY);
            panelFields.add(lbl);
            panelFields.add(fields[i]);
        }
        int rowHeight = 44;
        int fieldsHeight = columns.length * rowHeight;
        fieldsConstraint.height = fieldsHeight;
        panelFields.setPreferredSize(new java.awt.Dimension(10, fieldsHeight));
        panelFields.revalidate();
        panelFields.repaint();
        revalidate();
    }

    protected void loadData() {
        DefaultTableModel m = (DefaultTableModel) tableData.getModel();
        m.setRowCount(0);
        for (Object[] r : controller.load(table, columns)) m.addRow(r);
        lblCount.setText(m.getRowCount() + " data");
    }

    private void saveData() {
        Object[] values = new Object[fields.length];
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, headers[i] + " tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
                fields[i].requestFocus();
                return;
            }
            values[i] = fields[i].getText().trim();
        }
        boolean ok = editingId > 0 ? controller.update(table, columns, values, editingId) : controller.save(table, columns, values);
        if (ok) {
            JOptionPane.showMessageDialog(this, editingId > 0 ? "Perubahan disimpan." : "Data berhasil disimpan.");
            resetForm();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteData() {
        int row = tableData.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus.");
            return;
        }
        int id = ((Number) tableData.getValueAt(row, 0)).intValue();
        if (JOptionPane.showConfirmDialog(this, "Hapus data terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        if (controller.delete(table, id)) {
            loadData();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        for (javax.swing.JTextField f : fields) f.setText("");
        editingId = -1;
        btnSave.setText("SIMPAN");
        tableData.clearSelection();
    }

    private void editRow(int viewRow) {
        int id = ((Number) tableData.getValueAt(viewRow, 0)).intValue();
        for (int i = 0; i < fields.length; i++) {
            Object val = tableData.getValueAt(viewRow, i + 1);
            fields[i].setText(val == null ? "" : String.valueOf(val));
        }
        editingId = id;
        btnSave.setText("SIMPAN PERUBAHAN");
    }

    private java.awt.Dimension fieldsConstraint = new java.awt.Dimension(10, 150);

    @SuppressWarnings("unchecked")
    private void initComponents(String icon) {
        panelHeader = new javax.swing.JPanel();
        lblIcon = new javax.swing.JLabel();
        lblTitle = new javax.swing.JLabel();
        lblCount = new javax.swing.JLabel();
        panelFields = new javax.swing.JPanel();
        panelActions = new javax.swing.JPanel();
        btnSave = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        scroll = new javax.swing.JScrollPane();
        tableData = new javax.swing.JTable();

        setBackground(AppConstants.BACKGROUND);
        panelHeader.setBackground(AppConstants.SIDEBAR);
        lblIcon.setIcon(IconPainter.icon(icon, 26, Color.WHITE));
        lblTitle.setFont(AppConstants.FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);
        lblCount.setForeground(AppConstants.SECONDARY);
        panelFields.setBackground(AppConstants.BACKGROUND);
        panelFields.setLayout(new java.awt.GridLayout(0, 2, 16, 8));
        panelActions.setBackground(AppConstants.BACKGROUND);
        btnSave.setText("SIMPAN");
        btnReset.setText("RESET");
        btnDelete.setText("HAPUS");
        coffeepos.utils.UIStyler.primary(btnSave);
        coffeepos.utils.UIStyler.warning(btnReset);
        coffeepos.utils.UIStyler.danger(btnDelete);
        btnSave.addActionListener(e -> saveData());
        btnReset.addActionListener(e -> resetForm());
        btnDelete.addActionListener(e -> deleteData());
        tableData.setModel(new DefaultTableModel(new Object[][]{}, headersWithId()) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        });
        tableData.setRowHeight(28);
        tableData.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tableData.rowAtPoint(e.getPoint());
                    if (row >= 0) editRow(row);
                }
            }
        });
        scroll.setViewportView(tableData);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(232, 222, 214)));

        javax.swing.GroupLayout a = new javax.swing.GroupLayout(panelActions);
        panelActions.setLayout(a);
        a.setHorizontalGroup(a.createSequentialGroup().addComponent(btnSave, 120, 120, 120).addGap(10).addComponent(btnReset, 120, 120, 120).addGap(10).addComponent(btnDelete, 120, 120, 120));
        a.setVerticalGroup(a.createParallelGroup().addComponent(btnSave, 38, 38, 38).addComponent(btnReset, 38, 38, 38).addComponent(btnDelete, 38, 38, 38));

        javax.swing.GroupLayout h = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(h);
        h.setHorizontalGroup(h.createSequentialGroup().addGap(24).addComponent(lblIcon).addGap(10).addComponent(lblTitle).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblCount).addGap(24));
        h.setVerticalGroup(h.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER).addComponent(lblIcon).addComponent(lblTitle).addComponent(lblCount));

        javax.swing.GroupLayout root = new javax.swing.GroupLayout(this);
        setLayout(root);
        root.setHorizontalGroup(root.createParallelGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(root.createSequentialGroup().addGap(24)
                        .addGroup(root.createParallelGroup().addComponent(panelFields).addComponent(panelActions).addComponent(scroll))
                        .addGap(24)));
        root.setVerticalGroup(root.createSequentialGroup()
                .addComponent(panelHeader, 64, 64, 64)
                .addGap(20)
                .addComponent(panelFields, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16)
                .addComponent(panelActions, 38, 38, 38)
                .addGap(20)
                .addComponent(scroll, 220, 260, Short.MAX_VALUE)
                .addGap(20));
    }

    private String[] headersWithId() {
        String[] h = new String[headers.length + 1];
        h[0] = "ID";
        System.arraycopy(headers, 0, h, 1, headers.length);
        return h;
    }

    protected javax.swing.JPanel panelHeader, panelFields, panelActions;
    protected javax.swing.JLabel lblIcon, lblTitle, lblCount;
    protected javax.swing.JButton btnSave, btnReset, btnDelete;
    protected javax.swing.JScrollPane scroll;
    protected javax.swing.JTable tableData;
}
