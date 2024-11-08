package controller;


import jakarta.annotation.PostConstruct;
import jakarta.inject.Named;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.ProductTO;
import model.ShoppingCartTO;
import model.UserTO;
import service.ProductService;
import service.UserService;
import service.ShoppingCartService;

@Named("catalogController")
@ViewScoped
public class CatalogController implements Serializable{

    private static final Logger LOGGER = Logger.getLogger(CatalogController.class.getName());

    private List<ProductTO> filteredProducts;
    private String searchParam;
    private String foodTypeParam;
    private String medicalTypeParam;
    private String suppliesTypeParam;
    private String orderByParam;

    @Inject
    private ProductService productService;

    @Inject
    private UserService userService;

    @Inject
    private ShoppingCartService shoppingCartService;

    @PostConstruct
    public void init() {
        filteredProducts = new ArrayList<>();
        searchParam = "EMPTY";
        foodTypeParam = "EMPTY";
        medicalTypeParam = "EMPTY";
        suppliesTypeParam = "EMPTY";
        orderByParam = "EMPTY";

    }
    
    public void onViewLoad() {
        try {
            if (filteredProducts.isEmpty()) {
                loadProducts();
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al cargar los productos", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No se pudieron cargar los productos"));
        }
    }
    
    public void addProductToShoppingCart(ProductTO product) {
        try {
            UserTO userLogged = null;
            // Obtener el usuario logueado desde la sesión
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
                if (session != null) {
                    userLogged = (UserTO) session.getAttribute("userLogged");
                }
            }

            if (userLogged != null) {
                // Intentar obtener el carrito de compras del usuario
                ShoppingCartTO shoppingCart = shoppingCartService.getShoppingCartByUser(userLogged);

                // Lógica para actualizar el carrito
                int idProduct = product.getIdProduct();
                String productsString = shoppingCart.getProductsShoppingCart();
                StringBuilder updatedProducts = new StringBuilder();
                boolean productFound = false;

                // Recorre los productos en el carrito actual
                if (!productsString.isEmpty()) {
                    String[] items = productsString.split(", ");
                    for (String item : items) {
                        String[] parts = item.split("/");
                        int existingProductId = Integer.parseInt(parts[0]);
                        int quantity = Integer.parseInt(parts[1]);

                        if (existingProductId == idProduct) {
                            // Si el producto ya está en el carrito, incrementa su cantidad
                            quantity += 1;
                            productFound = true;
                        }

                        updatedProducts.append(existingProductId).append("/").append(quantity).append(", ");
                    }
                }

                // Si el producto no estaba en el carrito, agrégalo con cantidad de 1
                if (!productFound) {
                    updatedProducts.append(idProduct).append("/1, ");
                }

                // Elimina la última coma y espacio
                if (updatedProducts.length() > 0) {
                    updatedProducts.setLength(updatedProducts.length() - 2);
                }

                // Actualiza la cadena de productos en el carrito
                shoppingCart.setProductsShoppingCart(updatedProducts.toString());

                // Llama al servicio para actualizar el carrito en el backend
                shoppingCart = shoppingCartService.updateShoppingCart(shoppingCart);
                if (shoppingCart != null) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, "Carrito Actualizado",
                                    "El carrito de compras se ha actualizado exitosamente."));
                } else {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, "Actualización Fallida",
                                    "No se pudo actualizar el carrito de compras."));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                                "Usuario no encontrado en la sesión."));
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar el carrito de compras", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Error al actualizar el carrito de compras."));
        }
    }

public void loadProducts() {
    try {
        searchParam = (searchParam == null || searchParam.trim().isEmpty()) ? "EMPTY" : searchParam.trim();
        foodTypeParam = (foodTypeParam == null || foodTypeParam.trim().isEmpty()) ? "EMPTY" : foodTypeParam.trim().toUpperCase();
        medicalTypeParam = (medicalTypeParam == null || medicalTypeParam.trim().isEmpty()) ? "EMPTY" : medicalTypeParam.trim().toUpperCase();
        suppliesTypeParam = (suppliesTypeParam == null || suppliesTypeParam.trim().isEmpty()) ? "EMPTY" : suppliesTypeParam.trim().toUpperCase();
        orderByParam = (orderByParam == null || orderByParam.trim().isEmpty()) ? "EMPTY" : orderByParam.trim().toUpperCase();

        List<ProductTO> products = productService.clientProducts(searchParam, foodTypeParam, medicalTypeParam, suppliesTypeParam, orderByParam);
        
        if (products == null) {
            filteredProducts = new ArrayList<>();
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar los productos"));
            return;
        }

        filteredProducts = products;

        if (filteredProducts.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", "No se encontraron productos con los filtros seleccionados"));
        }

    } catch (Exception e) {
        filteredProducts = new ArrayList<>();
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ocurrió un error al cargar los productos"));
    }
}

    public void setFoodTypeParam(String foodTypeParam) {
        this.foodTypeParam = foodTypeParam;
    }

    public void setMedicalTypeParam(String medicalTypeParam) {
        this.medicalTypeParam = medicalTypeParam;
    }

    public void setSuppliesTypeParam(String suppliesTypeParam) {
        this.suppliesTypeParam = suppliesTypeParam;
    }

    public void setOrderByParam(String orderByParam) {
        this.orderByParam = orderByParam;
    }

    // Métodos getters adicionales para los filtros
    public String getSearchParam() {
        return searchParam;
    }

    public String getFoodTypeParam() {
        return foodTypeParam;
    }

    public String getMedicalTypeParam() {
        return medicalTypeParam;
    }

    public String getSuppliesTypeParam() {
        return suppliesTypeParam;
    }

    public String getOrderByParam() {
        return orderByParam;
    }

    public ProductService getProductService() {
        return productService;
    }

    public void setProductService(ProductService productService) {
        this.productService = productService;
    }

    public UserService getUserService() {
        return userService;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public ShoppingCartService getShoppingCartService() {
        return shoppingCartService;
    }

    public void setShoppingCartService(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }

    public List<ProductTO> getFilteredProducts() {
        return filteredProducts;
    }

    public void setFilteredProducts(List<ProductTO> filteredProducts) {
        this.filteredProducts = filteredProducts;
    }

}
