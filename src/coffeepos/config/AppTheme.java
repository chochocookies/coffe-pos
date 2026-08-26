package coffeepos.config;

import coffeepos.utils.AppConstants;
import javax.swing.UIManager;

/**
 * Menyalakan FlatLaf sebagai Look and Feel aplikasi, lalu menimpa warna
 * aksennya dengan palet coklat CoffeePOS supaya seluruh komponen standar
 * Swing (termasuk form yang dibuat lewat GUI Builder seperti Login/Register/
 * Splash) otomatis konsisten -- tanpa perlu disentuh satu-satu.
 *
 * CATATAN SETUP: butuh flatlaf-3.x.jar di Libraries project (lihat
 * SETUP_NOTES.txt). Kalau library belum ditambahkan, project TIDAK akan
 * compile karena baris di bawah mengimpor class FlatLaf secara langsung
 * (sengaja begitu -- supaya error terdeteksi saat compile, bukan diam-diam
 * gagal saat runtime dan tampil polos tanpa penjelasan).
 */
public final class AppTheme {

    private AppTheme() {
    }

    public static void apply() {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();

            UIManager.put("Component.accentColor", AppConstants.PRIMARY);
            UIManager.put("Component.focusColor", AppConstants.PRIMARY);
            UIManager.put("Component.arc", AppConstants.BORDER_RADIUS);
            UIManager.put("Button.arc", AppConstants.BORDER_RADIUS);
            UIManager.put("TextComponent.arc", AppConstants.BORDER_RADIUS);
            UIManager.put("CheckBox.arc", 6);
            UIManager.put("ProgressBar.arc", 999);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 11);
            UIManager.put("ScrollBar.showButtons", false);
            UIManager.put("TabbedPane.selectedBackground", AppConstants.BACKGROUND);
            UIManager.put("defaultFont", AppConstants.FONT_BODY);
            UIManager.put("Table.rowHeight", 30);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        } catch (Throwable t) {
            // FlatLaf belum terpasang / gagal setup -> mundur ke tema bawaan
            // OS supaya aplikasi tetap bisa jalan, hanya kehilangan sudut
            // membulat & warna aksen (UIStyler tetap mewarnai tombol dengan
            // benar lewat setBackground/setForeground sebagai fallback).
            System.err.println("[AppTheme] FlatLaf tidak aktif, pakai tema sistem: " + t.getMessage());
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
    }
}
