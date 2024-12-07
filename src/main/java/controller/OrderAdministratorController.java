package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DetailTO;
import model.OrderTO;
import model.ShoppingCartProduct;
import org.primefaces.PrimeFaces;
import service.DetailService;
import service.OrderService;

/**
 *
 * @author Sebastián Velázquez Guillén
 */
@Named("orderAdministratorController")
@ViewScoped
public class OrderAdministratorController implements Serializable {

    private static final Logger logger = Logger.getLogger(OrderAdministratorController.class.getName());

    @Inject
    private OrderService orderService;
    @Inject
    private DetailService detailService;
    private List<OrderTO> orderList;
    private List<DetailTO> statusOrderList;
    private OrderTO selectedOrder;
    private String statusParam;
    private Date firstDateFilter;
    private Date secondDateFilter;
    private String dateFilterType;

    @PostConstruct
    public void init() {
        orderList = new ArrayList<>();
        selectedOrder = null;
        statusParam = "EMPTY";
        firstDateFilter = null;
        secondDateFilter = null;
        dateFilterType = "RANGE";
    }

    public void onViewLoad() {
        try {
            if (orderList.isEmpty()) {
                updateOrderData();
                getAllStatus();
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al cargar las ordenes", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No se pudieron cargar las ordenes"));
        }
    }

    public void updateOrderData() {
        try {
            Timestamp firstDateTimestamp = convertDateToTimestamp(firstDateFilter);
            Timestamp secondDateTimestamp = convertDateToTimestamp(secondDateFilter);

            List<OrderTO> results = orderService.administrationOrders(
                    firstDateTimestamp,
                    secondDateTimestamp,
                    statusParam
            );

            this.orderList = results;

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al obtener datos de ordenes", e);
        }
    }

    public void updateProduct() {
        try {
            if (this.selectedOrder != null) {
                this.selectedOrder.setStatusOrder(this.detailService.detailByCode(this.selectedOrder.getStatusOrder().getCodeDetail()));
                OrderTO orderUpdated = this.orderService.updateOrder(this.selectedOrder);
                if (orderUpdated != null) {
                    this.updateOrderData();
                    this.selectedOrder = null;
                    PrimeFaces.current().ajax().update("form");
                    PrimeFaces.current().ajax().update("updateOrderForm");
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al actualizar la orden", e);
        }

    }

    public void getOrderProducts() {
        if (this.selectedOrder != null) {
            this.selectedOrder = orderService.productsByOrder(this.selectedOrder);
        }
    }

    public double calculateTotalOrder() {
        double orderTotal = 0;
        if (selectedOrder != null && selectedOrder.getProductList() != null) {
            for (ShoppingCartProduct product : selectedOrder.getProductList()) {
                orderTotal = orderTotal + (product.getProductCount() * product.getProduct().getPriceProduct());
            }
        }
        return orderTotal;
    }

    public void removeProductOfList(ShoppingCartProduct product) {
        if (this.selectedOrder != null && this.selectedOrder.getProductList() != null) {
            for (ShoppingCartProduct forProduct : this.selectedOrder.getProductList()) {
                if (forProduct.getProduct().getIdProduct() == product.getProduct().getIdProduct()) {
                    this.selectedOrder.getProductList().remove(forProduct); 
                }
            }
        }
    }

    public void saveProductList() {
        String newProductList = null;
        if (this.selectedOrder != null && this.selectedOrder.getProductList() != null) {
            if (!this.selectedOrder.getProductList().isEmpty()) {
                for (ShoppingCartProduct forProduct : this.selectedOrder.getProductList()) {
                    if(newProductList == null){
                        newProductList = forProduct.getProduct().getIdProduct() + "/" + forProduct.getProductCount();
                    }else{
                        newProductList = newProductList + ", " + forProduct.getProduct().getIdProduct() + "/" + forProduct.getProductCount();
                    }
                    this.selectedOrder.setProductsOrder(newProductList);
                    OrderTO orderUpdated = this.orderService.updateOrder(this.selectedOrder);
                    if(orderUpdated != null){
                        
                    }
                }
                
            }else{
                FacesContext.getCurrentInstance().addMessage("null", 
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "La lista no puede quedar vacía"));
            }
        }
    }

    public void getAllStatus() {
        try {
            List<DetailTO> statusOrder = detailService.detailsByMaster("STATUS_ORDER");

            if (statusOrder != null) {
                this.statusOrderList = statusOrder;
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Información", "No se encontraron detalles de ordenes para cargar."));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al obtener el estado de las ordenes", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ocurrió un error al intentar cargar los detalles de ordenes. Inténtelo de nuevo."));
        }
    }

    public void clearFilters() {
        firstDateFilter = null;
        secondDateFilter = null;
        statusParam = "EMPTY";
    }

    public void onChangeTypeDateFilter() {
        this.clearFilters();
        PrimeFaces.current().ajax().update("form:SecondDate");
    }

    private Timestamp convertDateToTimestamp(Date date) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Timestamp queryTimestamp = new Timestamp(cal.getTimeInMillis());
        return queryTimestamp;
    }

    public List<OrderTO> getOrderList() {
        return orderList;
    }

    public void setOrderList(List<OrderTO> orderList) {
        this.orderList = orderList;
    }

    public OrderTO getSelectedOrder() {
        return selectedOrder;
    }

    public void setSelectedOrder(OrderTO selectedOrder) {
        this.selectedOrder = selectedOrder;
    }

    public String getStatusParam() {
        return statusParam;
    }

    public void setStatusParam(String statusParam) {
        this.statusParam = statusParam;
    }

    public Date getFirstDateFilter() {
        return firstDateFilter;
    }

    public void setFirstDateFilter(Date firstDateFilter) {
        this.firstDateFilter = firstDateFilter;
    }

    public Date getSecondDateFilter() {
        return secondDateFilter;
    }

    public void setSecondDateFilter(Date secondDateFilter) {
        this.secondDateFilter = secondDateFilter;
    }

    public List<DetailTO> getStatusOrderList() {
        return statusOrderList;
    }

    public void setStatusOrderList(List<DetailTO> statusOrderList) {
        this.statusOrderList = statusOrderList;
    }

    public String getDateFilterType() {
        return dateFilterType;
    }

    public void setDateFilterType(String dateFilterType) {
        this.dateFilterType = dateFilterType;
    }
}
