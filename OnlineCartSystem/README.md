# Online Cart System

An elegant, transactional, console-based **Online Cart System** built using Java, JDBC, and MySQL. The project follows a strict **Model-DAO-Service** architecture to separate concerns, manage database operations efficiently, and ensure reliable transaction management (ACID properties).

---

## 🏗️ Architecture & Component Design

The application is structured into four main layers to maintain decoupling and clean interfaces:

```mermaid
graph TD
    User([User CLI / Main]) --> Menu[util.Menu]
    Menu --> ServiceLayer[Service Layer]
    
    subgraph ServiceLayer [Business Logic & Transactions]
        UserService[service.UserService]
        CartService[service.CartService]
        OrderService[service.OrderService]
    end

    UserService --> UserDAO[dao.UserDAO]
    CartService --> CartDAO[dao.CartDAO]
    CartService --> ProductDAO[dao.ProductDAO]
    OrderService --> OrderDAO[dao.OrderDAO]
    OrderService --> ProductDAO
    OrderService --> CartDAO

    subgraph DAOLayer [Data Access Layer]
        UserDAO
        CartDAO
        ProductDAO
        OrderDAO
    end

    DAOLayer --> DBConn[db.DBConnection]
    DBConn --> MySQL[(MySQL Database)]
    
    subgraph ModelLayer [Domain Entities]
        UserEntity[model.User]
        CartEntity[model.Cart]
        CartItemEntity[model.CartItem]
        ProductEntity[model.Product]
        OrderEntity[model.Order]
        OrderItemEntity[model.OrderItem]
    end
```

### 1. Model Layer (`model/`)
Plain Old Java Objects (POJOs) mapping directly to the database entities:
*   `User.java`: Represenation of system users containing ID, username, password, role (`ADMIN` vs `CUSTOMER`), and `walletBalance`.
*   `Product.java`: Product inventory records containing price and stock.
*   `Cart.java` & `CartItem.java`: Active customer carts and items added to them.
*   `Order.java` & `OrderItem.java`: Confirmed purchases containing transaction totals and product snapshots.

### 2. DAO (Data Access Object) Layer (`dao/`)
Encapsulates all JDBC interactions, keeping the rest of the application agnostic to raw SQL:
*   `UserDAO.java`: Performs logins, registers new users, and updates wallet balances.
*   `ProductDAO.java`: Manages product creation, stock adjustments, and inventory fetches.
*   `CartDAO.java`: Creates and clears carts, inserts and updates quantities in `CartItems`.
*   `OrderDAO.java`: Inserts finalized order meta-data and individual order items.

### 3. Service Layer (`service/`)
Implements the core business rules and transaction boundaries:
*   `UserService.java`: Coordinates registrations, logins, and wallet replenishments.
*   `CartService.java`: Displays inventory details and handles basic validation before updating carts.
*   `OrderService.java`: orchestrates checkout logic wrapped in **database transactions** to maintain integrity.

### 4. Utilities and Entry Point
*   `db/DBConnection.java`: Provides a thread-safe singleton connection instance using JDBC.
*   `util/Menu.java`: An interactive text-based console menu handling administrative and customer operations.
*   `Main.java`: Launches the app by initializing the `Menu` interface.

---

## 🔑 Key Features

### 1. Role-Based Dashboards
*   **Administrator**:
    *   Add new items to the catalog.
    *   Replenish/update stock quantities (adds or subtracts stock).
    *   Monitor the global inventory details.
*   **Customer**:
    *   Browse available products, including their real-time stock levels.
    *   Add items with desired quantities to their shopping cart.
    *   Check out orders (which deducts cost from the wallet and reduces stock).
    *   Manage personal wallet (add money/recharge).
    *   View order history with exact prices and timestamps of past checkouts.

### 2. Robust Transaction Management (ACID)
During checkout, the system locks and checks all criteria atomically inside `OrderService.java`:
1.  **Strict Balance Auditing**: Locks the customer's wallet row using a `SELECT ... FOR UPDATE` statement to prevent concurrency issues and checks that `wallet_balance >= total_amount`.
2.  **Stock Verification & Update**: Reduces the stock of each purchased product. The query `UPDATE Products SET stock = stock - ? WHERE id = ? AND (stock - ?) >= 0` ensures stock cannot fall below zero.
3.  **Atomic Checkout Execution**:
    *   Disables autocommit (`conn.setAutoCommit(false)`).
    *   Processes updates across tables: `Users`, `Orders`, `OrderItems`, `Products`, and `CartItems`.
    *   Commits all changes (`conn.commit()`) only if every step succeeds.
    *   Runs `conn.rollback()` in the `catch` block if any error occurs (e.g., stock depletion or connection drops), returning the database to its pre-checkout state.

---

## 🗄️ Database Design

The schema is defined in `sql/schema.sql` and consists of six related tables:

```mermaid
erDiagram
    Users ||--o| Carts : "has"
    Users ||--o{ Orders : "places"
    Products ||--o{ CartItems : "contains"
    Products ||--o{ OrderItems : "ordered"
    Carts ||--|{ CartItems : "holds"
    Orders ||--|{ OrderItems : "contains"

    Users {
        int id PK
        varchar username UK
        varchar password
        enum role
        decimal wallet_balance
    }

    Products {
        int id PK
        varchar name
        decimal price
        int stock
    }

    Carts {
        int id PK
        int user_id FK
    }

    CartItems {
        int cart_id PK, FK
        int product_id PK, FK
        int quantity
    }

    Orders {
        int id PK
        int user_id FK
        timestamp order_date
        decimal total_amount
    }

    OrderItems {
        int order_id PK, FK
        int product_id PK, FK
        int quantity
        decimal price
    }
```

---

## ⚙️ Setup Instructions

### Prerequisites
*   **Java Development Kit (JDK 8 or higher)**.
*   **MySQL Server** (running locally or remotely).

### 1. Database Creation
Create the database in MySQL and import the schema script:

```bash
# Connect to your MySQL Server
mysql -u root -p

# Within the MySQL shell, run:
CREATE DATABASE shopping_cart_db;
USE shopping_cart_db;
SOURCE sql/schema.sql;
```

*Note: The `schema.sql` file creates a default administrator (`admin`/`admin123`) and a sample customer (`john`/`john123`) with pre-seeded products.*

### 2. Configure Database Credentials
Open [db/DBConnection.java](db/DBConnection.java) and modify the database URL, username, and password fields to match your MySQL server environment:

```java
private static final String URL = "jdbc:mysql://localhost:3306/shopping_cart_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
private static final String USER = "your_mysql_username";
private static final String PASSWORD = "your_mysql_password";
```

---

## 🚀 Building and Running

A structured `Makefile` is provided in the project root directory for easy compiling and running:

*   **Build the application**: Compiles all `.java` files into the `bin/` directory.
    ```bash
    make build
    ```
*   **Run the application**: Compiles changes (if any) and runs the console menu.
    ```bash
    make run
    ```
*   **Clean compiled classes**: Removes the `bin/` folder.
    ```bash
    make clean
    ```

### Manual Compilation (Alternative)
If `make` is not installed, compile and run using standard Java commands:

```bash
# Create bin directory
mkdir -p bin

# Compile
javac -d bin -cp ".:lib/*" $(find . -name "*.java")

# Run
java -cp "bin:lib/*" Main
```

---

## 👥 Default Login Credentials

*   **Admin Dashboard**:
    *   **Username**: `admin`
    *   **Password**: `admin123`
*   **Customer Dashboard**:
    *   **Username**: `john`
    *   **Password**: `john123` (starts with a default wallet balance of ₹10,000.00)
