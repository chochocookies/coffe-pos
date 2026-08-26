package coffeepos.entity;

import java.math.BigDecimal;

public class DashboardSummary {
    private int totalProduk;
    private int totalPegawai;
    private int totalPenjualanHariIni;
    private BigDecimal pendapatanHariIni = BigDecimal.ZERO;

    public int getTotalProduk() { return totalProduk; }
    public void setTotalProduk(int totalProduk) { this.totalProduk = totalProduk; }
    public int getTotalPegawai() { return totalPegawai; }
    public void setTotalPegawai(int totalPegawai) { this.totalPegawai = totalPegawai; }
    public int getTotalPenjualanHariIni() { return totalPenjualanHariIni; }
    public void setTotalPenjualanHariIni(int value) { this.totalPenjualanHariIni = value; }
    public BigDecimal getPendapatanHariIni() { return pendapatanHariIni; }
    public void setPendapatanHariIni(BigDecimal value) { this.pendapatanHariIni = value == null ? BigDecimal.ZERO : value; }
}
