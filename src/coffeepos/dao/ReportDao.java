package coffeepos.dao;

import coffeepos.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Sumber data untuk Laporan (PDF via OpenPDF). Query di sini setara dengan
 * yang sebelumnya tertanam di masing-masing file report/templates/*.jrxml
 * (peninggalan pendekatan JasperReports), supaya hasil laporan tetap sama
 * meski mesin cetaknya berbeda.
 */
public class ReportDao {

    private final Connection c = DatabaseConnection.getInstance().getConnection();

    /** kode_produk, nama_produk, nama_kategori, harga, stok, satuan */
    public List<Object[]> produk() {
        List<Object[]> a = new ArrayList<>();
        if (c == null) return a;
        String s = "SELECT p.kode_produk,p.nama_produk,k.nama_kategori,p.harga,p.stok,p.satuan " +
                "FROM produk p JOIN kategori k ON k.id=p.kategori_id WHERE p.is_active=1 ORDER BY p.nama_produk";
        try (PreparedStatement p = c.prepareStatement(s); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                a.add(new Object[]{r.getString(1), r.getString(2), r.getString(3), r.getBigDecimal(4), r.getInt(5), r.getString(6)});
            }
        } catch (SQLException e) {
            System.err.println("[ReportDao] produk: " + e.getMessage());
        }
        return a;
    }

    /** nama, jabatan, no_hp, alamat, gaji, tanggal_masuk */
    public List<Object[]> pegawai() {
        List<Object[]> a = new ArrayList<>();
        if (c == null) return a;
        String s = "SELECT nama,jabatan,no_hp,alamat,gaji,tanggal_masuk FROM pegawai WHERE is_active=1 ORDER BY nama";
        try (PreparedStatement p = c.prepareStatement(s); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                a.add(new Object[]{r.getString(1), r.getString(2), r.getString(3), r.getString(4), r.getBigDecimal(5), r.getDate(6)});
            }
        } catch (SQLException e) {
            System.err.println("[ReportDao] pegawai: " + e.getMessage());
        }
        return a;
    }

    /** no_order, tanggal_order, customer, tipe_order, total, status_order */
    public List<Object[]> penjualan(Date from, Date to) {
        List<Object[]> a = new ArrayList<>();
        if (c == null) return a;
        String s = "SELECT o.no_order,o.tanggal_order,COALESCE(c.nama_customer,'Umum') customer,o.tipe_order,o.total,o.status_order " +
                "FROM orders o LEFT JOIN customer c ON c.id=o.customer_id " +
                "WHERE DATE(o.tanggal_order) BETWEEN ? AND ? ORDER BY o.tanggal_order DESC";
        try (PreparedStatement p = c.prepareStatement(s)) {
            p.setDate(1, from);
            p.setDate(2, to);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    a.add(new Object[]{r.getString(1), r.getTimestamp(2), r.getString(3), r.getString(4), r.getBigDecimal(5), r.getString(6)});
                }
            }
        } catch (SQLException e) {
            System.err.println("[ReportDao] penjualan: " + e.getMessage());
        }
        return a;
    }

    /** Direkap per tanggal (bukan per transaksi): tanggal, jumlah_transaksi, total_pendapatan. Order batal tidak dihitung. */
    public List<Object[]> pendapatanHarian(Date from, Date to) {
        List<Object[]> a = new ArrayList<>();
        if (c == null) return a;
        String s = "SELECT DATE(tanggal_order) tgl, COUNT(*) jumlah, SUM(total) pendapatan " +
                "FROM orders WHERE DATE(tanggal_order) BETWEEN ? AND ? AND status_order<>'Batal' " +
                "GROUP BY DATE(tanggal_order) ORDER BY tgl DESC";
        try (PreparedStatement p = c.prepareStatement(s)) {
            p.setDate(1, from);
            p.setDate(2, to);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    a.add(new Object[]{r.getDate(1), r.getInt(2), r.getBigDecimal(3)});
                }
            }
        } catch (SQLException e) {
            System.err.println("[ReportDao] pendapatanHarian: " + e.getMessage());
        }
        return a;
    }
}
