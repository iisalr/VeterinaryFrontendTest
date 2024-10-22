
package model;

import java.io.Serializable;

/**
 *
 * @author Sebastian Velazquez Guillen
 */
public class ProductTO implements Serializable{
    private int idProduct;
    private String nameProduct;
    private String descriptionProduct;
    private double priceProduct;
    private int stockProduct;
    private String stockStatusProduct;
    private int sizeProduct;
    private String brandProduct;
    private DetailTO typeProduct;
    private String imageProduct;
    private DetailTO statusProduct;

    public ProductTO() {
    }

    public ProductTO(int idProduct, String nameProduct, String descriptionProduct, double priceProduct, int stockProduct, String stockStatusProduct, int sizeProduct, String brandProduct, DetailTO typeProduct, String imageProduct, DetailTO statusProduct) {
        this.idProduct = idProduct;
        this.nameProduct = nameProduct;
        this.descriptionProduct = descriptionProduct;
        this.priceProduct = priceProduct;
        this.stockProduct = stockProduct;
        this.stockStatusProduct = stockStatusProduct;
        this.sizeProduct = sizeProduct;
        this.brandProduct = brandProduct;
        this.typeProduct = typeProduct;
        this.imageProduct = imageProduct;
        this.statusProduct = statusProduct;
    }

    public int getIdProduct() {
        return idProduct;
    }

    public void setIdProduct(int idProduct) {
        this.idProduct = idProduct;
    }

    public String getNameProduct() {
        return nameProduct;
    }

    public void setNameProduct(String nameProduct) {
        this.nameProduct = nameProduct;
    }

    public String getDescriptionProduct() {
        return descriptionProduct;
    }

    public void setDescriptionProduct(String descriptionProduct) {
        this.descriptionProduct = descriptionProduct;
    }

    public double getPriceProduct() {
        return priceProduct;
    }

    public void setPriceProduct(double priceProduct) {
        this.priceProduct = priceProduct;
    }

    public int getStockProduct() {
        return stockProduct;
    }

    public void setStockProduct(int stockProduct) {
        this.stockProduct = stockProduct;
    }

    public String getBrandProduct() {
        return brandProduct;
    }

    public void setBrandProduct(String brandProduct) {
        this.brandProduct = brandProduct;
    }

    public DetailTO getTypeProduct() {
        return typeProduct;
    }

    public void setTypeProduct(DetailTO typeProduct) {
        this.typeProduct = typeProduct;
    }

    public String getImageProduct() {
        return imageProduct;
    }

    public void setImageProduct(String imageProduct) {
        this.imageProduct = imageProduct;
    }

    public DetailTO getStatusProduct() {
        return statusProduct;
    }

    public void setStatusProduct(DetailTO statusProduct) {
        this.statusProduct = statusProduct;
    }

    public int getSizeProduct() {
        return sizeProduct;
    }

    public void setSizeProduct(int sizeProduct) {
        this.sizeProduct = sizeProduct;
    }

    public String getStockStatusProduct() {
        return stockStatusProduct;
    }

    public void setStockStatusProduct(String stockStatusProduct) {
        this.stockStatusProduct = stockStatusProduct;
    }
}
