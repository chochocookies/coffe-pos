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
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Produk sebagai galeri kartu (bukan tabel polos): tiap produk tampil
 * dengan foto, nama, harga, stok. Klik kartu untuk ubah. Kolom "gambar"
 * sebenarnya SUDAH ADA dari awal di skema database (tabel produk),
 * sebelumnya belum pernah dipakai di UI mana pun -- jadi tidak perlu
 * migrasi schema, cukup mulai memakainya.
 *
 * Foto yang dipilih user disalin ke folder photos/produk/ (relatif dari
 * direktori kerja aplikasi) supaya path-nya tetap valid dipakai lagi,
 * bukan mengacu ke lokasi file asli di komputer user.
 */
public class ProdukPanel extends JPanel {

    private static final String TABLE = "produk";
    private static final String[] COLUMNS = {"kode_produk", "nama_produk", "kategori_id", "harga", "stok", "satuan", "gambar"};
    private static final String PHOTO_DIR = "photos" + File.separator + "produk";

    private final MasterDataController controller = new MasterDataController();
    private JPanel grid;
    private JTextField txtKode, txtNama, txtHarga, txtStok, txtSatuan;
    private JComboBox<String> cmbKategori;
    private JLabel lblPreview, formTitle;
    private JButton btnSave;
    private final Map<String, Integer> kategoriIds = new LinkedHashMap<>();
    private int editingId = -1;
    private String selectedPhotoPath;

    public ProdukPanel() {
        setBackground(AppConstants.BACKGROUND);
        setLayout(new BorderLayout());
        add(PanelHeader.build("Produk", "coffee", null), BorderLayout.NORTH);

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

        loadKategori();
        loadData();
    }

    private JPanel buildForm() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(260, 10));

        formTitle = new JLabel("Tambah Produk");
        formTitle.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 16));
        formTitle.setForeground(AppConstants.SIDEBAR);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(formTitle);
        side.add(Box.createVerticalStrut(12));

        lblPreview = new JLabel();
        lblPreview.setOpaque(true);
        lblPreview.setBackground(AppConstants.WHITE);
        lblPreview.setHorizontalAlignment(JLabel.CENTER);
        lblPreview.setBorder(BorderFactory.createLineBorder(new Color(232, 222, 214)));
        lblPreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblPreview.setMaximumSize(new Dimension(230, 130));
        lblPreview.setPreferredSize(new Dimension(230, 130));
        setPreview(null);
        side.add(lblPreview);
        side.add(Box.createVerticalStrut(6));
        JButton btnPhoto = new JButton("Pilih Foto...");
        btnPhoto.setAlignmentX(Component.LEFT_ALIGNMENT);
        UIStyler.secondary(btnPhoto);
        btnPhoto.addActionListener(e -> choosePhoto());
        side.add(btnPhoto);
        side.add(Box.createVerticalStrut(12));

        txtKode = field(side, "Kode Produk");
        txtNama = field(side, "Nama Produk");

        JLabel lblKategori = new JLabel("Kategori");
        lblKategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(lblKategori);
        side.add(Box.createVerticalStrut(4));
        cmbKategori = new JComboBox<>();
        cmbKategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbKategori.setMaximumSize(new Dimension(230, 34));
        side.add(cmbKategori);
        side.add(Box.createVerticalStrut(10));

        txtHarga = field(side, "Harga");
        txtStok = field(side, "Stok");
        txtSatuan = field(side, "Satuan");
        side.add(Box.createVerticalStrut(8));

        btnSave = new JButton("SIMPAN");
        JButton btnNew = new JButton("+ PRODUK BARU");
        JButton btnDelete = new JButton("HAPUS");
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

    private void loadKategori() {
        cmbKategori.removeAllItems();
        kategoriIds.clear();
        for (Object[] row : controller.load("kategori", new String[]{"nama_kategori"})) {
            String nama = String.valueOf(row[1]);
            kategoriIds.put(nama, (Integer) row[0]);
            cmbKategori.addItem(nama);
        }
    }

    private void loadData() {
        grid.removeAll();
        for (Object[] r : controller.load(TABLE, COLUMNS)) {
            int id = (int) r[0];
            String kode = String.valueOf(r[1]);
            String nama = String.valueOf(r[2]);
            int kategoriId = r[3] == null ? 0 : ((Number) r[3]).intValue();
            String harga = String.valueOf(r[4]);
            String stok = String.valueOf(r[5]);
            String satuan = r[6] == null ? "" : String.valueOf(r[6]);
            String gambar = r[7] == null ? null : String.valueOf(r[7]);
            grid.add(produkCard(id, kode, nama, kategoriId, harga, stok, satuan, gambar));
        }
        grid.add(addCard());
        grid.revalidate();
        grid.repaint();
    }

    private JPanel produkCard(int id, String kode, String nama, int kategoriId, String harga, String stok, String satuan, String gambar) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppConstants.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(232, 222, 214)));
        card.setPreferredSize(new Dimension(170, 210));
        card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        JLabel photo = new JLabel();
        photo.setHorizontalAlignment(JLabel.CENTER);
        photo.setPreferredSize(new Dimension(170, 120));
        photo.setOpaque(true);
        photo.setBackground(new Color(248, 245, 242));
        ImageIcon icon = loadPhoto(gambar, 90);
        if (icon != null) {
            photo.setIcon(icon);
        } else {
            photo.setIcon(IconPainter.icon("coffee", 40, AppConstants.SECONDARY));
        }
        card.add(photo, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JLabel namaLbl = new JLabel(nama);
        namaLbl.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 12));
        namaLbl.setForeground(AppConstants.SIDEBAR);
        namaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hargaLbl = new JLabel(formatRupiah(harga));
        hargaLbl.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 12));
        hargaLbl.setForeground(AppConstants.PRIMARY);
        hargaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel stokLbl = new JLabel("Stok: " + stok + " " + satuan);
        stokLbl.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 10));
        stokLbl.setForeground(AppConstants.BUTTON);
        stokLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(namaLbl);
        info.add(hargaLbl);
        info.add(stokLbl);
        card.add(info, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                editingId = id;
                txtKode.setText(kode);
                txtNama.setText(nama);
                for (Map.Entry<String, Integer> en : kategoriIds.entrySet()) {
                    if (en.getValue() == kategoriId) cmbKategori.setSelectedItem(en.getKey());
                }
                txtHarga.setText(harga);
                txtStok.setText(stok);
                txtSatuan.setText(satuan);
                selectedPhotoPath = gambar;
                setPreview(loadPhoto(gambar, 120));
                formTitle.setText("Ubah Produk");
                btnSave.setText("SIMPAN PERUBAHAN");
            }
        });
        return card;
    }

    private JPanel addCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(248, 245, 242));
        card.setBorder(BorderFactory.createDashedBorder(AppConstants.SECONDARY));
        card.setPreferredSize(new Dimension(170, 210));
        card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        JLabel plus = new JLabel(IconPainter.icon("plus", 24, AppConstants.SECONDARY));
        JLabel text = new JLabel("Tambah Produk");
        text.setForeground(AppConstants.SECONDARY);
        text.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 11));
        plus.setAlignmentX(Component.CENTER_ALIGNMENT);
        text.setAlignmentX(Component.CENTER_ALIGNMENT);
        wrap.add(Box.createVerticalGlue());
        wrap.add(plus);
        wrap.add(Box.createVerticalStrut(6));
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

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar (PNG/JPG)", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File src = chooser.getSelectedFile();
            try {
                Path dir = Paths.get(PHOTO_DIR);
                Files.createDirectories(dir);
                String ext = src.getName().substring(src.getName().lastIndexOf('.'));
                String newName = UUID.randomUUID().toString().substring(0, 8) + ext;
                Path dest = dir.resolve(newName);
                Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
                selectedPhotoPath = dest.toString();
                setPreview(loadPhoto(selectedPhotoPath, 120));
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyalin foto: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void setPreview(ImageIcon icon) {
        lblPreview.setIcon(icon != null ? icon : IconPainter.icon("coffee", 48, AppConstants.SECONDARY));
    }

    private ImageIcon loadPhoto(String path, int size) {
        if (path == null || path.trim().isEmpty()) return null;
        try {
            File f = new File(path);
            if (!f.exists()) return null;
            Image img = javax.imageio.ImageIO.read(f);
            if (img == null) return null;
            return new ImageIcon(img.getScaledInstance(size, size, Image.SCALE_SMOOTH));
        } catch (Exception e) {
            return null;
        }
    }

    private void resetForm() {
        editingId = -1;
        selectedPhotoPath = null;
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("0");
        txtSatuan.setText("pcs");
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
        setPreview(null);
        formTitle.setText("Tambah Produk");
        btnSave.setText("SIMPAN");
    }

    private void save() {
        if (txtKode.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode dan nama produk tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer kategoriId = kategoriIds.get(cmbKategori.getSelectedItem());
        Object[] values = {
                txtKode.getText().trim(), txtNama.getText().trim(),
                kategoriId == null ? 0 : kategoriId,
                txtHarga.getText().trim().isEmpty() ? "0" : txtHarga.getText().trim(),
                txtStok.getText().trim().isEmpty() ? "0" : txtStok.getText().trim(),
                txtSatuan.getText().trim().isEmpty() ? "pcs" : txtSatuan.getText().trim(),
                selectedPhotoPath
        };
        boolean ok = editingId > 0 ? controller.update(TABLE, COLUMNS, values, editingId) : controller.save(TABLE, COLUMNS, values);
        if (ok) {
            resetForm();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan produk.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void delete() {
        if (editingId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari galeri dulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus produk ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (controller.delete(TABLE, editingId)) {
            resetForm();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menghapus produk.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatRupiah(String raw) {
        try {
            double val = Double.parseDouble(raw);
            return "Rp" + String.format("%,d", (long) val).replace(',', '.');
        } catch (Exception e) {
            return "Rp0";
        }
    }

    public static void main(String[] args) {
        coffeepos.utils.PanelTestHarness.show(new ProdukPanel(), "Produk");
    }
}
