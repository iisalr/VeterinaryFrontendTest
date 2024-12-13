package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DetailTO;
import model.MasterTO;
import model.OrderTO;
import model.ProductTO;
import model.ShoppingCartProduct;
import model.ShoppingCartTO;
import model.UserTO;
import service.OrderService;
import service.ProductService;
import service.ShoppingCartService;

/**
 *
 * @author Isabella Lozano Ramos
 */
@Named
@ViewScoped
public class OrderController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(OrderController.class.getName());

    @Inject
    private OrderService orderService;

    @Inject
    private ShoppingCartService shoppingCartService;

    @Inject
    private ProductService productService;

    private UserTO currentUser;
    private ShoppingCartTO currentCart;
    private String paymentMethod;
    private Double latitude;
    private Double longitude;
    private boolean locationSelected;
    private double subtotal;
    private double total;

    @PostConstruct
    public void init() {
        try {
            locationSelected = false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error initializing controller", e);
        }
    }

    //verificar si el hay un usuario loggeado
    public void onPreRenderView() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            currentUser = (UserTO) externalContext.getSessionMap().get("userLogged");

            if (currentUser != null) {
                loadUserData();
            } else {
                LOGGER.log(Level.WARNING, "No user found in session");
                externalContext.redirect("login.xhtml");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in onPreRenderView", e);
        }
    }

    private void loadUserData() {
        try {
            // carga carrito y calcula totales
            currentCart = shoppingCartService.getShoppingCartByUser(currentUser);
            LOGGER.log(Level.INFO, "Carrito cargado: {0}", currentCart != null ? "OK" : "NULL");
            if (currentCart != null) {
                // convierte el string de productos a la lista
                if (currentCart.getProductsShoppingCart() != null && !currentCart.getProductsShoppingCart().isEmpty()) {
                    List<ShoppingCartProduct> productList = new ArrayList<>();

                    // limpiaa y formatea el string de productos
                    String productsStr = currentCart.getProductsShoppingCart()
                            .replaceAll("\\s*/\\s*", "/")
                            .replaceAll("\\s*,\\s*", ",")
                            .trim();

                    if (!productsStr.isEmpty()) {
                        String[] productEntries = productsStr.split(",");
                        for (String entry : productEntries) {
                            if (entry != null && !entry.trim().isEmpty()) {
                                String[] parts = entry.trim().split("/");
                                if (parts.length == 2) {
                                    try {
                                        int productId = Integer.parseInt(parts[0].trim());
                                        int quantity = Integer.parseInt(parts[1].trim());
                                        ProductTO product = productService.getProductById(productId);
                                        if (product != null) {
                                            productList.add(new ShoppingCartProduct(product, quantity));
                                            LOGGER.log(Level.INFO, "Producto agregado: ID={0}, cantidad={1}",
                                                    new Object[]{productId, quantity});
                                        }
                                    } catch (NumberFormatException e) {
                                        LOGGER.log(Level.WARNING, "Error parsing product entry: {0}", entry);
                                    }
                                }
                            }
                        }
                    }
                    currentCart.setProductList(productList);
                    LOGGER.log(Level.INFO, "String de productos: {0}", currentCart.getProductsShoppingCart());
                    LOGGER.log(Level.INFO, "Productos en carrito: {0}",
                            currentCart.getProductList() != null ? currentCart.getProductList().size() : "NULL");
                }
                calculateTotals();
            } else {
                LOGGER.log(Level.WARNING, "No se encontró carrito para el usuario");
                redirect("catalog.xhtml");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading user data", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar los datos");
        }
    }

    private void calculateTotals() {
        try {
            // obtener los totales del ShoppingCartController
            FacesContext context = FacesContext.getCurrentInstance();
            ShoppingCartController cartController = context.getApplication()
                    .evaluateExpressionGet(context, "#{shoppingCartController}",
                            ShoppingCartController.class);

            if (cartController != null) {
                subtotal = cartController.getSubtotal();
                total = cartController.getTotal();
                LOGGER.log(Level.INFO, "Totales calculados: Subtotal={0}, Total={1}",
                        new Object[]{subtotal, total});
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error calculating totals", e);
        }
    }

    //maneja la seleccion de entrega 
    public void onLocationSelect() {
        try {
            if (latitude != null && longitude != null) {
                locationSelected = true;
                addMessage(FacesMessage.SEVERITY_INFO,
                        "Ubicación seleccionada",
                        String.format("Lat: %.6f, Lng: %.6f", latitude, longitude));
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting location", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al seleccionar ubicación");
        }
    }

    public String completeOrder() {
        try {
            if (!validateOrder()) {
                return null;
            }

            OrderTO order = new OrderTO();
            order.setUserOrder(currentUser);
            order.setDateOrder(new Timestamp(System.currentTimeMillis()));

            // Verificar el carrito
            if (currentCart == null || currentCart.getProductList() == null || currentCart.getProductList().isEmpty()) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "El carrito está vacío");
                return null;
            }

            //  "id/cantidad"
            StringBuilder productsStr = new StringBuilder();
            for (int i = 0; i < currentCart.getProductList().size(); i++) {
                ShoppingCartProduct product = currentCart.getProductList().get(i);
                if (i > 0) {
                    productsStr.append(", ");
                }
                productsStr.append(product.getProduct().getIdProduct())
                        .append("/")
                        .append(product.getProductCount());
            }

            order.setProductsOrder(productsStr.toString());

            LOGGER.log(Level.INFO, "Productos a guardar: {0}", productsStr.toString());

            // establece estado inicial
            DetailTO status = new DetailTO();
            status.setCodeDetail("PENDING_ORDER");
            status.setValueDetail("Pendiente");
            MasterTO masterDetail = new MasterTO();
            masterDetail.setCodeMaster("ORDER_STATUS");
            status.setMasterDetail(masterDetail);
            order.setStatusOrder(status);

            // guarda la orden
            Integer orderId = orderService.createOrder(order);

            if (orderId != null && orderId > 0) {
                FacesContext context = FacesContext.getCurrentInstance();
                ShoppingCartController cartController = context.getApplication()
                        .evaluateExpressionGet(context, "#{shoppingCartController}",
                                ShoppingCartController.class);

                if (cartController != null) {
                    cartController.clearCart();
                }

                addMessage(FacesMessage.SEVERITY_INFO,
                        "¡Éxito!",
                        "Orden #" + orderId + " creada correctamente");

                return "confirmation?faces-redirect=true";
            } else {
                throw new Exception("Error al crear la orden: ID retornado es nulo o inválido");
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error procesando la orden: {0}", e.getMessage());
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al procesar la orden: " + e.getMessage());
            return null;
        }
    }

    private boolean validateOrder() {
        LOGGER.log(Level.INFO, "Iniciando validación de orden...");

        if (currentUser == null) {
            LOGGER.log(Level.WARNING, "Usuario no encontrado en sesión");
            addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No hay usuario en sesión");
            return false;
        }

        if (!locationSelected || latitude == null || longitude == null) {
            LOGGER.log(Level.WARNING, "Ubicación no seleccionada");
            addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "Debe seleccionar una ubicación válida");
            return false;
        }

        LOGGER.log(Level.INFO, "Verificando carrito...");
        LOGGER.log(Level.INFO, "CurrentCart: {0}", currentCart != null ? "presente" : "null");
        if (currentCart != null) {
            LOGGER.log(Level.INFO, "ProductList: {0}",
                    currentCart.getProductList() != null ? currentCart.getProductList().size() : "null");
        }

        if (currentCart == null || currentCart.getProductList() == null || currentCart.getProductList().isEmpty()) {
            LOGGER.log(Level.WARNING, "Carrito vacío o productos no encontrados");
            addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "El carrito está vacío");
            return false;
        }

        if (total <= 0) {
            LOGGER.log(Level.WARNING, "Total inválido: {0}", total);
            addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "El total de la orden no es válido");
            return false;
        }

        LOGGER.log(Level.INFO, "Validación exitosa");
        return true;
    }

    private void redirect(String page) {
        try {
            FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .redirect(page);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error redirecting to " + page, e);
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, summary, detail));
        }
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public boolean isLocationSelected() {
        return locationSelected;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getShippingCost() {
        return 2000.0;
    }

    public double getTotal() {
        return total;
    }
}