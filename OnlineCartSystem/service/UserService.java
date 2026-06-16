package service;

import dao.UserDAO;
import model.User;

public class UserService {
    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public User login(String username, String password) {
        return userDAO.login(username, password);
    }

    public boolean register(String username, String password) {
        return userDAO.register(username, password);
    }

    public boolean addMoney(int userId, double amount) {
        if (amount <= 0) return false;
        return userDAO.updateWallet(userId, amount);
    }
}
