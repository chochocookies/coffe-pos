package coffeepos.helper;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Validation Helper
 * Utility class untuk validasi input form
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class ValidationHelper {
    
    /**
     * Cek apakah string kosong atau null
     */
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
    
    /**
     * Validasi field tidak boleh kosong
     */
    public static boolean validateNotEmpty(Component parent, String value, String fieldName) {
        if (isEmpty(value)) {
            showError(parent, fieldName + " tidak boleh kosong!");
            return false;
        }
        return true;
    }
    
    /**
     * Validasi panjang minimum
     */
    public static boolean validateMinLength(Component parent, String value, int minLength, String fieldName) {
        if (value != null && value.length() < minLength) {
            showError(parent, fieldName + " minimal " + minLength + " karakter!");
            return false;
        }
        return true;
    }
    
    /**
     * Validasi format nomor HP
     */
    public static boolean validatePhone(Component parent, String value) {
        if (!isEmpty(value) && !value.matches("^[0-9+\\-]{10,15}$")) {
            showError(parent, "Format nomor HP tidak valid!");
            return false;
        }
        return true;
    }
    
    /**
     * Validasi password match
     */
    public static boolean validatePasswordMatch(Component parent, String password, String confirm) {
        if (!password.equals(confirm)) {
            showError(parent, "Password dan konfirmasi password tidak sama!");
            return false;
        }
        return true;
    }
    
    /**
     * Tampilkan pesan error
     */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validasi Error", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Tampilkan pesan sukses
     */
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Sukses", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Tampilkan konfirmasi
     */
    public static boolean showConfirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(parent, message, "Konfirmasi", 
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
}
