package coffeepos.controller;

import coffeepos.dao.UserDao;
import coffeepos.entity.User;
import coffeepos.utils.PasswordHelper;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Register Controller
 * Menghandle logic registrasi user baru
 * 
 * Validasi:
 * - Username unik (cek ke database)
 * - Password minimal 8 karakter
 * - Password dan konfirmasi harus sama
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class RegisterController {
    
    private UserDao userDao;
    private static final String PHOTO_DIR = "photos/profiles/";
    
    public RegisterController() {
        this.userDao = new UserDao();
        
        // Buat direktori foto jika belum ada
        File photoDir = new File(PHOTO_DIR);
        if (!photoDir.exists()) {
            photoDir.mkdirs();
        }
    }
    
    /**
     * Cek apakah username sudah ada di database
     * @param username Username yang akan dicek
     * @return true jika username sudah ada
     */
    public boolean isUsernameExists(String username) {
        return userDao.isUsernameExists(username);
    }
    
    /**
     * Proses registrasi user baru
     * @param nama Nama lengkap
     * @param username Username (unik)
     * @param password Password (plain text, akan di-hash)
     * @param role Role user (Admin/Kasir/Manager)
     * @param noHp Nomor HP
     * @param alamat Alamat
     * @param photoPath Path foto profil (dari file chooser)
     * @return true jika registrasi berhasil
     */
    public boolean register(String nama, String username, String password, 
                           String role, String noHp, String alamat, String photoPath) {
        
        // Hash password
        String hashedPassword = PasswordHelper.hashPassword(password);
        if (hashedPassword == null) {
            System.err.println("[RegisterController] Failed to hash password");
            return false;
        }
        
        // Copy foto profil jika ada
        String savedPhotoPath = "";
        if (photoPath != null && !photoPath.isEmpty()) {
            savedPhotoPath = savePhoto(photoPath, username);
        }
        
        // Buat entity user
        User user = new User();
        user.setNama(nama);
        user.setUsername(username);
        user.setPassword(hashedPassword);
        user.setRole(role);
        user.setNoHp(noHp);
        user.setAlamat(alamat);
        user.setFotoProfil(savedPhotoPath);
        
        // Insert ke database
        boolean success = userDao.insert(user);
        
        if (success) {
            System.out.println("[RegisterController] User registered: " + username + " (" + role + ")");
        } else {
            System.err.println("[RegisterController] Registration failed for: " + username);
        }
        
        return success;
    }
    
    /**
     * Simpan foto profil ke direktori lokal
     * @param sourcePath Path file asli
     * @param username Username untuk penamaan file
     * @return Path file yang disimpan
     */
    private String savePhoto(String sourcePath, String username) {
        try {
            File sourceFile = new File(sourcePath);
            if (!sourceFile.exists()) {
                return "";
            }
            
            // Ambil ekstensi file
            String fileName = sourceFile.getName();
            String extension = fileName.substring(fileName.lastIndexOf("."));
            
            // Buat nama file baru: username_timestamp.ext
            String newFileName = username + "_" + System.currentTimeMillis() + extension;
            
            // Copy file
            Path destination = Paths.get(PHOTO_DIR + newFileName);
            Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("[RegisterController] Photo saved: " + newFileName);
            return destination.toString();
            
        } catch (IOException e) {
            System.err.println("[RegisterController] Error saving photo: " + e.getMessage());
            return "";
        }
    }
    
    /**
     * Validasi format password
     * @param password Password yang akan divalidasi
     * @return true jika valid (min 8 karakter)
     */
    public boolean isPasswordValid(String password) {
        return password != null && password.length() >= 8;
    }
    
    /**
     * Validasi password match
     * @param password Password
     * @param confirmPassword Konfirmasi password
     * @return true jika sama
     */
    public boolean isPasswordMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }
}
