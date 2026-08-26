package coffeepos.view.auth;

import coffeepos.controller.ForgotPasswordController;
import coffeepos.utils.AppConstants;
import coffeepos.utils.ImageHelper;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

/**
 * Forgot Password Form
 * Form untuk reset password user yang lupa
 * 
 * Field:
 * - Username
 * - Nomor HP (verifikasi)
 * - Password Baru
 * - Konfirmasi Password Baru
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class ForgotPasswordForm extends javax.swing.JFrame {

    private ForgotPasswordController forgotPasswordController;
    private boolean passwordVisible = false;

    /**
     * Creates new form ForgotPasswordForm
     */
    public ForgotPasswordForm() {
        initComponents();
        initForm();
    }

    private void initForm() {
        forgotPasswordController = new ForgotPasswordController();
        setLocationRelativeTo(null);
        
        // Set logo
        ImageIcon logoIcon = ImageHelper.loadIcon(AppConstants.LOGO_PATH + "logo_64.png");
        if (logoIcon != null) {
            lblLogo.setIcon(logoIcon);
        }
        
        // Style title
        lblTitle.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 24));
        lblTitle.setForeground(AppConstants.PRIMARY);
        
        lblSubtitle.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 12));
        lblSubtitle.setForeground(AppConstants.SECONDARY);
        
        // Style buttons
        coffeepos.utils.UIStyler.primary(btnResetPassword);
        coffeepos.utils.UIStyler.secondary(btnBack);

        // Style text fields + icon
        for (javax.swing.text.JTextComponent f : new javax.swing.text.JTextComponent[]{txtUsername, txtNoHp, txtNewPassword, txtConfirmPassword}) {
            coffeepos.utils.UIStyler.styleTextField(f);
        }
        coffeepos.utils.UIStyler.leadingIcon(txtUsername, "user");
        coffeepos.utils.UIStyler.leadingIcon(txtNoHp, "phone");
        coffeepos.utils.UIStyler.leadingIcon(txtNewPassword, "lock");
        coffeepos.utils.UIStyler.leadingIcon(txtConfirmPassword, "lock");
        
        // Style info label
        lblInfo.setFont(new Font(AppConstants.FONT_FAMILY, Font.ITALIC, 11));
        lblInfo.setForeground(new Color(150, 150, 150));
    }
    
    private void doResetPassword() {
        String username = txtUsername.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String newPassword = new String(txtNewPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();
        
        // Validasi Username
        if (username.isEmpty()) {
            showError("Username tidak boleh kosong!");
            txtUsername.requestFocus();
            return;
        }
        
        // Validasi Nomor HP
        if (noHp.isEmpty()) {
            showError("Nomor HP tidak boleh kosong!\nNomor HP digunakan untuk verifikasi identitas.");
            txtNoHp.requestFocus();
            return;
        }
        
        // Validasi Password Baru
        if (newPassword.isEmpty()) {
            showError("Password baru tidak boleh kosong!");
            txtNewPassword.requestFocus();
            return;
        }
        if (newPassword.length() < 8) {
            showError("Password baru minimal 8 karakter!");
            txtNewPassword.requestFocus();
            return;
        }
        
        // Validasi Konfirmasi Password
        if (!newPassword.equals(confirmPassword)) {
            showError("Password baru dan konfirmasi tidak sama!");
            txtConfirmPassword.requestFocus();
            return;
        }
        
        // Proses reset password
        int result = forgotPasswordController.resetPassword(username, noHp, newPassword);
        
        switch (result) {
            case ForgotPasswordController.SUCCESS:
                JOptionPane.showMessageDialog(this, 
                    "Password berhasil direset!\nSilakan login dengan password baru.", 
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                openLogin();
                break;
            case ForgotPasswordController.USER_NOT_FOUND:
                showError("Username tidak ditemukan!");
                txtUsername.requestFocus();
                txtUsername.selectAll();
                break;
            case ForgotPasswordController.PHONE_NOT_MATCH:
                showError("Nomor HP tidak sesuai dengan data yang terdaftar!\nVerifikasi gagal.");
                txtNoHp.requestFocus();
                txtNoHp.selectAll();
                break;
            case ForgotPasswordController.UPDATE_FAILED:
                showError("Gagal mengupdate password! Silakan coba lagi.");
                break;
            default:
                showError("Terjadi kesalahan! Silakan coba lagi.");
                break;
        }
    }
    
    private void toggleShowPassword() {
        passwordVisible = chkShowPassword.isSelected();
        if (passwordVisible) {
            txtNewPassword.setEchoChar((char) 0);
            txtConfirmPassword.setEchoChar((char) 0);
        } else {
            txtNewPassword.setEchoChar('\u2022');
            txtConfirmPassword.setEchoChar('\u2022');
        }
    }
    
    private void openLogin() {
        new LoginForm().setVisible(true);
        dispose();
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelMain = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        panelForm = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblNoHp = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        jSeparator1 = new javax.swing.JSeparator();
        lblNewPassword = new javax.swing.JLabel();
        txtNewPassword = new javax.swing.JPasswordField();
        lblConfirmPassword = new javax.swing.JLabel();
        txtConfirmPassword = new javax.swing.JPasswordField();
        chkShowPassword = new javax.swing.JCheckBox();
        panelButtons = new javax.swing.JPanel();
        btnResetPassword = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("CoffeePOS - Forgot Password");
        setResizable(false);

        panelMain.setBackground(new java.awt.Color(248, 245, 242));
        panelMain.setPreferredSize(new java.awt.Dimension(480, 580));

        panelHeader.setBackground(new java.awt.Color(62, 39, 35));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("Forgot Password");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(200, 159, 101));
        lblSubtitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubtitle.setText("Reset password akun CoffeePOS Anda");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(lblTitle)
                        .addGap(2, 2, 2)
                        .addComponent(lblSubtitle)))
                .addGap(15, 15, 15))
        );

        panelForm.setBackground(new java.awt.Color(248, 245, 242));

        lblInfo.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblInfo.setForeground(new java.awt.Color(150, 150, 150));
        lblInfo.setText("Masukkan username dan nomor HP terdaftar untuk verifikasi identitas.");

        lblUsername.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblUsername.setForeground(new java.awt.Color(62, 39, 35));
        lblUsername.setText("Username");

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtUsername.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        lblNoHp.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNoHp.setForeground(new java.awt.Color(62, 39, 35));
        lblNoHp.setText("Nomor HP (Verifikasi)");

        txtNoHp.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNoHp.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        lblNewPassword.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNewPassword.setForeground(new java.awt.Color(62, 39, 35));
        lblNewPassword.setText("Password Baru (min. 8 karakter)");

        txtNewPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNewPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        lblConfirmPassword.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblConfirmPassword.setForeground(new java.awt.Color(62, 39, 35));
        lblConfirmPassword.setText("Konfirmasi Password Baru");

        txtConfirmPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtConfirmPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        chkShowPassword.setBackground(new java.awt.Color(248, 245, 242));
        chkShowPassword.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        chkShowPassword.setText("Show Password");
        chkShowPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkShowPasswordActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelFormLayout = new javax.swing.GroupLayout(panelForm);
        panelForm.setLayout(panelFormLayout);
        panelFormLayout.setHorizontalGroup(
            panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblInfo, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername)
                    .addComponent(lblNoHp)
                    .addComponent(txtNoHp)
                    .addComponent(jSeparator1)
                    .addComponent(lblNewPassword)
                    .addComponent(txtNewPassword)
                    .addComponent(lblConfirmPassword)
                    .addComponent(txtConfirmPassword)
                    .addComponent(chkShowPassword))
                .addGap(40, 40, 40))
        );
        panelFormLayout.setVerticalGroup(
            panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblInfo)
                .addGap(18, 18, 18)
                .addComponent(lblUsername)
                .addGap(6, 6, 6)
                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblNoHp)
                .addGap(6, 6, 6)
                .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lblNewPassword)
                .addGap(6, 6, 6)
                .addComponent(txtNewPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblConfirmPassword)
                .addGap(6, 6, 6)
                .addComponent(txtConfirmPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(chkShowPassword)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        panelButtons.setBackground(new java.awt.Color(248, 245, 242));

        btnResetPassword.setBackground(new java.awt.Color(111, 78, 55));
        btnResetPassword.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnResetPassword.setForeground(new java.awt.Color(255, 255, 255));
        btnResetPassword.setText("RESET PASSWORD");
        btnResetPassword.setBorderPainted(false);
        btnResetPassword.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnResetPassword.setFocusPainted(false);
        btnResetPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPasswordActionPerformed(evt);
            }
        });

        btnBack.setBackground(new java.awt.Color(141, 110, 99));
        btnBack.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBack.setForeground(new java.awt.Color(255, 255, 255));
        btnBack.setText("KEMBALI LOGIN");
        btnBack.setBorderPainted(false);
        btnBack.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelButtonsLayout = new javax.swing.GroupLayout(panelButtons);
        panelButtons.setLayout(panelButtonsLayout);
        panelButtonsLayout.setHorizontalGroup(
            panelButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelButtonsLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(btnResetPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
        );
        panelButtonsLayout.setVerticalGroup(
            panelButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelButtonsLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(panelButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnResetPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout panelMainLayout = new javax.swing.GroupLayout(panelMain);
        panelMain.setLayout(panelMainLayout);
        panelMainLayout.setHorizontalGroup(
            panelMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelButtons, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelMainLayout.setVerticalGroup(
            panelMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMainLayout.createSequentialGroup()
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(panelForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(panelButtons, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnResetPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetPasswordActionPerformed
        doResetPassword();
    }//GEN-LAST:event_btnResetPasswordActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        openLogin();
    }//GEN-LAST:event_btnBackActionPerformed

    private void chkShowPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkShowPasswordActionPerformed
        toggleShowPassword();
    }//GEN-LAST:event_chkShowPasswordActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ForgotPasswordForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ForgotPasswordForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnResetPassword;
    private javax.swing.JCheckBox chkShowPassword;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblConfirmPassword;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNewPassword;
    private javax.swing.JLabel lblNoHp;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel panelButtons;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelMain;
    private javax.swing.JPasswordField txtConfirmPassword;
    private javax.swing.JPasswordField txtNewPassword;
    private javax.swing.JTextField txtNoHp;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
