package coffeepos.controller;

import coffeepos.entity.Setting;
import coffeepos.model.SettingModel;

public class SettingController {
    private final SettingModel model = new SettingModel();
    public Setting load() { return model.load(); }
    public boolean save(String nama, String alamat, String telepon, String logo, String printer, String tema, String pajak, int id) {
        if (nama == null || nama.trim().isEmpty()) return false;
        if (pajak == null || pajak.trim().isEmpty()) pajak = "0";
        try {
            double tax = Double.parseDouble(pajak);
            if (tax < 0 || tax > 100) return false;
            Setting s = new Setting(); s.setId(id); s.setNamaCafe(nama.trim()); s.setAlamatCafe(alamat == null ? "" : alamat.trim());
            s.setTeleponCafe(telepon == null ? "" : telepon.trim()); s.setLogoCafe(logo == null ? "" : logo.trim());
            s.setPrinterName(printer == null ? "" : printer.trim()); s.setTema(tema); s.setPajakPersen(tax);
            return model.save(s);
        } catch (NumberFormatException e) { return false; }
    }
}
