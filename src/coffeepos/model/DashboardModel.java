package coffeepos.model;

import coffeepos.dao.DashboardDao;
import coffeepos.entity.DashboardSummary;
import java.util.List;

public class DashboardModel {
    private final DashboardDao dashboardDao = new DashboardDao();
    public DashboardSummary getSummary() { return dashboardDao.getSummary(); }
    public List<Object[]> getRecentTransactions(int limit) { return dashboardDao.getRecentTransactions(limit); }
}
