package coffeepos.service;

import coffeepos.entity.User;

/**
 * Authentication Service
 * Menyimpan state user yang sedang login
 * Singleton Pattern
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class AuthService {
    
    private static AuthService instance;
    private User currentUser;
    private boolean isLoggedIn;
    
    private AuthService() {
        this.isLoggedIn = false;
    }
    
    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }
    
    public void login(User user) {
        this.currentUser = user;
        this.isLoggedIn = true;
        System.out.println("[Auth] User logged in: " + user.getUsername());
    }
    
    public void logout() {
        System.out.println("[Auth] User logged out: " + (currentUser != null ? currentUser.getUsername() : "null"));
        this.currentUser = null;
        this.isLoggedIn = false;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
    
    public String getCurrentUserName() {
        return currentUser != null ? currentUser.getNama() : "Guest";
    }
    
    public String getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole() : "";
    }
}
