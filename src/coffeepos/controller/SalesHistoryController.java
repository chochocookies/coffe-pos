package coffeepos.controller;
import coffeepos.model.TransactionModel; import java.util.List;
public class SalesHistoryController {private final TransactionModel model=new TransactionModel(); public List<Object[]> search(String key){return model.history(key);} }
