package coffeepos.model;

import coffeepos.dao.SettingDao;
import coffeepos.entity.Setting;

public class SettingModel {
    private final SettingDao dao = new SettingDao();
    public Setting load() { return dao.findFirst(); }
    public boolean save(Setting setting) { return dao.update(setting); }
}
