
package model;

import java.io.Serializable;

/**
 *
 * @author Sebastian Velazquez Guillen
 */
public class OrderTO implements Serializable{
    private int idOrder;
    private UserTO userOrder;
    private String productsOrder;
    private DetailTO statusOrder;

    public OrderTO() {
    }

    public OrderTO(int idOrder, UserTO userOrder, String productsOrder, DetailTO statusOrder) {
        this.idOrder = idOrder;
        this.userOrder = userOrder;
        this.productsOrder = productsOrder;
        this.statusOrder = statusOrder;
    }

    public int getIdOrder() {
        return idOrder;
    }

    public void setIdOrder(int idOrder) {
        this.idOrder = idOrder;
    }

    public UserTO getUserOrder() {
        return userOrder;
    }

    public void setUserOrder(UserTO userOrder) {
        this.userOrder = userOrder;
    }

    public String getProductsOrder() {
        return productsOrder;
    }

    public void setProductsOrder(String productsOrder) {
        this.productsOrder = productsOrder;
    }

    public DetailTO getStatusOrder() {
        return statusOrder;
    }

    public void setStatusOrder(DetailTO statusOrder) {
        this.statusOrder = statusOrder;
    }
    
    
}
