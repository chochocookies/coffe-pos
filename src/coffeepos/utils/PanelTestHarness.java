package coffeepos.utils;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Pembungkus ringan supaya tiap JPanel (Master Data, Laporan, dst) tetap
 * bisa dijalankan berdiri sendiri lewat main() untuk keperluan uji coba,
 * meskipun dalam aplikasi sesungguhnya panel-panel ini ditempel ke area
 * konten DashboardForm (bukan window sendiri).
 */
public final class PanelTestHarness {

    private PanelTestHarness() {
    }

    public static void show(JPanel panel, String title) {
        java.awt.EventQueue.invokeLater(() -> {
            JFrame frame = new JFrame("CoffeePOS - " + title + " (mode uji berdiri sendiri)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new JScrollPane(panel));
            frame.setSize(1000, 720);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
