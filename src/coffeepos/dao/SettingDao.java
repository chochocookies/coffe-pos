package coffeepos.dao;

import coffeepos.config.DatabaseConnection;
import coffeepos.entity.Setting;
import java.sql.*;

public class SettingDao {
    private final Connection connection = DatabaseConnection.getInstance().getConnection();

    public Setting findFirst() {
        if (connection == null) return new Setting();
        String sql = "SELECT * FROM pengaturan ORDER BY id ASC LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return map(rs);
        } catch (SQLException e) { System.err.println("[SettingDao] Find: " + e.getMessage()); }
        return new Setting();
    }

    public boolean update(Setting setting) {
        if (connection == null) return false;
        String sql = "UPDATE pengaturan SET nama_cafe=?, alamat_cafe=?, telepon_cafe=?, logo_cafe=?, printer_name=?, tema=?, pajak_persen=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, setting.getNamaCafe());
            ps.setString(2, setting.getAlamatCafe());
            ps.setString(3, setting.getTeleponCafe());
            ps.setString(4, setting.getLogoCafe());
            ps.setString(5, setting.getPrinterName());
            ps.setString(6, setting.getTema());
            ps.setDouble(7, setting.getPajakPersen());
            ps.setInt(8, setting.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[SettingDao] Update: " + e.getMessage()); return false; }
    }

    private Setting map(ResultSet rs) throws SQLException {
        Setting s = new Setting();
        s.setId(rs.getInt("id")); s.setNamaCafe(rs.getString("nama_cafe"));
        s.setAlamatCafe(rs.getString("alamat_cafe")); s.setTeleponCafe(rs.getString("telepon_cafe"));
        s.setLogoCafe(rs.getString("logo_cafe")); s.setPrinterName(rs.getString("printer_name"));
        s.setTema(rs.getString("tema")); s.setPajakPersen(rs.getDouble("pajak_persen"));
        return s;
    }
}
