package controller;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Named;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.event.AjaxBehaviorEvent;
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
import jakarta.faces.context.FacesContext;
import org.primefaces.PrimeFaces;

@Named("catalogController")
@ViewScoped
public class CatalogController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(CatalogController.class.getName());

    private List<ProductTO> filteredProducts;
    private String searchParam;
    private String foodTypeParam;
    private String medicalTypeParam;
    private String suppliesTypeParam;
    private String orderByParam;
    private String tempSearchText;

    private boolean foodFilterSelected;
    private boolean suppliesFilterSelected;
    private boolean medicalFilterSelected;
    private boolean ascendingSelected;
    private boolean descendingSelected;

    @Inject
    private ProductService productService;

    @Inject
    private UserService userService;

    @Inject
    private ShoppingCartService shoppingCartService;

    @PostConstruct
    public void init() {
        filteredProducts = new ArrayList<>();
        tempSearchText = "";
        searchParam = "EMPTY";
        foodTypeParam = "EMPTY";
        medicalTypeParam = "EMPTY";
        suppliesTypeParam = "EMPTY";
        orderByParam = "EMPTY";

        foodFilterSelected = false;
        suppliesFilterSelected = false;
        medicalFilterSelected = false;
        ascendingSelected = false;
        descendingSelected = false;
    }

    public void onCategoryFilterChange(AjaxBehaviorEvent event) {
        updateTypeParams();
        loadProducts();
    }

    public void onPriceOrderChange(AjaxBehaviorEvent event) {
        // Obtener el componente que disparó el evento
        UIComponent component = event.getComponent();

        // Determinar qué casilla fue seleccionada
        if (component.getId().equals("orderAsc")) {
            // Si se seleccionó la casilla ascendente
            descendingSelected = false;
            orderByParam = ascendingSelected ? "DESC" : "EMPTY";
        } else if (component.getId().equals("orderDesc")) {
            // Si se seleccionó la casilla descendente
            ascendingSelected = false;
            orderByParam = descendingSelected ? "ASC" : "EMPTY";
        }

        loadProducts();
    }

    private void updateTypeParams() {
        foodTypeParam = foodFilterSelected ? "FOOD" : "EMPTY";
        medicalTypeParam = medicalFilterSelected ? "MEDICAL" : "EMPTY";
        suppliesTypeParam = suppliesFilterSelected ? "SUPPLIES" : "EMPTY";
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
            // Obtener el carrito de compras del usuario
            ShoppingCartTO shoppingCart = shoppingCartService.getShoppingCartByUser(userLogged);

            // Actualizar carrito
            int idProduct = product.getIdProduct();
            String productsString = shoppingCart.getProductsShoppingCart();
            StringBuilder updatedProducts = new StringBuilder();
            boolean productFound = false;

            // Recorrer productos en el carrito actual
            if (!productsString.isEmpty()) {
                String[] items = productsString.split(", ");
                for (String item : items) {
                    String[] parts = item.split("/");
                    int existingProductId = Integer.parseInt(parts[0]);
                    int quantity = Integer.parseInt(parts[1]);

                    if (existingProductId == idProduct) {
                        // Si el producto ya está en el carrito, aumenta su cantidad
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
                updatedProducts.setLength(updatedProducts.length() - 2); // Elimina la última coma y espacio
            }

            // Actualiza la cadena de productos en el carrito
            shoppingCart.setProductsShoppingCart(updatedProducts.toString());

            // Llama al servicio para actualizar el carrito en el backend
            shoppingCart = shoppingCartService.updateShoppingCart(shoppingCart);
            if (shoppingCart != null) {
                PrimeFaces.current().executeScript("animateCart()");
    
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Carrito Actualizado",
                                "El producto ha sido agregado o actualizado en el carrito."));
            } else {
                // Mensaje de advertencia si no se pudo actualizar
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Actualización Fallida",
                                "No se pudo actualizar el carrito de compras. Inténtalo nuevamente."));
            }
        } else {
            // Mensaje de error si no hay usuario logueado
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Usuario no encontrado en la sesión. Por favor, inicia sesión."));
        }
    } catch (Exception e) {
        // Log y manejo de excepciones
        LOGGER.log(Level.SEVERE, "Error al actualizar el carrito de compras", e);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                        "Error al actualizar el carrito de compras. Inténtalo nuevamente."));
    }
}


    public void onSearch(AjaxBehaviorEvent event) {
        if (tempSearchText != null && !tempSearchText.trim().isEmpty()) {
            searchParam = tempSearchText.trim();
        } else {
            searchParam = "EMPTY";
        }
        loadProducts();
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

            // Añadir mensaje de "Sin resultados" específicamente para búsquedas
            if (filteredProducts.isEmpty()) {
                if (!searchParam.equals("EMPTY")) {
            }
}
        } catch (Exception e) {
            filteredProducts = new ArrayList<>();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ocurrió un error al cargar los productos"));
        }
    }


    public String logout() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            context.getExternalContext().getSessionMap().clear();
            context.getExternalContext().invalidateSession();
            return "/login?faces-redirect=true";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during logout", e);
            return null;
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

    public void setSearchParam(String searchParam) {
        this.searchParam = searchParam;
    }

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

    public boolean isFoodFilterSelected() {
        return foodFilterSelected;
    }

    public void setFoodFilterSelected(boolean foodFilterSelected) {
        this.foodFilterSelected = foodFilterSelected;
    }

    public boolean isSuppliesFilterSelected() {
        return suppliesFilterSelected;
    }

    public void setSuppliesFilterSelected(boolean suppliesFilterSelected) {
        this.suppliesFilterSelected = suppliesFilterSelected;
    }

    public boolean isMedicalFilterSelected() {
        return medicalFilterSelected;
    }

    public void setMedicalFilterSelected(boolean medicalFilterSelected) {
        this.medicalFilterSelected = medicalFilterSelected;
    }

    public boolean isAscendingSelected() {
        return ascendingSelected;
    }

    public void setAscendingSelected(boolean ascendingSelected) {
        this.ascendingSelected = ascendingSelected;
    }

    public boolean isDescendingSelected() {
        return descendingSelected;
    }

    public void setDescendingSelected(boolean descendingSelected) {
        this.descendingSelected = descendingSelected;
    }

    public String getTempSearchText() {
        return tempSearchText;
    }

    public void setTempSearchText(String tempSearchText) {
        this.tempSearchText = tempSearchText;
    }

}