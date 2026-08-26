package coffeepos.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Password Helper
 * Utility untuk hashing password
 * Menggunakan SHA-256 + Salt sebagai alternatif BCrypt
 * (BCrypt membutuhkan library external jBCrypt)
 * 
 * Untuk production, tambahkan jbcrypt-0.4.jar ke lib/
 * dan gunakan: BCrypt.hashpw(password, BCrypt.gensalt())
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class PasswordHelper {
    
    private static final int SALT_LENGTH = 16;
    
    /**
     * Hash password dengan SHA-256 + Salt
     * Format: salt$hash
     */
    public static String hashPassword(String password) {
        try {
            // Generate random salt
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);
            String saltStr = Base64.getEncoder().encodeToString(salt);
            
            // Hash password with salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes("UTF-8"));
            String hashStr = Base64.getEncoder().encodeToString(hashedPassword);
            
            return saltStr + "$" + hashStr;
        } catch (Exception e) {
            System.err.println("[PasswordHelper] Hash error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Verify password against hash
     */
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            // Split salt and hash
            String[] parts = storedHash.split("\\$");
            if (parts.length != 2) return false;
            
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            String originalHash = parts[1];
            
            // Hash input password with same salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes("UTF-8"));
            String newHash = Base64.getEncoder().encodeToString(hashedPassword);
            
            return originalHash.equals(newHash);
        } catch (Exception e) {
            System.err.println("[PasswordHelper] Verify error: " + e.getMessage());
            return false;
        }
    }
}
