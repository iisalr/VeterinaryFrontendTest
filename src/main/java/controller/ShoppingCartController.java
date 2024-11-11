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
import java.util.logging.Logger;
import model.ProductTO;
import model.ShoppingCartTO;
import model.UserTO;
import service.ProductService;
import service.ShoppingCartService;

/**
 *
 * @Author: isabella lozano ramos
 */
@Named("shoppingCartController")
@ViewScoped
public class ShoppingCartController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(ShoppingCartController.class.getName());

    private Map<ProductTO, Integer> cartProducts;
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
        loadCartProducts();
    }

    public void onViewLoad() {
        try {
            loadCartProducts();
        } catch (Exception e) {
            LOGGER.severe("Error en onViewLoad: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadCartProducts() {
        try {
            UserTO userLogged = getUserFromSession();
            if (userLogged != null) {
                LOGGER.info("Usuario encontrado: " + userLogged.getIdUser());
                currentCart = shoppingCartService.getShoppingCartByUser(userLogged);
                if (currentCart != null) {
                    LOGGER.info("Carrito encontrado ID: " + currentCart.getIdShoppingCart());
                    String productsStr = currentCart.getProductsShoppingCart();
                    LOGGER.info("Productos en carrito: " + productsStr);

                    if (productsStr != null && !productsStr.trim().isEmpty()) {
                        cartProducts.clear();
                        String[] items = productsStr.split(", ");
                        for (String item : items) {
                            String[] parts = item.split("/");
                            if (parts.length == 2) {
                                int productId = Integer.parseInt(parts[0]);
                                int quantity = Integer.parseInt(parts[1]);
                                LOGGER.info("Cargando producto ID: " + productId + " cantidad: " + quantity);

                                ProductTO product = productService.getProductById(productId);
                                if (product != null) {
                                    cartProducts.put(product, quantity);
                                }
                            }
                        }
                    }
                }
                calculateTotals();
            }
        } catch (Exception e) {
            LOGGER.severe("Error cargando productos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void removeProduct(ProductTO product) {
        try {
            LOGGER.info("Iniciando eliminación de producto ID: " + product.getIdProduct());
            if (currentCart != null && cartProducts.containsKey(product)) {
                cartProducts.remove(product);

                String updatedProducts = buildProductString();
                LOGGER.info("Nueva cadena de productos: " + updatedProducts);

                currentCart.setProductsShoppingCart(updatedProducts);
                ShoppingCartTO result = shoppingCartService.updateShoppingCart(currentCart);

                if (result != null) {
                    currentCart = result;  // Actualizar el carrito actual
                    calculateTotals();

                    FacesContext context = FacesContext.getCurrentInstance();
                    context.addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto eliminado correctamente"));

                    // Forzar actualización de la vista
                    context.getPartialViewContext().getRenderIds().add("cartForm");
                } else {
                    LOGGER.severe("Error: el carrito no se actualizó correctamente");
                    throw new RuntimeException("Error updating cart");
                }
            }
        } catch (Exception e) {
            LOGGER.severe("Error eliminando producto: " + e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo eliminar el producto"));
        }
    }

    public void clearCart() {
        try {
            if (currentCart != null) {
                LOGGER.info("Intentando vaciar carrito ID: " + currentCart.getIdShoppingCart());
                cartProducts.clear();
                currentCart.setProductsShoppingCart("");

                ShoppingCartTO result = shoppingCartService.updateShoppingCart(currentCart);
                if (result != null) {
                    currentCart = result;  // Actualizar el carrito actual
                    calculateTotals();

                    FacesContext context = FacesContext.getCurrentInstance();
                    context.addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Carrito vaciado correctamente"));

                    // Forzar actualización de la vista
                    context.getPartialViewContext().getRenderIds().add("cartForm");
                } else {
                    LOGGER.severe("Error: el carrito no se actualizó correctamente");
                    throw new RuntimeException("Error clearing cart");
                }
            }
        } catch (Exception e) {
            LOGGER.severe("Error vaciando carrito: " + e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo vaciar el carrito"));
        }
    }

    public int getQuantity(ProductTO product) {
        return cartProducts.getOrDefault(product, 0);
    }

    public void setQuantity(ProductTO product, int quantity) {
        if (quantity > 0) {
            cartProducts.put(product, quantity);
        }
    }

    public void updateQuantity(ProductTO product, int quantity) {
        try {
            LOGGER.info("Actualizando cantidad - Producto ID: " + product.getIdProduct()
                    + " Cantidad anterior: " + cartProducts.get(product)
                    + " Nueva cantidad: " + quantity);

            if (quantity < 1) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "La cantidad no puede ser menor a 1"));
                return;
            }

            // Actualizar cantidad
            cartProducts.put(product, quantity);

            // Actualizar base de datos
            currentCart.setProductsShoppingCart(buildProductString());
            ShoppingCartTO result = shoppingCartService.updateShoppingCart(currentCart);

            if (result != null) {
                currentCart = result;
                calculateTotals();

                LOGGER.info(String.format("Cantidad actualizada - Producto: %s, Cantidad: %d, Subtotal: %.2f",
                        product.getNameProduct(), quantity, product.getPriceProduct() * quantity));
            } else {
                throw new RuntimeException("Error al actualizar el carrito");
            }
        } catch (Exception e) {
            LOGGER.severe("Error en updateQuantity: " + e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar la cantidad"));
        }
    }

    private String buildProductString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<ProductTO, Integer> entry : cartProducts.entrySet()) {
            if (!first) {
                sb.append(", ");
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
            // Calcular subtotal
            subtotal = 0;
            for (Map.Entry<ProductTO, Integer> entry : cartProducts.entrySet()) {
                double productPrice = entry.getKey().getPriceProduct();
                int quantity = entry.getValue();
                double productSubtotal = productPrice * quantity;
                subtotal += productSubtotal;

                LOGGER.info(String.format("Producto: %s, Precio: %.2f, Cantidad: %d, Subtotal: %.2f",
                        entry.getKey().getNameProduct(), productPrice, quantity, productSubtotal));
            }

            // Calcular envío y total
            shippingCost = !cartProducts.isEmpty() ? 2000.0 : 0.0;
            total = subtotal + shippingCost;

            LOGGER.info(String.format("Totales finales - Subtotal: %.2f, Envío: %.2f, Total: %.2f",
                    subtotal, shippingCost, total));
        } catch (Exception e) {
            LOGGER.severe("Error en calculateTotals: " + e.getMessage());
        }
    }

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
            LOGGER.severe("Error obteniendo usuario de sesión: " + e.getMessage());
        }
        return null;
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
