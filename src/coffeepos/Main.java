package coffeepos;

import coffeepos.config.AppTheme;
import coffeepos.view.splash.SplashForm;

/**
 * Main Entry Point
 * CoffeePOS - Cafe Management System
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class Main {
    
    public static void main(String[] args) {
        // Tema: FlatLaf + palet warna CoffeePOS (lihat AppTheme.java)
        AppTheme.apply();
        
        // Launch Splash Screen
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SplashForm().setVisible(true);
            }
        });
    }
}
