
package controller;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.ProductTO;
import service.ProductService;

@Named("productAdministratorController")
@SessionScoped
public class ProductAdministratorController implements Serializable {
    
    private static final Logger logger = Logger.getLogger(ProductAdministratorController.class.getName());
    
    @Inject
    private ProductService productService;
    private List<ProductTO> productList;
    private ProductTO newProduct;
    private ProductTO selectedProduct;
    private String search;
    private String searchParam;
    private String statusParam;
    private String stockParam;
    private String typeParam;
    
    @PostConstruct
    public void init() {
        productList = new ArrayList<>();
        newProduct = new ProductTO();
        selectedProduct = new ProductTO();
        search = "";
        searchParam = "EMPTY";
        statusParam = "EMPTY";
        stockParam = "EMPTY";
        typeParam = "EMPTY";
    }
    
    public void onViewLoad() {
        try {
            if (productList.isEmpty()) {
                updateProductData();
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al cargar los productos", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar los productos");
        }
    }
    
    public void updateProductData() {
        try {
            List<ProductTO> results = productService.administrationProduct(
                searchParam, statusParam, stockParam, typeParam);
            if (results != null) {
                this.productList = results;
            } else {
                addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No se encontraron productos");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error updating product data", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al actualizar los productos");
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(severity, summary, detail));
    }
    
    public boolean productStatus(ProductTO product){
        return product.getStatusProduct().getCodeDetail().equals("ACTIVED_PRODUCT");
    }
    
    public boolean productStock(ProductTO product){
        return product.getStockStatusProduct().getCodeDetail().equals("IN_STOCK_PRODUCT");
    }

    public ProductService getProductService() {
        return productService;
    }

    public void setProductService(ProductService productService) {
        this.productService = productService;
    }

    public List<ProductTO> getProductList() {
        return productList;
    }

    public void setProductList(List<ProductTO> productList) {
        this.productList = productList;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getSearchParam() {
        return searchParam;
    }

    public void setSearchParam(String searchParam) {
        this.searchParam = searchParam;
    }

    public String getStatusParam() {
        return statusParam;
    }

    public void setStatusParam(String statusParam) {
        this.statusParam = statusParam;
    }

    public String getStockParam() {
        return stockParam;
    }

    public void setStockParam(String stockParam) {
        this.stockParam = stockParam;
    }

    public String getTypeParam() {
        return typeParam;
    }

    public void setTypeParam(String typeParam) {
        this.typeParam = typeParam;
    }

    public ProductTO getNewProduct() {
        return newProduct;
    }

    public void setNewProduct(ProductTO newProduct) {
        this.newProduct = newProduct;
    }

    public ProductTO getSelectedProduct() {
        return selectedProduct;
    }

    public void setSelectedProduct(ProductTO selectedProduct) {
        this.selectedProduct = selectedProduct;
    }
    
}
