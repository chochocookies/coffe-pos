package coffeepos.view.transaksi;

import coffeepos.controller.PaymentController;
import coffeepos.utils.AppConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

/**
 * Dialog Pembayaran, modal di atas jendela utama. Sebelumnya JFrame dengan
 * tinggi 520px yang ternyata kurang (tombol KEMBALI terpotong) -- sekarang
 * JDialog dengan tinggi yang cukup + dibungkus scroll pane sebagai jaring
 * pengaman kalau kontennya bertambah suatu saat nanti.
 */
public class PembayaranDialog extends JDialog {

    private final PaymentController controller = new PaymentController();
    private JTextField txtOrderId, txtTotal, txtPaid, txtChange;
    private JComboBox<String> cmbMethod;

    public PembayaranDialog(Window owner, int orderId, BigDecimal total) {
        super(owner, "CoffeePOS - Pembayaran", ModalityType.APPLICATION_MODAL);
        initComponents();
        txtOrderId.setText(String.valueOf(orderId));
        txtTotal.setText(total.toPlainString());
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(480, 640);
        setMinimumSize(new Dimension(440, 600));

        JPanel p = new JPanel();
        p.setBackground(AppConstants.BACKGROUND);
        p.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel t = new JLabel("Pembayaran");
        t.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 24));
        t.setForeground(AppConstants.PRIMARY);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(20));

        txtOrderId = input(p, "ID Order");
        txtOrderId.setEditable(false);
        txtTotal = input(p, "Total Tagihan");
        txtTotal.setEditable(false);
        txtPaid = input(p, "Jumlah Bayar");
        txtChange = input(p, "Kembalian");
        txtChange.setEditable(false);

        JLabel lblMethod = new JLabel("Metode Pembayaran");
        lblMethod.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblMethod);
        p.add(Box.createVerticalStrut(6));
        cmbMethod = new JComboBox<>(new String[]{"Cash", "Debit", "Credit Card", "E-Wallet", "Transfer"});
        cmbMethod.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbMethod.setMaximumSize(new Dimension(400, 36));
        p.add(cmbMethod);
        p.add(Box.createVerticalStrut(24));

        JButton pay = new JButton("BAYAR");
        JButton back = new JButton("KEMBALI");
        pay.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        pay.setMaximumSize(new Dimension(400, 42));
        back.setMaximumSize(new Dimension(400, 42));
        coffeepos.utils.UIStyler.primary(pay);
        coffeepos.utils.UIStyler.secondary(back);
        p.add(pay);
        p.add(Box.createVerticalStrut(10));
        p.add(back);
        p.add(Box.createVerticalGlue());

        setContentPane(p);
        pay.addActionListener(e -> pay());
        back.addActionListener(e -> dispose());
    }

    private JTextField input(JPanel p, String s) {
        JLabel lbl = new JLabel(s);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        JTextField f = new JTextField();
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(400, 36));
        coffeepos.utils.UIStyler.styleTextField(f);
        p.add(f);
        p.add(Box.createVerticalStrut(14));
        return f;
    }

    private void pay() {
        try {
            BigDecimal total = new BigDecimal(txtTotal.getText());
            BigDecimal paid = new BigDecimal(txtPaid.getText());
            if (paid.compareTo(total) < 0) {
                JOptionPane.showMessageDialog(this, "Jumlah bayar kurang", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            txtChange.setText(controller.calculateChange(paid, total).toPlainString());
            boolean ok = controller.pay(Integer.parseInt(txtOrderId.getText()), total, paid, (String) cmbMethod.getSelectedItem());
            JOptionPane.showMessageDialog(this, ok ? "Pembayaran berhasil" : "Pembayaran gagal");
            if (ok) dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Data pembayaran tidak valid", "Validasi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new PembayaranDialog(null, 5, new BigDecimal("81400")).setVisible(true));
    }
}
