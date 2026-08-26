package coffeepos.view.auth;

import coffeepos.controller.RegisterController;
import coffeepos.utils.AppConstants;
import coffeepos.utils.ImageHelper;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Register Form
 * Form untuk registrasi user baru
 * 
 * Field:
 * - Nama, Username, Password, Konfirmasi Password
 * - Role, Nomor HP, Alamat, Foto Profil
 * 
 * Validasi:
 * - Username unik
 * - Password minimal 8 karakter
 * - Password dan konfirmasi harus sama
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class RegisterForm extends javax.swing.JFrame {

    private RegisterController registerController;
    private String selectedPhotoPath = "";
    private boolean passwordVisible = false;

    /**
     * Creates new form RegisterForm
     */
    public RegisterForm() {
        initComponents();
        initForm();
    }

    private void initForm() {
        registerController = new RegisterController();
        setLocationRelativeTo(null);
        
        // Set logo
        ImageIcon logoIcon = ImageHelper.loadIcon(AppConstants.LOGO_PATH + "logo_64.png");
        if (logoIcon != null) {
            lblLogo.setIcon(logoIcon);
        }
        
        // Style title
        lblTitle.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 26));
        lblTitle.setForeground(AppConstants.PRIMARY);
        
        lblSubtitle.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 12));
        lblSubtitle.setForeground(AppConstants.SECONDARY);
        
        // Style buttons
        coffeepos.utils.UIStyler.primary(btnRegister);
        coffeepos.utils.UIStyler.warning(btnReset);
        coffeepos.utils.UIStyler.secondary(btnBack);
        coffeepos.utils.UIStyler.secondary(btnBrowsePhoto);

        // Style text fields + icon
        for (javax.swing.text.JTextComponent f : new javax.swing.text.JTextComponent[]{txtNama, txtUsername, txtNoHp, txtPassword, txtConfirmPassword}) {
            coffeepos.utils.UIStyler.styleTextField(f);
        }
        coffeepos.utils.UIStyler.leadingIcon(txtNama, "user");
        coffeepos.utils.UIStyler.leadingIcon(txtUsername, "user");
        coffeepos.utils.UIStyler.leadingIcon(txtNoHp, "phone");
        coffeepos.utils.UIStyler.leadingIcon(txtPassword, "lock");
        coffeepos.utils.UIStyler.leadingIcon(txtConfirmPassword, "lock");
        
        // Populate role combo
        cmbRole.removeAllItems();
        cmbRole.addItem("-- Pilih Role --");
        cmbRole.addItem("Admin");
        cmbRole.addItem("Kasir");
        cmbRole.addItem("Manager");
    }
    
    private void doRegister() {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();
        String role = (String) cmbRole.getSelectedItem();
        String noHp = txtNoHp.getText().trim();
        String alamat = txtAlamat.getText().trim();
        
        // Validasi Nama
        if (nama.isEmpty()) {
            showError("Nama tidak boleh kosong!");
            txtNama.requestFocus();
            return;
        }
        
        // Validasi Username
        if (username.isEmpty()) {
            showError("Username tidak boleh kosong!");
            txtUsername.requestFocus();
            return;
        }
        if (username.length() < 4) {
            showError("Username minimal 4 karakter!");
            txtUsername.requestFocus();
            return;
        }
        
        // Validasi Password minimal 8 karakter
        if (password.isEmpty()) {
            showError("Password tidak boleh kosong!");
            txtPassword.requestFocus();
            return;
        }
        if (password.length() < 8) {
            showError("Password minimal 8 karakter!");
            txtPassword.requestFocus();
            return;
        }
        
        // Validasi Konfirmasi Password
        if (!password.equals(confirmPassword)) {
            showError("Password dan konfirmasi password tidak sama!");
            txtConfirmPassword.requestFocus();
            return;
        }
        
        // Validasi Role
        if (role == null || role.equals("-- Pilih Role --")) {
            showError("Pilih role terlebih dahulu!");
            cmbRole.requestFocus();
            return;
        }
        
        // Validasi No HP (opsional tapi jika diisi harus valid)
        if (!noHp.isEmpty() && !noHp.matches("^[0-9+\\-]{10,15}$")) {
            showError("Format nomor HP tidak valid! (10-15 digit)");
            txtNoHp.requestFocus();
            return;
        }
        
        // Cek username unik
        if (registerController.isUsernameExists(username)) {
            showError("Username '" + username + "' sudah digunakan! Pilih username lain.");
            txtUsername.requestFocus();
            txtUsername.selectAll();
            return;
        }
        
        // Proses register
        boolean success = registerController.register(nama, username, password, role, noHp, alamat, selectedPhotoPath);
        
        if (success) {
            JOptionPane.showMessageDialog(this, 
                "Registrasi berhasil!\nSilakan login dengan akun baru Anda.", 
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
            openLogin();
        } else {
            showError("Registrasi gagal! Silakan coba lagi.");
        }
    }
    
    private void doReset() {
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtConfirmPassword.setText("");
        cmbRole.setSelectedIndex(0);
        txtNoHp.setText("");
        txtAlamat.setText("");
        lblPhotoPath.setText("Belum ada foto dipilih");
        selectedPhotoPath = "";
        txtNama.requestFocus();
    }
    
    private void browsePhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Pilih Foto Profil");
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
            "Image Files (*.jpg, *.png, *.gif)", "jpg", "jpeg", "png", "gif");
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedPhotoPath = selectedFile.getAbsolutePath();
            lblPhotoPath.setText(selectedFile.getName());
            lblPhotoPath.setForeground(AppConstants.SUCCESS);
        }
    }
    
    private void toggleShowPassword() {
        passwordVisible = chkShowPassword.isSelected();
        if (passwordVisible) {
            txtPassword.setEchoChar((char) 0);
            txtConfirmPassword.setEchoChar((char) 0);
        } else {
            txtPassword.setEchoChar('\u2022');
            txtConfirmPassword.setEchoChar('\u2022');
        }
    }
    
    private void openLogin() {
        new LoginForm().setVisible(true);
        dispose();
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validasi Error", JOptionPane.ERROR_MESSAGE);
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
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPasswordLabel = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        lblConfirmPassword = new javax.swing.JLabel();
        txtConfirmPassword = new javax.swing.JPasswordField();
        chkShowPassword = new javax.swing.JCheckBox();
        lblRole = new javax.swing.JLabel();
        cmbRole = new javax.swing.JComboBox<>();
        lblNoHp = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        lblAlamat = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtAlamat = new javax.swing.JTextArea();
        lblFotoProfil = new javax.swing.JLabel();
        btnBrowsePhoto = new javax.swing.JButton();
        lblPhotoPath = new javax.swing.JLabel();
        panelButtons = new javax.swing.JPanel();
        btnRegister = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("CoffeePOS - Register");
        setResizable(false);

        panelMain.setBackground(new java.awt.Color(248, 245, 242));
        panelMain.setPreferredSize(new java.awt.Dimension(550, 720));

        panelHeader.setBackground(new java.awt.Color(62, 39, 35));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("Register");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(200, 159, 101));
        lblSubtitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubtitle.setText("Buat akun baru untuk mengakses CoffeePOS");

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

        lblNama.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNama.setForeground(new java.awt.Color(62, 39, 35));
        lblNama.setText("Nama Lengkap *");

        txtNama.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNama.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        lblUsername.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblUsername.setForeground(new java.awt.Color(62, 39, 35));
        lblUsername.setText("Username *");

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtUsername.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        lblPasswordLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPasswordLabel.setForeground(new java.awt.Color(62, 39, 35));
        lblPasswordLabel.setText("Password * (min. 8 karakter)");

        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        lblConfirmPassword.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblConfirmPassword.setForeground(new java.awt.Color(62, 39, 35));
        lblConfirmPassword.setText("Konfirmasi Password *");

        txtConfirmPassword.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtConfirmPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        chkShowPassword.setBackground(new java.awt.Color(248, 245, 242));
        chkShowPassword.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        chkShowPassword.setText("Show Password");
        chkShowPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkShowPasswordActionPerformed(evt);
            }
        });

        lblRole.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblRole.setForeground(new java.awt.Color(62, 39, 35));
        lblRole.setText("Role *");

        cmbRole.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Pilih Role --", "Admin", "Kasir", "Manager" }));

        lblNoHp.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNoHp.setForeground(new java.awt.Color(62, 39, 35));
        lblNoHp.setText("Nomor HP");

        txtNoHp.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNoHp.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        lblAlamat.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAlamat.setForeground(new java.awt.Color(62, 39, 35));
        lblAlamat.setText("Alamat");

        txtAlamat.setColumns(20);
        txtAlamat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtAlamat.setLineWrap(true);
        txtAlamat.setRows(3);
        txtAlamat.setWrapStyleWord(true);
        txtAlamat.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));
        jScrollPane1.setViewportView(txtAlamat);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200, 159, 101)));

        lblFotoProfil.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFotoProfil.setForeground(new java.awt.Color(62, 39, 35));
        lblFotoProfil.setText("Foto Profil");

        btnBrowsePhoto.setBackground(new java.awt.Color(200, 159, 101));
        btnBrowsePhoto.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        btnBrowsePhoto.setForeground(new java.awt.Color(255, 255, 255));
        btnBrowsePhoto.setText("Browse...");
        btnBrowsePhoto.setBorderPainted(false);
        btnBrowsePhoto.setFocusPainted(false);
        btnBrowsePhoto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBrowsePhotoActionPerformed(evt);
            }
        });

        lblPhotoPath.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblPhotoPath.setForeground(new java.awt.Color(150, 150, 150));
        lblPhotoPath.setText("Belum ada foto dipilih");

        javax.swing.GroupLayout panelFormLayout = new javax.swing.GroupLayout(panelForm);
        panelForm.setLayout(panelFormLayout);
        panelFormLayout.setHorizontalGroup(
            panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblNama)
                    .addComponent(txtNama, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(lblPasswordLabel)
                    .addComponent(txtPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(lblRole)
                    .addComponent(cmbRole, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblAlamat)
                    .addComponent(jScrollPane1))
                .addGap(20, 20, 20)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(lblConfirmPassword)
                    .addComponent(txtConfirmPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(chkShowPassword)
                    .addComponent(lblNoHp)
                    .addComponent(txtNoHp, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(lblFotoProfil)
                    .addGroup(panelFormLayout.createSequentialGroup()
                        .addComponent(btnBrowsePhoto, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(lblPhotoPath, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(30, 30, 30))
        );
        panelFormLayout.setVerticalGroup(
            panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNama)
                    .addComponent(lblUsername))
                .addGap(6, 6, 6)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPasswordLabel)
                    .addComponent(lblConfirmPassword))
                .addGap(6, 6, 6)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtConfirmPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addComponent(chkShowPassword)
                .addGap(12, 12, 12)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRole)
                    .addComponent(lblNoHp))
                .addGap(6, 6, 6)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAlamat)
                    .addComponent(lblFotoProfil))
                .addGap(6, 6, 6)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelFormLayout.createSequentialGroup()
                        .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnBrowsePhoto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPhotoPath))))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        panelButtons.setBackground(new java.awt.Color(248, 245, 242));

        btnRegister.setBackground(new java.awt.Color(111, 78, 55));
        btnRegister.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRegister.setForeground(new java.awt.Color(255, 255, 255));
        btnRegister.setText("REGISTER");
        btnRegister.setBorderPainted(false);
        btnRegister.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRegister.setFocusPainted(false);
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });

        btnReset.setBackground(new java.awt.Color(249, 168, 37));
        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnReset.setForeground(new java.awt.Color(255, 255, 255));
        btnReset.setText("RESET");
        btnReset.setBorderPainted(false);
        btnReset.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnReset.setFocusPainted(false);
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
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
                .addGap(30, 30, 30)
                .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );
        panelButtonsLayout.setVerticalGroup(
            panelButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelButtonsLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15))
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

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        doRegister();
    }//GEN-LAST:event_btnRegisterActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        doReset();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        openLogin();
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnBrowsePhotoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBrowsePhotoActionPerformed
        browsePhoto();
    }//GEN-LAST:event_btnBrowsePhotoActionPerformed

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
            java.util.logging.Logger.getLogger(RegisterForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RegisterForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnBrowsePhoto;
    private javax.swing.JButton btnRegister;
    private javax.swing.JButton btnReset;
    private javax.swing.JCheckBox chkShowPassword;
    private javax.swing.JComboBox<String> cmbRole;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblConfirmPassword;
    private javax.swing.JLabel lblFotoProfil;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNoHp;
    private javax.swing.JLabel lblPasswordLabel;
    private javax.swing.JLabel lblPhotoPath;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel panelButtons;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelMain;
    private javax.swing.JTextArea txtAlamat;
    private javax.swing.JPasswordField txtConfirmPassword;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNoHp;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
