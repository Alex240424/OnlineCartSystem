package dao;

import db.DBConnection;
import model.CartItem;
import model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    private Connection conn;

    public CartDAO() {
        this.conn = DBConnection.getConnection();
    }

    public int getOrCreateCart(int userId) {
        // Find cart
        String sql = "SELECT id FROM Carts WHERE user_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } 
        catch (SQLException e) { 
            e.printStackTrace();
        }

        // Create if not exists
        String createSql = "INSERT INTO Carts (user_id) VALUES (?)";
        try (PreparedStatement stmt = conn.prepareStatement(createSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean addItemToCart(int userId, int productId, int quantity) {
        int cartId = getOrCreateCart(userId);
        if (cartId == -1) return false;

        String sql = "INSERT INTO CartItems (cart_id, product_id, quantity) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE quantity = quantity + ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartId);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantity);
            stmt.setInt(4, quantity);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<CartItem> getCartItems(int userId) {
        List<CartItem> items = new ArrayList<>();
        int cartId = getOrCreateCart(userId);
        
        String sql = "SELECT ci.quantity, p.id, p.name, p.price, p.stock " +
                     "FROM CartItems ci JOIN Products p ON ci.product_id = p.id " +
                     "WHERE ci.cart_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Product product = new Product(rs.getInt("id"), rs.getString("name"),
                                              rs.getDouble("price"), rs.getInt("stock"));
                items.add(new CartItem(cartId, product, rs.getInt("quantity")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public void clearCart(int userId) {
        int cartId = getOrCreateCart(userId);
        String sql = "DELETE FROM CartItems WHERE cart_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
