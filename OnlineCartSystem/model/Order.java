package model;

import java.sql.Timestamp;

public class Order {
    private int id;
    private int userId;
    private double totalAmount;
    private Timestamp orderDate;

    public Order(int id, int userId, double totalAmount, Timestamp orderDate) {
        this.id = id;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.orderDate = orderDate;
    }

    public int getId(){
        return id;
    }
    public int getUserId(){
        return userId;
    }
    public double getTotalAmount(){ 
        return totalAmount;
    }
    public Timestamp getOrderDate(){
        return orderDate;
    }
}
