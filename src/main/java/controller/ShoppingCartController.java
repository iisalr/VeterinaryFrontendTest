package controller;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Named;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.ProductTO;
import model.ShoppingCartTO;
import model.UserTO;
import service.ProductService;
import service.ShoppingCartService;

/**
 *
 * @Author: Isabella Lozano Ramos
 */
@Named("shoppingCartController")
@ViewScoped
public class ShoppingCartController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(ShoppingCartController.class.getName());

    private Map<ProductTO, Integer> cartProducts;
    private Map<ProductTO, Integer> currentQuantity;
    private double subtotal;
    private double shippingCost;
    private double total;
    private ShoppingCartTO currentCart;

    @Inject
    private ShoppingCartService shoppingCartService;

    @Inject
    private ProductService productService;

    @PostConstruct
    public void init() {
        cartProducts = new LinkedHashMap<>();
        currentQuantity = new LinkedHashMap<>();
        loadCartProducts();
    }

    public void onViewLoad() {
        try {
            loadCartProducts();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error en onViewLoad: {0}", e.getMessage());
        }
    }

    //carga los productos del carrito desde la base de datos 
    //procesa la cadena de productos y actualiza los mapas 
    public void loadCartProducts() {
        try {
            UserTO userLogged = getUserFromSession();
            if (userLogged != null) {
                LOGGER.log(Level.INFO, "Usuario encontrado: {0}", userLogged.getIdUser());
                currentCart = shoppingCartService.getShoppingCartByUser(userLogged);
                if (currentCart != null) {
                    LOGGER.log(Level.INFO, "Carrito encontrado ID: {0}", currentCart.getIdShoppingCart());
                    String productsStr = currentCart.getProductsShoppingCart();
                    LOGGER.log(Level.INFO, "Productos en carrito: {0}", productsStr);

                    if (productsStr != null && !productsStr.trim().isEmpty()) {
                        cartProducts.clear();
                        currentQuantity.clear();

                        // elimina los espacios extras y las comas vacías
                        productsStr = productsStr.replaceAll("\\s*/\\s*", "/")
                                .replaceAll("\\s*,\\s*", ",")
                                .trim();
                        if (!productsStr.isEmpty()) {
                            String[] items = productsStr.split(",");
                            for (String item : items) {
                                if (item != null && !item.trim().isEmpty()) {
                                    String[] parts = item.trim().split("/");
                                    if (parts.length == 2) {
                                        try {
                                            int productId = Integer.parseInt(parts[0].trim());
                                            int quantity = Integer.parseInt(parts[1].trim());
                                            LOGGER.log(Level.INFO, "Cargando producto ID: {0} cantidad: {1}",
                                                    new Object[]{productId, quantity});

                                            ProductTO product = productService.getProductById(productId);
                                            if (product != null) {
                                                cartProducts.put(product, quantity);
                                                currentQuantity.put(product, quantity);
                                            }
                                        } catch (NumberFormatException e) {
                                            LOGGER.log(Level.WARNING, "Error parsing product entry: {0}", item);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    calculateTotals();
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error cargando productos: {0}", e.getMessage());
        }
    }

    public void removeProduct(ProductTO product) {
        try {
            LOGGER.log(Level.INFO, "Iniciando eliminaci\u00f3n de producto ID: {0}", product.getIdProduct());
            if (currentCart != null && cartProducts.containsKey(product)) {
                cartProducts.remove(product);
                currentQuantity.remove(product);

                //actualiza la base de datos
                String updatedProducts = buildProductString();
                LOGGER.log(Level.INFO, "Nueva cadena de productos: {0}", updatedProducts);

                currentCart.setProductsShoppingCart(updatedProducts);
                ShoppingCartTO result = shoppingCartService.updateShoppingCart(currentCart);

                if (result != null) {
                    currentCart = result;
                    calculateTotals();

                    FacesContext context = FacesContext.getCurrentInstance();
                    context.addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto eliminado correctamente"));

                    context.getPartialViewContext().getRenderIds().add("cartForm");
                } else {
                    LOGGER.severe("Error: el carrito no se actualizó correctamente");
                    throw new RuntimeException("Error updating cart");
                }
            }
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Error eliminando producto: {0}", e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo eliminar el producto"));
        }
    }

    public void clearCart() {
        try {
            if (currentCart != null) {
                LOGGER.log(Level.INFO, "Intentando vaciar carrito ID: {0}", currentCart.getIdShoppingCart());
                cartProducts.clear();
                currentQuantity.clear();
                currentCart.setProductsShoppingCart("");

                ShoppingCartTO result = shoppingCartService.updateShoppingCart(currentCart);
                if (result != null) {
                    currentCart = result;
                    calculateTotals();

                    FacesContext context = FacesContext.getCurrentInstance();
                    context.addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Carrito vaciado correctamente"));

                    context.getPartialViewContext().getRenderIds().add("cartForm");
                } else {
                    LOGGER.severe("Error: el carrito no se actualizó correctamente");
                    throw new RuntimeException("Error clearing cart");
                }
            }
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Error vaciando carrito: {0}", e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo vaciar el carrito"));
        }
    }

    public void updateQuantity(ProductTO product, int newQuantity) {
        try {
            LOGGER.log(Level.INFO, "Actualizando cantidad - Producto ID: {0} Nueva cantidad: {1}", new Object[]{product.getIdProduct(), newQuantity});

            if (newQuantity < 1) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "La cantidad no puede ser menor a 1"));
                return;
            }

            // actualiza ambos mapas
            cartProducts.put(product, newQuantity);
            currentQuantity.put(product, newQuantity);

            // actualiza la base de datos
            currentCart.setProductsShoppingCart(buildProductString());
            ShoppingCartTO result = shoppingCartService.updateShoppingCart(currentCart);

            if (result != null) {
                currentCart = result;
                calculateTotals();

                LOGGER.info(String.format("Cantidad actualizada - Producto: %s, Cantidad: %d, Total: %.2f",
                        product.getNameProduct(), newQuantity, total));
            } else {
                throw new RuntimeException("Error al actualizar el carrito");
            }
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Error en updateQuantity: {0}", e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar la cantidad"));
        }
    }

    //contruye la cadena de productos para almacenar en la bd como "id/cantidad, id/cantidad"
    private String buildProductString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<ProductTO, Integer> entry : cartProducts.entrySet()) {
            if (!first) {
                sb.append(",");
            }
            sb.append(entry.getKey().getIdProduct())
                    .append("/")
                    .append(entry.getValue());
            first = false;
        }
        return sb.toString();
    }

    private void calculateTotals() {
        LOGGER.info("Calculando totales...");
        try {
            subtotal = 0;
            for (Map.Entry<ProductTO, Integer> entry : cartProducts.entrySet()) {
                double productPrice = entry.getKey().getPriceProduct();
                int quantity = entry.getValue();
                double productSubtotal = productPrice * quantity;
                subtotal += productSubtotal;

                LOGGER.info(String.format("Producto: %s, Precio: %.2f, Cantidad: %d, Subtotal: %.2f",
                        entry.getKey().getNameProduct(), productPrice, quantity, productSubtotal));
            }

            //costo de envio fijo de 2000
            shippingCost = !cartProducts.isEmpty() ? 2000.0 : 0.0;
            total = subtotal + shippingCost;

            LOGGER.info(String.format("Totales finales - Subtotal: %.2f, Envío: %.2f, Total: %.2f",
                    subtotal, shippingCost, total));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error en calculateTotals: {0}", e.getMessage());
        }
    }

    //obtiene el usuario logueado de la sesion
    private UserTO getUserFromSession() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
                if (session != null) {
                    return (UserTO) session.getAttribute("userLogged");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error obteniendo usuario de sesi\u00f3n: {0}", e.getMessage());
        }
        return null;
    }

    public Map<ProductTO, Integer> getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(Map<ProductTO, Integer> currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public ShoppingCartTO getCurrentCart() {
        return currentCart;
    }

    public void setCurrentCart(ShoppingCartTO currentCart) {
        this.currentCart = currentCart;
    }

    public ShoppingCartService getShoppingCartService() {
        return shoppingCartService;
    }

    public void setShoppingCartService(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }

    public ProductService getProductService() {
        return productService;
    }

    public void setProductService(ProductService productService) {
        this.productService = productService;
    }

    public Map<ProductTO, Integer> getCartProducts() {
        return cartProducts;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getShippingCost() {
        return shippingCost;
    }

    public double getTotal() {
        return total;
    }

    public boolean isCartEmpty() {
        return cartProducts == null || cartProducts.isEmpty();
    }
}