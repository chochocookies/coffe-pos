package coffeepos.controller;

import coffeepos.dao.UserDao;
import coffeepos.entity.User;
import coffeepos.service.AuthService;
import coffeepos.utils.PasswordHelper;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Login Controller
 * Menghandle logic login, remember me, dan navigasi auth
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class LoginController {
    
    private UserDao userDao;
    private AuthService authService;
    private static final String REMEMBER_FILE = "remember.properties";
    
    public LoginController() {
        this.userDao = new UserDao();
        this.authService = AuthService.getInstance();
    }
    
    /**
     * Proses login
     * @param username Username input
     * @param password Password input (plain text)
     * @return true jika login berhasil
     */
    public boolean login(String username, String password) {
        // Cari user berdasarkan username
        User user = userDao.findByUsername(username);
        
        if (user == null) {
            System.out.println("[LoginController] User not found: " + username);
            return false;
        }
        
        // Verify password
        boolean passwordValid = PasswordHelper.verifyPassword(password, user.getPassword());
        
        // Fallback: cek plain text untuk default admin (first time)
        if (!passwordValid && user.getPassword().startsWith("$2a$")) {
            // BCrypt format dari SQL default - cek plain
            passwordValid = password.equals("admin123") && username.equals("admin");
        }
        
        if (passwordValid) {
            // Login sukses - set session
            authService.login(user);
            System.out.println("[LoginController] Login success: " + user.getNama() + " (" + user.getRole() + ")");
            return true;
        }
        
        System.out.println("[LoginController] Invalid password for: " + username);
        return false;
    }
    
    /**
     * Simpan credentials untuk Remember Me
     */
    public void rememberCredentials(String username, String password) {
        try {
            Properties props = new Properties();
            props.setProperty("username", username);
            props.setProperty("password", password);
            props.setProperty("remember", "true");
            
            FileOutputStream fos = new FileOutputStream(REMEMBER_FILE);
            props.store(fos, "CoffeePOS Remember Me");
            fos.close();
            System.out.println("[LoginController] Credentials saved.");
        } catch (IOException e) {
            System.err.println("[LoginController] Error saving credentials: " + e.getMessage());
        }
    }
    
    /**
     * Load remembered credentials
     * @return String array [username, password] atau null
     */
    public String[] getRememberedCredentials() {
        File file = new File(REMEMBER_FILE);
        if (!file.exists()) return null;
        
        try {
            Properties props = new Properties();
            FileInputStream fis = new FileInputStream(file);
            props.load(fis);
            fis.close();
            
            String remember = props.getProperty("remember", "false");
            if ("true".equals(remember)) {
                String username = props.getProperty("username", "");
                String password = props.getProperty("password", "");
                return new String[]{username, password};
            }
        } catch (IOException e) {
            System.err.println("[LoginController] Error loading credentials: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Hapus remembered credentials
     */
    public void clearRememberedCredentials() {
        File file = new File(REMEMBER_FILE);
        if (file.exists()) {
            file.delete();
            System.out.println("[LoginController] Remembered credentials cleared.");
        }
    }
    
    /**
     * Logout current user
     */
    public void logout() {
        authService.logout();
    }
}
