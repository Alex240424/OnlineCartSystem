package service;

import dao.CartDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import db.DBConnection;
import model.CartItem;
import model.Order;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class OrderService {
    private CartDAO cartDAO;
    private OrderDAO orderDAO;
    private ProductDAO productDAO;

    public OrderService() {
        this.cartDAO = new CartDAO();
        this.orderDAO = new OrderDAO();
        this.productDAO = new ProductDAO();
    }

    public boolean checkout(int userId) {
        List<CartItem> items = cartDAO.getCartItems(userId);
        if (items.isEmpty()) {
            System.out.println("Cart is empty. Cannot checkout.");
            return false;
        }

        double totalAmount = 0;
        for (CartItem item : items) {
            totalAmount += item.getQuantity() * item.getProduct().getPrice();
        }

        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false); // Start Transaction

            // Check wallet balance
            String walletSql = "SELECT wallet_balance FROM Users WHERE id = ? FOR UPDATE";
            double balance = 0;
            try (java.sql.PreparedStatement stmt = conn.prepareStatement(walletSql)) {
                stmt.setInt(1, userId);
                java.sql.ResultSet rs = stmt.executeQuery();
                if (rs.next()) balance = rs.getDouble("wallet_balance");
            }
            if (balance < totalAmount) {
                System.out.println("Insufficient wallet balance. Please add money to your wallet.");
                conn.rollback();
                return false;
            }

            // Deduct wallet
            String deductSql = "UPDATE Users SET wallet_balance = wallet_balance - ? WHERE id = ?";
            try (java.sql.PreparedStatement stmt = conn.prepareStatement(deductSql)) {
                stmt.setDouble(1, totalAmount);
                stmt.setInt(2, userId);
                stmt.executeUpdate();
            }

            // Create Order
            int orderId = orderDAO.createOrder(userId, totalAmount);

            // Add OrderItems and Update Stock
            for (CartItem item : items) {
                int pId = item.getProduct().getId();
                int qty = item.getQuantity();
                
                // Update stock (fails if insufficient stock)
                if (!productDAO.updateStock(pId, -qty)) {
                    throw new SQLException("Insufficient stock for product ID: " + pId);
                }
                
                orderDAO.addOrderItem(orderId, pId, qty, item.getProduct().getPrice());
            }

            // Clear Cart
            cartDAO.clearCart(userId);

            conn.commit(); // Commit Transaction
            System.out.printf("Checkout successful! Order ID: %d | Total: ₹%.2f\n", orderId, totalAmount);
            return true;

        } catch (SQLException e) {
            System.out.println("Checkout failed. Rolling back... " + e.getMessage());
            try {
                conn.rollback();
            } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public void viewUserOrders(int userId) {
        List<Order> orders = orderDAO.getOrdersByUser(userId);
        if (orders.isEmpty()) {
            System.out.println("No past orders found.");
            return;
        }
        System.out.println("\n--- Your Orders ---");
        for (Order o : orders) {
            System.out.printf("Order ID: %d | Date: %s | Total: ₹%.2f\n", 
                o.getId(), o.getOrderDate().toString(), o.getTotalAmount());
            
            List<model.OrderItem> items = orderDAO.getOrderItems(o.getId());
            for (model.OrderItem item : items) {
                System.out.printf("   - %s x%d (@ ₹%.2f each)\n", 
                    item.getProductName(), item.getQuantity(), item.getPrice());
            }
            System.out.println(); // Blank line for spacing
        }
    }
}
