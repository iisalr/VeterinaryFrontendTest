
package service;

import jakarta.enterprise.context.ApplicationScoped;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 *
 * @author Sebastián Velázquez Guillén
 */
@Named
@ApplicationScoped
public class OrderService implements Serializable{
    
    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger logger = Logger.getLogger(OrderService.class.getName());
    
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
            
            // Construir la URL base
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASEURL + "/orders/ordersBySearchAdmin");
            
            // Añadir parámetros solo si existen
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
            
            // Siempre añadir el statusParam
            builder.queryParam("statusParam", 
                (statusParam == null || statusParam.isEmpty()) ? "EMPTY" : statusParam);
            
            // Obtener la URL final y loggearla para debug
            String finalUrl = builder.toUriString();
            logger.log(Level.INFO, "URL de la solicitud: {0}", finalUrl);
            
            ResponseEntity<List<OrderTO>> response = restTemplate.exchange(
                    finalUrl,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<OrderTO>>() {
            });
            
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }
            
            // Loggear el código de estado si no es exitoso
            logger.log(Level.WARNING, "Código de estado HTTP: {0}", response.getStatusCodeValue());
            
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error al obtener ordenes del servidor: {0}", e.getMessage());
        }
        return orderList;
    }
    
    public OrderTO createOrder(OrderTO order) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            HttpEntity<OrderTO> request = new HttpEntity<>(order, headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = BASEURL + "/orders/createOrder";
            logger.log(Level.INFO, "Creating order at: {0}", url);

            ResponseEntity<OrderTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    OrderTO.class
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                logger.log(Level.INFO, "Order created successfully");
                return response.getBody();
            }

        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error creating order: {0}", e.getMessage());
            throw e;
        }
        return null;
    }
    
    public OrderTO updateOrder(OrderTO order) {
        if (order == null || order.getIdOrder()<= 0) {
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
                    new ParameterizedTypeReference<OrderTO>() {}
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
