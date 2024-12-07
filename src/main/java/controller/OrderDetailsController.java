/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.OrderTO;
import model.ProductTO;
import model.ShoppingCartProduct;
import service.OrderService;
import service.ProductService;

import java.io.Serializable;
import java.util.stream.Collectors;
import model.UserTO;

/**
 *
 * @author Isabella Lozano Ramos
 */
@Named
@ViewScoped
public class OrderDetailsController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(OrderDetailsController.class.getName());

    @Inject
    private OrderService orderService;

    @Inject
    private ProductService productService;

    @Inject
    private OrderHistoryController orderHistoryController;

    private OrderTO order;
    private List<ShoppingCartProduct> orderProducts;
    private Integer orderId;
    private int userOrderNumber;

    @PostConstruct
    public void init() {
        orderProducts = new ArrayList<>();
    }

    public void loadOrder() {
        if (orderId != null) {
            try {
                List<OrderTO> orders = orderService.administrationOrders(
                        null,
                        null,
                        "EMPTY"
                );

                order = orders.stream()
                        .filter(o -> o.getIdOrder() == orderId)
                        .findFirst()
                        .orElse(null);

                if (order != null) {
                    // Calcular el número de orden
                    calculateOrderNumber();
                    parseOrderProducts();
                } else {
                    LOGGER.log(Level.WARNING, "No se encontró la orden con ID: {0}", orderId);
                    addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No se encontró el pedido especificado");
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error loading order with ID: " + orderId, e);
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cargar los detalles del pedido");
            }
        }
    }

    
    private void calculateOrderNumber() {
    try {
        // Obtener el usuario actual
        FacesContext context = FacesContext.getCurrentInstance();
        UserTO currentUser = (UserTO) context.getExternalContext().getSessionMap().get("userLogged");

        if (currentUser != null && order != null) {
            // Obtener todas las órdenes usando orderService
            List<OrderTO> allOrders = orderService.administrationOrders(
                null,  
                null,  
                "EMPTY" 
            );

            // Filtrar las órdenes del usuario actual y ordenar por fecha de más vieja a más reciente
            List<OrderTO> userOrders = allOrders.stream()
                .filter(o -> o.getUserOrder() != null && 
                           o.getUserOrder().getIdUser() == currentUser.getIdUser())
                .sorted((o1, o2) -> o1.getDateOrder().compareTo(o2.getDateOrder())) 
                .collect(Collectors.toList());

            // Encontrar la posición de la orden actual
            for (int i = 0; i < userOrders.size(); i++) {
                if (userOrders.get(i).getIdOrder() == order.getIdOrder()) {
                    userOrderNumber = i + 1; // La primera orden es#1
                    LOGGER.log(Level.INFO, "Número de orden calculado: {0} para el pedido ID: {1}", 
                             new Object[]{userOrderNumber, order.getIdOrder()});
                    break;
                }
            }
        }
    } catch (Exception e) {
        LOGGER.log(Level.SEVERE, "Error calculating order number", e);
        userOrderNumber = 0;
    }
}


    private void parseOrderProducts() {
        try {
            orderProducts = new ArrayList<>();
            if (order != null && order.getProductsOrder() != null) {
                String[] productEntries = order.getProductsOrder().split(",");

                for (String entry : productEntries) {
                    String[] parts = entry.split("/");
                    if (parts.length == 2) {
                        int productId = Integer.parseInt(parts[0]);
                        int quantity = Integer.parseInt(parts[1]);

                        // Obtener el producto completo del servicio
                        ProductTO product = productService.getProductById(productId);
                        if (product != null) {
                            ShoppingCartProduct cartProduct = new ShoppingCartProduct(product, quantity);
                            orderProducts.add(cartProduct);
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error parsing order products", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al procesar los productos del pedido");
        }
    }

    public String formatDate(Timestamp date) {
        if (date == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM, yyyy", new Locale("es", "ES"));
        return sdf.format(date);
    }

    public double calculateSubtotal(ShoppingCartProduct product) {
        if (product != null && product.getProduct() != null) {
            return product.getProduct().getPriceProduct() * product.getProductCount();
        }
        return 0.0;
    }

    public double calculateTotal(OrderTO order) {
        try {
            if (order.getProductsOrder() == null || order.getProductsOrder().isEmpty()) {
                return 0.0;
            }

            double total = 0.0;
            String[] productEntries = order.getProductsOrder().split(",");
            for (String entry : productEntries) {
                String[] parts = entry.split("/");
                if (parts.length == 2) {
                    int quantity = Integer.parseInt(parts[1]);
                    total += quantity * 26000.0; // Precio fijo por producto
                }
            }
            return total;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error calculating total for order", e);
            return 0.0;
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, summary, detail));
        }
    }

    public OrderTO getOrder() {
        return order;
    }

    public void setOrder(OrderTO order) {
        this.order = order;
    }

    public List<ShoppingCartProduct> getOrderProducts() {
        return orderProducts;
    }

    public void setOrderProducts(List<ShoppingCartProduct> orderProducts) {
        this.orderProducts = orderProducts;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public int getUserOrderNumber() {
        return userOrderNumber;
    }
}