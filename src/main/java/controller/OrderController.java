/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DetailTO;
import model.MasterTO;
import model.OrderTO;
import model.ShoppingCartTO;
import model.UserTO;
import service.OrderService;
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

    private UserTO currentUser;
    private ShoppingCartTO currentCart;
    private String paymentMethod;
    private Double latitude;
    private Double longitude;
    private boolean locationSelected;
    private double subtotal;
    private double total;
    private ObjectMapper objectMapper;

    @PostConstruct
    public void init() {
        try {
            locationSelected = false;
            objectMapper = new ObjectMapper();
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
            // Cargar carrito y calcular totales
            currentCart = shoppingCartService.getShoppingCartByUser(currentUser);

            if (currentCart != null) {
                calculateTotals();
            } else {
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

            // Crear JSON de detalles con todos los datos necesarios
            Map<String, Object> orderDetails = new HashMap<>();
            orderDetails.put("products", currentCart.getProductsShoppingCart());
            orderDetails.put("delivery", Map.of(
                    "latitude", latitude,
                    "longitude", longitude
            ));
            orderDetails.put("total", total);
            orderDetails.put("subtotal", subtotal);
            orderDetails.put("shippingCost", getShippingCost());

            String jsonDetails = objectMapper.writeValueAsString(orderDetails);
            order.setProductsOrder(jsonDetails);

            DetailTO status = new DetailTO();
            status.setCodeDetail("PENDING_ORDER");
            status.setValueDetail("Pendiente");
            MasterTO masterDetail = new MasterTO();
            masterDetail.setCodeMaster("ORDER_STATUS");
            status.setMasterDetail(masterDetail);
            order.setStatusOrder(status);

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
        if (currentUser == null) {
            addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No hay usuario en sesión");
            return false;
        }

        if (currentCart == null || currentCart.getProductsShoppingCart() == null
                || currentCart.getProductsShoppingCart().isEmpty()) {
            addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "El carrito está vacío");
            return false;
        }

        if (!locationSelected || latitude == null || longitude == null) {
            addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "Debe seleccionar una ubicación válida");
            return false;
        }

        if (total <= 0) {
            addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "El total de la orden no es válido");
            return false;
        }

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
