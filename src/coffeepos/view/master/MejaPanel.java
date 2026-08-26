package coffeepos.view.master;

import coffeepos.component.IconPainter;
import coffeepos.component.PanelHeader;
import coffeepos.controller.MasterDataController;
import coffeepos.utils.AppConstants;
import coffeepos.utils.UIStyler;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 * Denah visual Meja: tiap meja ditampilkan sebagai kartu berwarna sesuai
 * status (Tersedia/Terisi/Reserved/Maintenance), bisa diklik untuk
 * mengubah/menghapusnya. Kolom "status" sudah ada dari awal di skema
 * database (tabel meja), sebelumnya cuma belum ditampilkan di UI mana pun.
 */
public class MejaPanel extends JPanel {

    private static final String TABLE = "meja";
    private static final String[] COLUMNS = {"nomor_meja", "kapasitas", "status", "lokasi"};

    private final MasterDataController controller = new MasterDataController();
    private JPanel grid;
    private JTextField txtNomor, txtKapasitas, txtLokasi;
    private JComboBox<String> cmbStatus;
    private JButton btnSave, btnDelete;
    private JLabel formTitle;
    private int editingId = -1;

    public MejaPanel() {
        setBackground(AppConstants.BACKGROUND);
        setLayout(new BorderLayout());
        add(PanelHeader.build("Meja", "table", null), BorderLayout.NORTH);

        JPanel root = new JPanel(new BorderLayout(20, 0));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        grid = new JPanel(new java.awt.GridLayout(0, 4, 14, 14));
        grid.setOpaque(false);
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(grid, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(gridWrap);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);
        root.add(buildForm(), BorderLayout.EAST);
        add(root, BorderLayout.CENTER);

        loadData();
    }

    private JPanel buildForm() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(260, 10));

        formTitle = new JLabel("Tambah Meja");
        formTitle.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 16));
        formTitle.setForeground(AppConstants.SIDEBAR);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(formTitle);
        side.add(Box.createVerticalStrut(14));

        txtNomor = field(side, "Nomor Meja");
        txtKapasitas = field(side, "Kapasitas");
        txtLokasi = field(side, "Lokasi");

        JLabel lblStatus = new JLabel("Status");
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(lblStatus);
        side.add(Box.createVerticalStrut(4));
        cmbStatus = new JComboBox<>(new String[]{"Tersedia", "Terisi", "Reserved", "Maintenance"});
        cmbStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbStatus.setMaximumSize(new Dimension(230, 34));
        side.add(cmbStatus);
        side.add(Box.createVerticalStrut(18));

        btnSave = new JButton("SIMPAN");
        JButton btnNew = new JButton("+ MEJA BARU");
        btnDelete = new JButton("HAPUS");
        for (JButton b : new JButton[]{btnSave, btnNew, btnDelete}) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(230, 38));
        }
        UIStyler.primary(btnSave);
        UIStyler.secondary(btnNew);
        UIStyler.danger(btnDelete);
        side.add(btnSave);
        side.add(Box.createVerticalStrut(8));
        side.add(btnNew);
        side.add(Box.createVerticalStrut(8));
        side.add(btnDelete);

        btnSave.addActionListener(e -> save());
        btnNew.addActionListener(e -> resetForm());
        btnDelete.addActionListener(e -> delete());

        return side;
    }

    private JTextField field(JPanel p, String label) {
        JLabel l = new JLabel(label);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        JTextField f = new JTextField();
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(230, 34));
        UIStyler.styleTextField(f);
        p.add(f);
        p.add(Box.createVerticalStrut(10));
        return f;
    }

    private void loadData() {
        grid.removeAll();
        List<Object[]> rows = controller.load(TABLE, COLUMNS);
        for (Object[] r : rows) {
            int id = (int) r[0];
            String nomor = String.valueOf(r[1]);
            String kapasitas = String.valueOf(r[2]);
            String status = String.valueOf(r[3]);
            String lokasi = r[4] == null ? "-" : String.valueOf(r[4]);
            grid.add(tableCard(id, nomor, kapasitas, status, lokasi));
        }
        grid.add(addCard());
        grid.revalidate();
        grid.repaint();
    }

    private JPanel tableCard(int id, String nomor, String kapasitas, String status, String lokasi) {
        Color[] tone = statusColor(status);
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(tone[0]);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tone[1], 2),
                BorderFactory.createEmptyBorder(14, 14, 12, 14)));
        card.setPreferredSize(new Dimension(150, 118));
        card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(IconPainter.icon("table", 22, tone[1]));
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nomorLbl = new JLabel(nomor);
        nomorLbl.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 18));
        nomorLbl.setForeground(tone[1]);
        nomorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel kapasitasLbl = new JLabel(kapasitas + " kursi");
        kapasitasLbl.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 11));
        kapasitasLbl.setForeground(tone[1]);
        kapasitasLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lokasiLbl = new JLabel(lokasi);
        lokasiLbl.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 10));
        lokasiLbl.setForeground(tone[1]);
        lokasiLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel statusLbl = new JLabel(status);
        statusLbl.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 10));
        statusLbl.setForeground(tone[1]);
        statusLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLbl.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        card.add(iconLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(nomorLbl);
        card.add(kapasitasLbl);
        card.add(lokasiLbl);
        card.add(statusLbl);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                editingId = id;
                txtNomor.setText(nomor);
                txtKapasitas.setText(kapasitas);
                txtLokasi.setText(lokasi.equals("-") ? "" : lokasi);
                cmbStatus.setSelectedItem(status);
                formTitle.setText("Ubah Meja " + nomor);
                btnSave.setText("SIMPAN PERUBAHAN");
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(tone[1], 3),
                        BorderFactory.createEmptyBorder(13, 13, 11, 13)));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(tone[1], 2),
                        BorderFactory.createEmptyBorder(14, 14, 12, 14)));
            }
        });
        return card;
    }

    private JPanel addCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(248, 245, 242));
        card.setBorder(BorderFactory.createDashedBorder(AppConstants.SECONDARY));
        card.setPreferredSize(new Dimension(150, 118));
        card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        JLabel plus = new JLabel(IconPainter.icon("plus", 22, AppConstants.SECONDARY));
        plus.setHorizontalAlignment(JLabel.CENTER);
        JLabel text = new JLabel("Tambah Meja");
        text.setHorizontalAlignment(JLabel.CENTER);
        text.setForeground(AppConstants.SECONDARY);
        text.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 11));
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        plus.setAlignmentX(Component.CENTER_ALIGNMENT);
        text.setAlignmentX(Component.CENTER_ALIGNMENT);
        wrap.add(Box.createVerticalGlue());
        wrap.add(plus);
        wrap.add(text);
        wrap.add(Box.createVerticalGlue());
        card.add(wrap, BorderLayout.CENTER);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                resetForm();
            }
        });
        return card;
    }

    private Color[] statusColor(String status) {
        switch (status) {
            case "Tersedia":
                return new Color[]{new Color(234, 243, 222), new Color(59, 109, 17)};
            case "Terisi":
                return new Color[]{new Color(252, 235, 235), new Color(163, 45, 45)};
            case "Reserved":
                return new Color[]{new Color(250, 238, 218), new Color(133, 79, 11)};
            default:
                return new Color[]{new Color(238, 235, 233), new Color(111, 78, 55)};
        }
    }

    private void resetForm() {
        editingId = -1;
        txtNomor.setText("");
        txtKapasitas.setText("4");
        txtLokasi.setText("");
        cmbStatus.setSelectedIndex(0);
        formTitle.setText("Tambah Meja");
        btnSave.setText("SIMPAN");
    }

    private void save() {
        if (txtNomor.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nomor meja tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object[] values = {txtNomor.getText().trim(), txtKapasitas.getText().trim().isEmpty() ? "4" : txtKapasitas.getText().trim(),
                cmbStatus.getSelectedItem(), txtLokasi.getText().trim()};
        boolean ok = editingId > 0 ? controller.update(TABLE, COLUMNS, values, editingId) : controller.save(TABLE, COLUMNS, values);
        if (ok) {
            resetForm();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan meja.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void delete() {
        if (editingId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih meja dari denah dulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus meja ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (controller.delete(TABLE, editingId)) {
            resetForm();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menghapus meja.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        coffeepos.utils.PanelTestHarness.show(new MejaPanel(), "Meja");
    }
}
