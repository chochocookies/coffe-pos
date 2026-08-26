package coffeepos.entity;

public class Setting {
    private int id;
    private String namaCafe;
    private String alamatCafe;
    private String teleponCafe;
    private String logoCafe;
    private String printerName;
    private String tema;
    private double pajakPersen;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNamaCafe() { return namaCafe; }
    public void setNamaCafe(String namaCafe) { this.namaCafe = namaCafe; }
    public String getAlamatCafe() { return alamatCafe; }
    public void setAlamatCafe(String alamatCafe) { this.alamatCafe = alamatCafe; }
    public String getTeleponCafe() { return teleponCafe; }
    public void setTeleponCafe(String teleponCafe) { this.teleponCafe = teleponCafe; }
    public String getLogoCafe() { return logoCafe; }
    public void setLogoCafe(String logoCafe) { this.logoCafe = logoCafe; }
    public String getPrinterName() { return printerName; }
    public void setPrinterName(String printerName) { this.printerName = printerName; }
    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }
    public double getPajakPersen() { return pajakPersen; }
    public void setPajakPersen(double pajakPersen) { this.pajakPersen = pajakPersen; }
}
