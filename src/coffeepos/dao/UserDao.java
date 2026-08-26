package coffeepos.dao;

import coffeepos.config.DatabaseConnection;
import coffeepos.entity.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * User Data Access Object
 * CRUD operations untuk tabel users
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class UserDao {
    
    private Connection connection;
    
    public UserDao() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Insert user baru
     */
    public boolean insert(User user) {
        String sql = "INSERT INTO users (nama, username, password, role, no_hp, alamat, foto_profil) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getNama());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getNoHp());
            ps.setString(6, user.getAlamat());
            ps.setString(7, user.getFotoProfil());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[UserDao] Insert error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Find user by username
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ? AND is_active = 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UserDao] FindByUsername error: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Find user by username and no_hp (for forgot password)
     */
    public User findByUsernameAndPhone(String username, String noHp) {
        String sql = "SELECT * FROM users WHERE username = ? AND no_hp = ? AND is_active = 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, noHp);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UserDao] FindByUsernameAndPhone error: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Update password user
     */
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[UserDao] UpdatePassword error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if username exists
     */
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[UserDao] IsUsernameExists error: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get all users
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE is_active = 1 ORDER BY id ASC";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("[UserDao] FindAll error: " + e.getMessage());
        }
        return users;
    }
    
    /**
     * Map ResultSet to User entity
     */
    private User mapResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setNama(rs.getString("nama"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setNoHp(rs.getString("no_hp"));
        user.setAlamat(rs.getString("alamat"));
        user.setFotoProfil(rs.getString("foto_profil"));
        user.setRememberToken(rs.getString("remember_token"));
        user.setIsActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }
}
