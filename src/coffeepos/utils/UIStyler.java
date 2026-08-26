package coffeepos.utils;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.text.JTextComponent;

/**
 * Menyeragamkan tampilan komponen Swing (tombol, input teks) di seluruh
 * aplikasi CoffeePOS, dengan sudut membulat konsisten lewat FlatLaf.
 *
 * Cara kerja: FlatLaf menyediakan properti "FlatLaf.style" per-komponen
 * (semacam mini-CSS) yang dibaca langsung oleh UI delegate-nya sendiri,
 * jadi tidak perlu import class FlatLaf apa pun di sini -- cukup
 * putClientProperty dengan key string, aman dicompile tanpa jar FlatLaf
 * sekalipun. setBackground/setForeground tetap dipasang sebagai fallback
 * kalau suatu saat FlatLaf tidak aktif (mis. Look and Feel gagal di-set).
 *
 * PENTING: efek rounded/hover ini hanya tampil kalau FlatLaf benar-benar
 * terpasang (lihat Main.java + AppTheme.java). Tanpa FlatLaf, tombol tetap
 * berwarna benar tapi sudutnya kotak seperti sebelumnya.
 */
public final class UIStyler {

    private UIStyler() {
    }

    /** Tombol aksi utama pada sebuah form (Simpan, Bayar, Tampilkan Laporan, dst). */
    public static void primary(JButton button) {
        style(button, AppConstants.PRIMARY, Color.WHITE);
    }

    /** Tombol aksi kedua/navigasi (Kembali, Riwayat, Isi Demo, Pilih Logo, dst). */
    public static void secondary(JButton button) {
        style(button, AppConstants.BUTTON, Color.WHITE);
    }

    /** Tombol reset/bersihkan form. */
    public static void warning(JButton button) {
        style(button, AppConstants.WARNING, Color.WHITE);
    }

    /** Tombol hapus/aksi berbahaya. */
    public static void danger(JButton button) {
        style(button, AppConstants.DANGER, Color.WHITE);
    }

    /** Tombol menu sidebar Dashboard: true jika sedang aktif/disorot. */
    public static void sidebar(JButton button, boolean active) {
        style(button, active ? AppConstants.PRIMARY : AppConstants.SIDEBAR, new Color(245, 238, 231));
        button.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 13));
        button.setHorizontalAlignment(SwingConstants.LEFT);
    }

    /** Inti: paksa tombol memakai warna yang ditentukan, rounded lewat FlatLaf. */
    public static void style(JButton button, Color background, Color foreground) {
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(AppConstants.FONT_BUTTON);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.putClientProperty("FlatLaf.style", String.format(
                "background: #%s; foreground: #%s; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0; arc: %d;",
                hex(background), hex(foreground), AppConstants.BORDER_RADIUS));
    }

    /** Border input teks/textarea konsisten, rounded lewat FlatLaf. */
    public static void styleTextField(JTextComponent field) {
        field.setFont(AppConstants.FONT_BODY);
        field.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10));
        field.putClientProperty("FlatLaf.style", String.format(
                "arc: %d; borderColor: #%s; focusColor: #%s; focusWidth: 1;",
                AppConstants.BORDER_RADIUS, hex(AppConstants.SECONDARY), hex(AppConstants.PRIMARY)));
    }

    /**
     * Menambahkan ikon kecil di sisi kiri dalam field teks (mis. ikon user
     * di field username, gembok di field password). Butuh FlatLaf aktif;
     * kalau tidak, cuma tidak tampil (aman, tidak error).
     */
    public static void leadingIcon(javax.swing.JTextField field, String iconName) {
        field.putClientProperty("JTextField.leadingIcon", coffeepos.component.IconPainter.icon(iconName, 15, AppConstants.SECONDARY));
    }

    private static String hex(Color c) {
        return String.format("%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
