package coffeepos.dao;

import coffeepos.config.DatabaseConnection;
import coffeepos.entity.DashboardSummary;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DashboardDao {
    private final Connection connection;
    public DashboardDao() { connection = DatabaseConnection.getInstance().getConnection(); }

    public DashboardSummary getSummary() {
        DashboardSummary summary = new DashboardSummary();
        if (connection == null) return summary;
        summary.setTotalProduk(count("SELECT COUNT(*) FROM produk WHERE is_active = 1"));
        summary.setTotalPegawai(count("SELECT COUNT(*) FROM pegawai WHERE is_active = 1"));
        summary.setTotalPenjualanHariIni(count("SELECT COUNT(*) FROM orders WHERE DATE(tanggal_order) = CURDATE() AND status_order <> 'Batal'"));
        String sql = "SELECT COALESCE(SUM(total),0) FROM orders WHERE DATE(tanggal_order) = CURDATE() AND status_order <> 'Batal'";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) summary.setPendapatanHariIni(rs.getBigDecimal(1));
        } catch (SQLException e) { System.err.println("[DashboardDao] Revenue: " + e.getMessage()); }
        return summary;
    }

    private int count(String sql) {
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { System.err.println("[DashboardDao] Count: " + e.getMessage()); return 0; }
    }

    public List<Object[]> getRecentTransactions(int limit) {
        List<Object[]> rows = new ArrayList<>();
        if (connection == null) return rows;
        String sql = "SELECT o.no_order, COALESCE(c.nama_customer,'Umum'), o.total, o.status_order "
                   + "FROM orders o LEFT JOIN customer c ON c.id=o.customer_id "
                   + "ORDER BY o.tanggal_order DESC LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rows.add(new Object[]{rs.getString(1), rs.getString(2), rs.getBigDecimal(3), rs.getString(4)});
            }
        } catch (SQLException e) { System.err.println("[DashboardDao] Recent: " + e.getMessage()); }
        return rows;
    }
}
