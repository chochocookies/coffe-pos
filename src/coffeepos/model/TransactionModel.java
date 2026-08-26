package coffeepos.model;
import coffeepos.dao.*; import coffeepos.entity.*; import java.util.*;
public class TransactionModel { private final OrderDao orderDao=new OrderDao(); private final PaymentDao paymentDao=new PaymentDao(); public int saveOrder(Order o){return orderDao.insert(o);} public boolean savePayment(Payment p){return paymentDao.insert(p);} public List<Object[]> history(String key){return orderDao.findHistory(key);} public List<Object[]> searchProduk(String key){return orderDao.searchProduk(key);} }
