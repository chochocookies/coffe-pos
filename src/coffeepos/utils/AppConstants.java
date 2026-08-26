package coffeepos.utils;

import java.awt.Color;
import java.awt.Font;

/**
 * Application Constants
 * Menyimpan semua konstanta aplikasi (warna, font, path, dll)
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class AppConstants {
    
    // ===== APP INFO =====
    public static final String APP_NAME = "CoffeePOS";
    public static final String APP_SUBTITLE = "Cafe Management System";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_AUTHOR = "CoffeePOS Team";
    
    // ===== THEME COLORS =====
    public static final Color PRIMARY = new Color(111, 78, 55);       // #6F4E37
    public static final Color SECONDARY = new Color(200, 159, 101);   // #C89F65
    public static final Color BACKGROUND = new Color(248, 245, 242);  // #F8F5F2
    public static final Color SIDEBAR = new Color(62, 39, 35);        // #3E2723
    public static final Color BUTTON = new Color(141, 110, 99);       // #8D6E63
    public static final Color SUCCESS = new Color(46, 125, 50);       // #2E7D32
    public static final Color DANGER = new Color(198, 40, 40);        // #C62828
    public static final Color WARNING = new Color(249, 168, 37);      // #F9A825
    public static final Color WHITE = new Color(255, 255, 255);
    public static final Color TEXT_DARK = new Color(33, 33, 33);
    public static final Color TEXT_LIGHT = new Color(255, 255, 255);
    
    // ===== FONTS =====
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 16);
    public static final Font FONT_HEADER = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 14);
    
    // ===== DIMENSIONS =====
    public static final int BORDER_RADIUS = 12;
    public static final int CARD_RADIUS = 15;
    
    // ===== PATHS =====
    public static final String LOGO_PATH = "/coffeepos/assets/logo/";
    
    // ===== SPLASH SETTINGS =====
    public static final int SPLASH_DURATION = 3000; // 3 seconds
    public static final int SPLASH_WIDTH = 600;
    public static final int SPLASH_HEIGHT = 400;
}
