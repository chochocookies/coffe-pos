package coffeepos.controller;

import coffeepos.config.DatabaseConnection;
import coffeepos.utils.AppConstants;

/**
 * Splash Controller
 * Menghandle logic splash screen (loading, cek koneksi, dll)
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class SplashController {
    
    /**
     * Cek koneksi database saat loading
     * @return true jika database terkoneksi
     */
    public boolean checkDatabaseConnection() {
        return DatabaseConnection.testConnection();
    }
    
    /**
     * Get app name
     */
    public String getAppName() {
        return AppConstants.APP_NAME;
    }
    
    /**
     * Get app version
     */
    public String getAppVersion() {
        return AppConstants.APP_VERSION;
    }
    
    /**
     * Get app subtitle
     */
    public String getAppSubtitle() {
        return AppConstants.APP_SUBTITLE;
    }
    
    /**
     * Initialize application resources
     * Dipanggil saat splash screen loading
     */
    public void initializeApp() {
        System.out.println("[SplashController] Initializing " + AppConstants.APP_NAME + " v" + AppConstants.APP_VERSION);
        System.out.println("[SplashController] " + AppConstants.APP_SUBTITLE);
    }
}
