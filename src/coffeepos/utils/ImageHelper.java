package coffeepos.utils;

import java.awt.Image;
import javax.swing.ImageIcon;

/**
 * Image Helper Utility
 * Membantu load dan resize gambar/icon
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class ImageHelper {
    
    /**
     * Load icon dari resources
     * @param path Path relatif dari classpath
     * @return ImageIcon atau null jika tidak ditemukan
     */
    public static ImageIcon loadIcon(String path) {
        try {
            java.net.URL url = ImageHelper.class.getResource(path);
            if (url != null) {
                return new ImageIcon(url);
            } else {
                System.err.println("[ImageHelper] Icon not found: " + path);
                return null;
            }
        } catch (Exception e) {
            System.err.println("[ImageHelper] Error loading icon: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Load dan resize icon
     * @param path Path relatif dari classpath
     * @param width Lebar target
     * @param height Tinggi target
     * @return ImageIcon yang sudah di-resize
     */
    public static ImageIcon loadIcon(String path, int width, int height) {
        ImageIcon icon = loadIcon(path);
        if (icon != null) {
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
        return null;
    }
    
    /**
     * Resize ImageIcon yang sudah ada
     * @param icon ImageIcon sumber
     * @param width Lebar target
     * @param height Tinggi target
     * @return ImageIcon yang sudah di-resize
     */
    public static ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        if (icon != null) {
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
        return null;
    }
}
