package coffeepos.controller;

import coffeepos.dao.UserDao;
import coffeepos.entity.User;
import coffeepos.utils.PasswordHelper;

/**
 * Forgot Password Controller
 * Menghandle logic reset password
 * 
 * Verifikasi menggunakan username + nomor HP
 * Jika cocok, password baru akan di-hash dan disimpan
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class ForgotPasswordController {
    
    // Result codes
    public static final int SUCCESS = 0;
    public static final int USER_NOT_FOUND = 1;
    public static final int PHONE_NOT_MATCH = 2;
    public static final int UPDATE_FAILED = 3;
    public static final int UNKNOWN_ERROR = 4;
    
    private UserDao userDao;
    
    public ForgotPasswordController() {
        this.userDao = new UserDao();
    }
    
    /**
     * Reset password user
     * Verifikasi identitas melalui username + nomor HP
     * 
     * @param username Username user
     * @param noHp Nomor HP terdaftar (untuk verifikasi)
     * @param newPassword Password baru (plain text)
     * @return Result code (SUCCESS, USER_NOT_FOUND, PHONE_NOT_MATCH, UPDATE_FAILED)
     */
    public int resetPassword(String username, String noHp, String newPassword) {
        try {
            // Step 1: Cari user berdasarkan username
            User user = userDao.findByUsername(username);
            
            if (user == null) {
                System.out.println("[ForgotPasswordController] User not found: " + username);
                return USER_NOT_FOUND;
            }
            
            // Step 2: Verifikasi nomor HP
            String storedPhone = user.getNoHp();
            if (storedPhone == null || !storedPhone.equals(noHp)) {
                System.out.println("[ForgotPasswordController] Phone mismatch for: " + username);
                return PHONE_NOT_MATCH;
            }
            
            // Step 3: Hash password baru
            String hashedPassword = PasswordHelper.hashPassword(newPassword);
            if (hashedPassword == null) {
                System.err.println("[ForgotPasswordController] Failed to hash new password");
                return UPDATE_FAILED;
            }
            
            // Step 4: Update password di database
            boolean updated = userDao.updatePassword(user.getId(), hashedPassword);
            
            if (updated) {
                System.out.println("[ForgotPasswordController] Password reset success for: " + username);
                return SUCCESS;
            } else {
                System.err.println("[ForgotPasswordController] Failed to update password for: " + username);
                return UPDATE_FAILED;
            }
            
        } catch (Exception e) {
            System.err.println("[ForgotPasswordController] Error: " + e.getMessage());
            return UNKNOWN_ERROR;
        }
    }
    
    /**
     * Verifikasi apakah user ada dan nomor HP cocok
     * (Bisa digunakan untuk pre-check sebelum menampilkan form password baru)
     * 
     * @param username Username
     * @param noHp Nomor HP
     * @return true jika user ditemukan dan nomor HP cocok
     */
    public boolean verifyIdentity(String username, String noHp) {
        User user = userDao.findByUsernameAndPhone(username, noHp);
        return user != null;
    }
}
