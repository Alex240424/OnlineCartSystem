package model;

public class CartItem {
    private int cartId;
    private Product product;
    private int quantity;

    public CartItem(int cartId, Product product, int quantity) {
        this.cartId = cartId;
        this.product = product;
        this.quantity = quantity;
    }

    public int getCartId(){
        return cartId;
    }
    public Product getProduct(){ 
        return product;
    }
    public int getQuantity(){ 
        return quantity;
    }
    public void setQuantity(int quantity){ 
        this.quantity = quantity;
    }
}
