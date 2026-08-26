package coffeepos.model;

import coffeepos.dao.UserDao;
import coffeepos.entity.User;
import java.util.List;

/**
 * User Model
 * Business logic layer untuk User
 * 
 * @author CoffeePOS
 * @version 1.0
 */
public class UserModel {
    
    private UserDao userDao;
    
    public UserModel() {
        this.userDao = new UserDao();
    }
    
    public boolean addUser(User user) {
        return userDao.insert(user);
    }
    
    public User getUserByUsername(String username) {
        return userDao.findByUsername(username);
    }
    
    public User getUserByUsernameAndPhone(String username, String noHp) {
        return userDao.findByUsernameAndPhone(username, noHp);
    }
    
    public boolean changePassword(int userId, String newPassword) {
        return userDao.updatePassword(userId, newPassword);
    }
    
    public boolean isUsernameExists(String username) {
        return userDao.isUsernameExists(username);
    }
    
    public List<User> getAllUsers() {
        return userDao.findAll();
    }
}
