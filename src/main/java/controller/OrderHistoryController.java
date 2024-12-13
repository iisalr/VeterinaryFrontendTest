/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DetailTO;
import model.OrderTO;
import model.ProductTO;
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
public class OrderHistoryController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(OrderHistoryController.class.getName());

    private static final double SHIPPING_COST = 2000.0;

    @Inject
    private OrderService orderService;

    @Inject
    private ShoppingCartService shoppingCartService;

    @Inject
    private ProductService productService;

    private UserTO currentUser;
    private List<OrderTO> orders;
    private String selectedStatus = "EMPTY";
    private Date dateFrom;
    private Date dateTo;
    private List<DetailTO> orderStatuses;
    private List<OrderTO> allUserOrders;

    @PostConstruct
    public void init() {
        orders = new ArrayList<>();
        allUserOrders = new ArrayList<>();
        orderStatuses = new ArrayList<>();
        initializeOrderStatuses();
    }

    private void initializeOrderStatuses() {
        DetailTO emptyStatus = new DetailTO();
        emptyStatus.setCodeDetail("EMPTY");
        emptyStatus.setValueDetail("Todos");
        orderStatuses.add(emptyStatus);

        DetailTO pendingStatus = new DetailTO();
        pendingStatus.setCodeDetail("PENDING_ORDER");
        pendingStatus.setValueDetail("Pendiente");
        orderStatuses.add(pendingStatus);

        DetailTO processStatus = new DetailTO();
        processStatus.setCodeDetail("PROCESS_ORDER");
        processStatus.setValueDetail("En proceso");
        orderStatuses.add(processStatus);

        DetailTO completedStatus = new DetailTO();
        completedStatus.setCodeDetail("COMPLETED_ORDER");
        completedStatus.setValueDetail("Completado");
        orderStatuses.add(completedStatus);

        DetailTO cancelledStatus = new DetailTO();
        cancelledStatus.setCodeDetail("CANCELLED_ORDER");
        cancelledStatus.setValueDetail("Cancelado");
        orderStatuses.add(cancelledStatus);
    }

    public void onPageLoad() {
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            currentUser = (UserTO) externalContext.getSessionMap().get("userLogged");

            if (currentUser != null) {
                loadOrders();
            } else {
                LOGGER.warning("No hay usuario en sesión");
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se encontró el usuario en sesión");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error initializing order history", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al inicializar el historial de pedidos");
        }
    }

    public void loadOrders() {
        try {
            if (currentUser != null) {
                String fromDateStr = dateFrom != null
                        ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateFrom) : null;
                String toDateStr = dateTo != null
                        ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateTo) : null;

                orders = orderService.getOrdersByUser(
                        currentUser.getIdUser(),
                        selectedStatus,
                        fromDateStr,
                        toDateStr
                );

                // odenar los pedidos de menos reciente a más reciente
                orders.sort((o1, o2) -> o1.getDateOrder().compareTo(o2.getDateOrder()));

                // para cada orden, precarga los productos
                for (OrderTO order : orders) {
                    double total = calculateTotal(order);
                    LOGGER.log(Level.INFO, "Orden {0} cargada con total: {1}",
                            new Object[]{order.getIdOrder(), total});
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading orders", e);
            orders = new ArrayList<>();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar los pedidos");
        }
    }

    public String getUserOrderNumber(OrderTO order) {
        try {
            if (currentUser != null && order != null) {
                List<OrderTO> userOrders = orderService.getOrdersByUser(
                        currentUser.getIdUser(),
                        "EMPTY",
                        null,
                        null
                );

                // ordenar las pedidos por fecha de menos reciente a más reciente
                userOrders.sort((o1, o2) -> o1.getDateOrder().compareTo(o2.getDateOrder()));

                for (int i = 0; i < userOrders.size(); i++) {
                    if (userOrders.get(i).getIdOrder() == order.getIdOrder()) {
                        return "Pedido #" + (i + 1);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting order number", e);
        }
        return "Pedido";
    }

    public String formatDate(Timestamp date) {
        if (date == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM, yyyy", new Locale("es", "ES"));
        return sdf.format(date);
    }

    public int getItemCount(String productsOrder) {
        if (productsOrder == null || productsOrder.isEmpty()) {
            return 0;
        }
        try {
            String[] productEntries = productsOrder.split(",");
            int totalItems = 0;
            for (String entry : productEntries) {
                String[] parts = entry.split("/");
                if (parts.length == 2) {
                    totalItems += Integer.parseInt(parts[1]);
                }
            }
            return totalItems;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error calculating item count", e);
            return 0;
        }
    }

    public double calculateTotal(OrderTO order) {
        try {
            if (order == null || order.getProductsOrder() == null || order.getProductsOrder().isEmpty()) {
                return 0.0;
            }

            double subtotal = 0.0;
            String[] productEntries = order.getProductsOrder().split(",");

            for (String entry : productEntries) {
                try {
                    String[] parts = entry.trim().split("/");
                    if (parts.length == 2) {
                        int productId = Integer.parseInt(parts[0].trim());
                        int quantity = Integer.parseInt(parts[1].trim());

                        ProductTO product = productService.getProductById(productId);
                        if (product != null) {
                            LOGGER.log(Level.INFO, "Producto ID: {0}, Precio: {1}, Cantidad: {2}",
                                    new Object[]{productId, product.getPriceProduct(), quantity});
                            subtotal += product.getPriceProduct() * quantity;
                        } else {
                            LOGGER.warning("Producto no encontrado con ID: " + productId);
                        }
                    }
                } catch (NumberFormatException e) {
                    LOGGER.log(Level.SEVERE, "Error parsing product entry: " + entry, e);
                }
            }

            double total = subtotal + SHIPPING_COST;
            LOGGER.log(Level.INFO, "Total calculado para orden {0}: {1}",
                    new Object[]{order.getIdOrder(), total});
            return total;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error calculating total for order: " + order.getIdOrder(), e);
            return 0.0;
        }
    }

    public String formatTotal(OrderTO order) {
        double total = calculateTotal(order);
        return String.format("%,.2f", total);
    }

    public String repeatOrder(OrderTO order) {
        try {
            if (shoppingCartService == null) {
                LOGGER.severe("ShoppingCartService no está inyectado");
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error interno del sistema");
                return null;
            }

            // obtene el carrito actual
            ShoppingCartTO cart = shoppingCartService.getShoppingCartByUser(currentUser);

            if (cart == null) {
                // si no existe el carrito, crear uno nuevo
                cart = new ShoppingCartTO();
                cart.setUserShoppingCart(currentUser);
                cart = shoppingCartService.createShoppingCart(cart);

                if (cart == null) {
                    throw new Exception("No se pudo crear el carrito de compras");
                }
            }

            // asegurarse de que la orden tiene productos
            if (order != null && order.getProductsOrder() != null && !order.getProductsOrder().isEmpty()) {
                // opiar los productos de la orden al carrito
                cart.setProductsShoppingCart(order.getProductsOrder().trim());

                // actualizar el carrito
                ShoppingCartTO updatedCart = shoppingCartService.updateShoppingCart(cart);

                if (updatedCart != null) {
                    LOGGER.info("Carrito actualizado exitosamente con productos de la orden: " + order.getIdOrder());
                    // forzar la actualización de los totales en el ShoppingCartController
                    FacesContext context = FacesContext.getCurrentInstance();
                    ShoppingCartController cartController = context.getApplication()
                            .evaluateExpressionGet(context, "#{shoppingCartController}",
                                    ShoppingCartController.class);

                    if (cartController != null) {
                        cartController.init(); // esto recarga los productos y recalcula los totales
                    }

                    addMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Productos agregados al carrito");
                    return "/shoppingCart?faces-redirect=true";
                } else {
                    throw new Exception("Error al actualizar el carrito");
                }
            } else {
                LOGGER.warning("Orden vacía o sin productos");
                addMessage(FacesMessage.SEVERITY_WARN, "Aviso", "El pedido no contiene productos");
                return null;
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al repetir el pedido", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo repetir el pedido");
            return null;
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, summary, detail));
        }
    }

    public void onFilterChange() {
        try {
            if (currentUser != null) {
                // Formatear las fechas si están presentes
                String fromDateStr = dateFrom != null
                        ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateFrom) : null;
                String toDateStr = dateTo != null
                        ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateTo) : null;

                // Cargar órdenes con filtros
                orders = orderService.getOrdersByUser(
                        currentUser.getIdUser(),
                        selectedStatus,
                        fromDateStr,
                        toDateStr
                );

                LOGGER.log(Level.INFO, "Filtros aplicados: estado={0}, desde={1}, hasta={2}",
                        new Object[]{selectedStatus, fromDateStr, toDateStr});
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al aplicar filtros", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Error", "No se pudieron aplicar los filtros"));
        }
    }

    public void clearFilters() {
        selectedStatus = "EMPTY";
        dateFrom = null;
        dateTo = null;
        loadOrders();
    }

    public double getShippingCost() {
        return SHIPPING_COST;
    }

    public String goToDetails(Integer orderId) {
        return "/orderDetails.xhtml?faces-redirect=true&orderId=" + orderId;
    }

    public List<OrderTO> getOrders() {
        return orders;
    }

    public void setOrders(List<OrderTO> orders) {
        this.orders = orders;
    }

    public UserTO getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(UserTO currentUser) {
        this.currentUser = currentUser;
    }

    public String getSelectedStatus() {
        return selectedStatus;
    }

    public void setSelectedStatus(String selectedStatus) {
        this.selectedStatus = selectedStatus;
    }

    public Date getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(Date dateFrom) {
        this.dateFrom = dateFrom;
    }

    public Date getDateTo() {
        return dateTo;
    }

    public void setDateTo(Date dateTo) {
        this.dateTo = dateTo;
    }

    public List<DetailTO> getOrderStatuses() {
        return orderStatuses;
    }
}