package model;

public class User {
    private int id;
    private String username;
    private String password;
    private String role; // "ADMIN" or "CUSTOMER"
    private double walletBalance;

    public User(int id, String username, String password, String role, double walletBalance) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.walletBalance = walletBalance;
    }

    public int getId(){ 
        return id;
    }
    public String getUsername(){ 
        return username; 
    }
    public String getPassword(){ 
        return password;
    }
    public String getRole(){ 
        return role;
    }
    public boolean isAdmin(){ 
        return "ADMIN".equals(role);
    }
    public double getWalletBalance(){ 
        return walletBalance;
    }
    public void setWalletBalance(double walletBalance){ 
        this.walletBalance = walletBalance;
    }
}
