
package model;

import java.io.Serializable;

/**
 *
 * @author Sebastian Velazquez Guillen
 */
public class ShoppingCartTO implements Serializable{
    private int idShoppingCart;
    private UserTO userShoppingCart;
    private String productsShoppingCart;

    public ShoppingCartTO() {
    }

    public ShoppingCartTO(int idShoppingCart, UserTO userShoppingCart, String productsShoppingCart) {
        this.idShoppingCart = idShoppingCart;
        this.userShoppingCart = userShoppingCart;
        this.productsShoppingCart = productsShoppingCart;
    }

    public int getIdShoppingCart() {
        return idShoppingCart;
    }

    public void setIdShoppingCart(int idShoppingCart) {
        this.idShoppingCart = idShoppingCart;
    }

    public UserTO getUserShoppingCart() {
        return userShoppingCart;
    }

    public void setUserShoppingCart(UserTO userShoppingCart) {
        this.userShoppingCart = userShoppingCart;
    }

    public String getProductsShoppingCart() {
        return productsShoppingCart;
    }

    public void setProductsShoppingCart(String productsShoppingCart) {
        this.productsShoppingCart = productsShoppingCart;
    }
}
