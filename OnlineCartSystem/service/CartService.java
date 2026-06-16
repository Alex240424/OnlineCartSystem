package service;

import dao.CartDAO;
import dao.ProductDAO;
import model.CartItem;
import model.Product;

import java.util.List;

public class CartService {
    private CartDAO cartDAO;
    private ProductDAO productDAO;

    public CartService() {
        this.cartDAO = new CartDAO();
        this.productDAO = new ProductDAO();
    }

    public void displayProducts() {
        List<Product> products = productDAO.getAllProducts();
        System.out.println("\n--- Available Products ---");
        for (Product p : products) {
            System.out.printf("ID: %d | %s | ₹%.2f | Stock: %d\n", 
                p.getId(), p.getName(), p.getPrice(), p.getStock());
        }
    }

    public boolean addToCart(int userId, int productId, int quantity) {
        Product p = productDAO.getProductById(productId);
        if (p == null) {
            System.out.println("Product not found.");
            return false;
        }
        if (p.getStock() < quantity) {
            System.out.println("Insufficient stock!");
            return false;
        }
        return cartDAO.addItemToCart(userId, productId, quantity);
    }

    public void viewCart(int userId) {
        List<CartItem> items = cartDAO.getCartItems(userId);
        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        System.out.println("\n--- Your Cart ---");
        double total = 0;
        for (CartItem item : items) {
            double itemTotal = item.getQuantity() * item.getProduct().getPrice();
            total += itemTotal;
            System.out.printf("%s - Qty: %d - Subtotal: ₹%.2f\n", 
                item.getProduct().getName(), item.getQuantity(), itemTotal);
        }
        System.out.printf("Total Amount: ₹%.2f\n", total);
    }
}
