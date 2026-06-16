package util;

import dao.ProductDAO;
import model.User;
import service.CartService;
import service.OrderService;
import service.UserService;

import java.util.Scanner;

public class Menu {
    private Scanner scanner;
    private UserService userService;
    private CartService cartService;
    private OrderService orderService;
    private ProductDAO productDAO; // For admin tasks
    
    private User loggedInUser = null;

    public Menu() {
        this.scanner = new Scanner(System.in);
        this.userService = new UserService();
        this.cartService = new CartService();
        this.orderService = new OrderService();
        this.productDAO = new ProductDAO();
    }

    public void start() {
        while (true) {
            if (loggedInUser == null) {
                showMainMenu();
            } else if (loggedInUser.isAdmin()) {
                showAdminMenu();
            } else {
                showCustomerMenu();
            }
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== Welcome to Online Cart System ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");
        int choice = Integer.parseInt(scanner.nextLine());

        if (choice == 1) {
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();
            loggedInUser = userService.login(username, password);
            if (loggedInUser == null) {
                System.out.println("Invalid credentials.");
            } else {
                System.out.println("Login successful!");
            }
        } else if (choice == 2) {
            System.out.print("New Username: ");
            String username = scanner.nextLine();
            System.out.print("New Password: ");
            String password = scanner.nextLine();
            if (userService.register(username, password)) {
                System.out.println("Registration successful. You can now login.");
            } else {
                System.out.println("Registration failed. Username may exist.");
            }
        } else if (choice == 3) {
            System.out.println("Goodbye!");
            System.exit(0);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void showCustomerMenu() {
        // Refresh wallet balance to show it
        dao.UserDAO userDAO = new dao.UserDAO();
        User latestUser = userDAO.login(loggedInUser.getUsername(), loggedInUser.getPassword());
        if(latestUser != null) loggedInUser = latestUser;

        System.out.println("\n--- Customer Dashboard (" + loggedInUser.getUsername() + ") ---");
        System.out.printf("Wallet Balance: ₹%.2f\n", loggedInUser.getWalletBalance());
        System.out.println("1. View Products");
        System.out.println("2. Add to Cart");
        System.out.println("3. View Cart");
        System.out.println("4. Checkout");
        System.out.println("5. View Past Orders");
        System.out.println("6. Manage Wallet (Add Money)");
        System.out.println("7. Logout");
        System.out.print("Choice: ");
        int choice = Integer.parseInt(scanner.nextLine());

        switch (choice) {
            case 1:
                cartService.displayProducts();
                break;
            case 2:
                System.out.print("Enter Product ID: ");
                int pId = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter Quantity: ");
                int qty = Integer.parseInt(scanner.nextLine());
                if (cartService.addToCart(loggedInUser.getId(), pId, qty)) {
                    System.out.println("Added to cart successfully.");
                }
                break;
            case 3:
                cartService.viewCart(loggedInUser.getId());
                break;
            case 4:
                orderService.checkout(loggedInUser.getId());
                break;
            case 5:
                orderService.viewUserOrders(loggedInUser.getId());
                break;
            case 6:
                System.out.print("Enter amount to add to wallet: ₹");
                double amount = Double.parseDouble(scanner.nextLine());
                if (userService.addMoney(loggedInUser.getId(), amount)) {
                    System.out.println("Money added successfully!");
                } else {
                    System.out.println("Failed to add money.");
                }
                break;
            case 7:
                loggedInUser = null;
                System.out.println("Logged out.");
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void showAdminMenu() {
        System.out.println("\n--- Admin Dashboard (" + loggedInUser.getUsername() + ") ---");
        System.out.println("1. Add New Product");
        System.out.println("2. Update Product Stock");
        System.out.println("3. View All Products");
        System.out.println("4. Logout");
        System.out.print("Choice: ");
        int choice = Integer.parseInt(scanner.nextLine());

        switch (choice) {
            case 1:
                System.out.print("Product Name: ");
                String name = scanner.nextLine();
                System.out.print("Price: ");
                double price = Double.parseDouble(scanner.nextLine());
                System.out.print("Initial Stock: ");
                int stock = Integer.parseInt(scanner.nextLine());
                if (productDAO.addProduct(name, price, stock)) {
                    System.out.println("Product added successfully!");
                } else {
                    System.out.println("Failed to add product.");
                }
                break;
            case 2:
                System.out.print("Product ID to update: ");
                int pId = Integer.parseInt(scanner.nextLine());
                System.out.print("Quantity to ADD (use negative to decrease): ");
                int change = Integer.parseInt(scanner.nextLine());
                if (productDAO.updateStock(pId, change)) {
                    System.out.println("Stock updated successfully!");
                } else {
                    System.out.println("Failed to update stock. Invalid ID or insufficient stock.");
                }
                break;
            case 3:
                cartService.displayProducts(); // Reuse display
                break;
            case 4:
                loggedInUser = null;
                System.out.println("Logged out.");
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }
}
