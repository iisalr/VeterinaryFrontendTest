package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.OrderTO;
import model.Util;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 *
 * @author Sebastián Velázquez Guillén
 */
@Named
@ApplicationScoped
public class OrderService implements Serializable {

    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger logger = Logger.getLogger(OrderService.class.getName());

    private final RestTemplate restTemplate;

    public OrderService() {
        this.restTemplate = new RestTemplate();
    }

    public OrderTO getOrderById(Integer orderId) {
        try {
            logger.log(Level.INFO, "Obteniendo orden con ID: {0}", orderId);

            ResponseEntity<OrderTO> response = restTemplate.exchange(
                    BASEURL + "/orders/ordersById?idParam=" + orderId,
                    HttpMethod.GET,
                    null,
                    OrderTO.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                OrderTO order = response.getBody();
                logger.log(Level.INFO, "Orden encontrada para usuario: {0}",
                        order.getUserOrder().getNameUser());
                return order;
            } else {
                logger.log(Level.WARNING, "Orden no encontrada. Status: {0}",
                        response.getStatusCode());
                return null;
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error getting order", e);
            throw new RuntimeException("Error getting order", e);
        }
    }

    public List<OrderTO> administrationOrders(
            Timestamp firstExactlyDateTime,
            Timestamp secondExactlyDateTime,
            String statusParam) {
        List<OrderTO> orderList = new ArrayList<>();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            HttpEntity<?> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASEURL + "/orders/ordersBySearchAdmin");

            if (firstExactlyDateTime != null) {
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                String firstFormattedDate = dateFormat.format(new Date(firstExactlyDateTime.getTime()));
                builder.queryParam("firstExactlyDateTime", firstFormattedDate);
            }

            if (secondExactlyDateTime != null) {
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                String secondFormattedDate = dateFormat.format(new Date(secondExactlyDateTime.getTime()));
                builder.queryParam("secondExactlyDateTime", secondFormattedDate);
            }

            builder.queryParam("statusParam",
                    (statusParam == null || statusParam.isEmpty()) ? "EMPTY" : statusParam);

            String finalUrl = builder.toUriString();

            ResponseEntity<List<OrderTO>> response = restTemplate.exchange(
                    finalUrl,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<OrderTO>>() {
            });

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error al obtener ordenes del servidor: {0}", e.getMessage());
        }
        return orderList;
    }

    public OrderTO productsByOrder(OrderTO order) {
        if (order == null || order.getUserOrder() == null) {
            logger.log(Level.WARNING, "Order is missing required fields");
            throw new IllegalArgumentException("Order must have orderId and userId");
        }
        try {
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken == null || authenticationToken.trim().isEmpty()) {
                logger.log(Level.SEVERE, "Authentication token is invalid");
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + authenticationToken);
            HttpEntity<?> request = new HttpEntity<>(headers);
            String url = String.format("%s/orders/productsByorder?idOrder=%s", BASEURL, order.getIdOrder());
            RestTemplate restTemplate = new RestTemplate();
            try {
                ResponseEntity<OrderTO> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        request,
                        new ParameterizedTypeReference<OrderTO>() {
                }
                );
                if (response.getStatusCode() == HttpStatus.OK) {
                    logger.log(Level.INFO, "Order products retrieved successfully");
                    return response.getBody();
                } else {
                    logger.log(Level.WARNING, "Unexpected HTTP status: {0}", response.getStatusCode());
                    return null;
                }
            } catch (HttpClientErrorException e) {
                logger.log(Level.SEVERE, "Client error retrieving order products. Status: "
                        + e.getStatusCode() + ", Error: " + e.getResponseBodyAsString(), e);
                throw e;
            } catch (HttpServerErrorException e) {
                logger.log(Level.SEVERE, "Server error retrieving order products. Status: "
                        + e.getStatusCode() + ", Error: " + e.getResponseBodyAsString(), e);
                throw e;
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error retrieving order products", e);
            throw e;
        }
    }

    public Integer createOrder(OrderTO order) {
        try {
            String url = BASEURL + "/orders/createOrder";
            logger.log(Level.INFO, "Iniciando creación de orden...");
            logger.log(Level.INFO, "URL del endpoint: {0}", url);

            String token = null;
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                ExternalContext externalContext = context.getExternalContext();
                HttpSession session = (HttpSession) externalContext.getSession(false);
                if (session != null) {
                    token = (String) session.getAttribute("authToken");
                    logger.log(Level.INFO, "Token encontrado en sesión: {0}", token != null);
                }
            }

            if (token == null || token.isEmpty()) {
                logger.severe("No se encontró token de autenticación en la sesión");
                throw new RuntimeException("No se encontró token de autenticación");
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + token);

            logger.log(Level.INFO, "Token agregado a los headers de la petición");

            // Crear la petición con los headers
            HttpEntity<OrderTO> request = new HttpEntity<>(order, headers);

            logger.log(Level.INFO, "Enviando petición autenticada al servidor...");
            ResponseEntity<Integer> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Integer.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Integer orderId = response.getBody();
                logger.log(Level.INFO, "Orden creada exitosamente con ID: {0}", orderId);
                return orderId;
            } else {
                logger.warning("La respuesta no fue exitosa o el body está vacío");
                return null;
            }

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            logger.log(Level.SEVERE, "Error HTTP del cliente: {0}, Respuesta: {1}",
                    new Object[]{e.getStatusCode(), e.getResponseBodyAsString()});
            throw new RuntimeException("Error en la petición HTTP: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error creando orden: {0}", e.getMessage());
            throw new RuntimeException("Error creating order: " + e.getMessage(), e);
        }
    }

    public OrderTO updateOrder(OrderTO order) {
        if (order == null || order.getIdOrder() <= 0) {
            throw new IllegalArgumentException("Invalid order");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<OrderTO> request = new HttpEntity<>(order, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<OrderTO> response = restTemplate.exchange(
                    BASEURL + "/orders/updateOrder",
                    HttpMethod.PUT,
                    request,
                    new ParameterizedTypeReference<OrderTO>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            } else {
                logger.log(Level.WARNING, "Failed to update order");
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error updating order", e);
        }
        return null;
    }
    
    public List<OrderTO> getOrdersByUser(Integer userId, String statusParam, String dateFrom, String dateTo) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            String token = getAuthenticationToken();
            if (token != null) {
                headers.setBearerAuth(token);
            }
            
            HttpEntity<?> entity = new HttpEntity<>(headers);

            // Construir la URL con los parámetros
            StringBuilder urlBuilder = new StringBuilder(BASEURL)
                .append("/orders/ordersBySearchClient?userParam=")
                .append(userId)
                .append("&statusParam=")
                .append(statusParam != null ? statusParam : "EMPTY");

            // Agregar fechas si están presentes
            if (dateFrom != null && !dateFrom.isEmpty()) {
                urlBuilder.append("&firstExactlyDateTime=").append(dateFrom);
            }
            if (dateTo != null && !dateTo.isEmpty()) {
                urlBuilder.append("&secondExactlyDateTime=").append(dateTo);
            }

            logger.log(Level.INFO, "Requesting URL: {0}", urlBuilder.toString());

            ResponseEntity<List<OrderTO>> response = restTemplate.exchange(
                urlBuilder.toString(),
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<List<OrderTO>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error getting orders history", e);
        }
        return new ArrayList<>();
    }


    private String getAuthenticationToken() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
                if (session != null) {
                    String token = (String) session.getAttribute("authToken");
                    if (token != null) {
                        logger.info("Found authentication token");
                        return token;
                    } else {
                        logger.warning("No token found in session");
                    }
                } else {
                    logger.warning("No session found");
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error getting authentication token: {0}", e.getMessage());
        }
        return null;
    }
}
