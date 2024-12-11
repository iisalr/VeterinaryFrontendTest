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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DetailTO;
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
public class OrderHistoryController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(OrderHistoryController.class.getName());

    @Inject
    private OrderService orderService;

    @Inject
    private ShoppingCartService shoppingCartService;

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
            UserTO user = getCurrentUser();
            if (user != null) {
                
                String fromDateStr = dateFrom != null
                        ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateFrom) : null;
                String toDateStr = dateTo != null
                        ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateTo) : null;
                
                // Cargar órdenes con los filtros actuales
                orders = orderService.getOrdersByUser(
                        user.getIdUser(),
                        selectedStatus,
                        fromDateStr,
                        toDateStr
                );

                // Guardar todas las órdenes del usuario sin filtros
                allUserOrders = orderService.getOrdersByUser(
                        user.getIdUser(),
                        "EMPTY",
                        null,
                        null
                );

                LOGGER.log(Level.INFO, "Se cargaron {0} órdenes para el usuario {1}",
                        new Object[]{orders.size(), user.getIdUser()});
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading orders", e);
            orders = new ArrayList<>();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar los pedidos");
        }
    }

    public int getUserOrderNumber(OrderTO order) {
        if (order == null || allUserOrders == null || allUserOrders.isEmpty()) {
            return 0;
        }

        // Ordenar las órdenes por fecha
        List<OrderTO> sortedOrders = new ArrayList<>(allUserOrders);
        sortedOrders.sort((o1, o2) -> o1.getDateOrder().compareTo(o2.getDateOrder()));

        // Encontrar la posición
        for (int i = 0; i < sortedOrders.size(); i++) {
            if (sortedOrders.get(i).getIdOrder() == order.getIdOrder()) {
                return i + 1;
            }
        }
        return 0;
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

    public String repeatOrder(OrderTO order) {
        try {
            if (shoppingCartService == null) {
                LOGGER.severe("ShoppingCartService no está inyectado");
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error interno del sistema");
                return null;
            }

            // Obtener el carrito actual
            ShoppingCartTO cart = shoppingCartService.getShoppingCartByUser(currentUser);

            if (cart == null) {
                // Si no existe el carrito, crear uno nuevo
                cart = new ShoppingCartTO();
                cart.setUserShoppingCart(currentUser);
                cart = shoppingCartService.createShoppingCart(cart);

                if (cart == null) {
                    throw new Exception("No se pudo crear el carrito de compras");
                }
            }

            // Asegurarse de que la orden tiene productos
            if (order != null && order.getProductsOrder() != null && !order.getProductsOrder().isEmpty()) {
                cart.setProductsShoppingCart("");

                // Copiar los productos de la orden al carrito
                String productsToAdd = order.getProductsOrder().trim();
                cart.setProductsShoppingCart(productsToAdd);

                // Actualizar el carrito
                ShoppingCartTO updatedCart = shoppingCartService.updateShoppingCart(cart);

                if (updatedCart != null) {
                    LOGGER.info("Carrito actualizado exitosamente con productos de la orden: " + order.getIdOrder());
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