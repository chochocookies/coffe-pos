package coffeepos.controller;

import coffeepos.entity.DashboardSummary;
import coffeepos.model.DashboardModel;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class DashboardController {
    private final DashboardModel model = new DashboardModel();
    public DashboardSummary loadSummary() { return model.getSummary(); }
    public List<Object[]> loadRecentTransactions() { return model.getRecentTransactions(8); }
    public String formatCurrency(java.math.BigDecimal value) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        format.setMaximumFractionDigits(0);
        return format.format(value == null ? java.math.BigDecimal.ZERO : value);
    }
}
