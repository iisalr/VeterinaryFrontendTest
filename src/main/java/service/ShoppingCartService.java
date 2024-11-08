package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.ShoppingCartTO;
import model.UserTO;
import model.Util;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 *
 * @Author: Marcelo Villalobos Ali
 */
@Named
@ApplicationScoped
public class ShoppingCartService implements Serializable {
    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger LOGGER = Logger.getLogger(ShoppingCartService.class.getName());

    public ShoppingCartService() {
    }

    public ShoppingCartTO getShoppingCartByUser(UserTO user) {
        ShoppingCartTO shoppingCart = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            
            HttpEntity request = new HttpEntity<>(headers);

            RestTemplate restTemplate = new RestTemplate();
            
            String url = String.format("%s/shoppingcarts/shoppingCartByUser?idUserParam=%s", BASEURL, user.getIdUser());

            ResponseEntity<ShoppingCartTO> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<ShoppingCartTO>() {}
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error fetching shopping cart by user", e);
        }
        return shoppingCart;
    }

    public ShoppingCartTO updateShoppingCart(ShoppingCartTO shoppingCart) {
        if (shoppingCart == null || shoppingCart.getIdShoppingCart() <= 0) {
            throw new IllegalArgumentException("Invalid shopping cart");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            
            HttpEntity<ShoppingCartTO> request = new HttpEntity<>(shoppingCart, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<ShoppingCartTO> response = restTemplate.exchange(
                    BASEURL + "/shoppingcarts/updateShoppingCart",
                    HttpMethod.PUT,
                    request,
                    new ParameterizedTypeReference<ShoppingCartTO>() {}
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            } else {
                LOGGER.log(Level.WARNING, "Failed to update shopping cart");
            }
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error updating shopping cart", e);
        }
        return null;
    }

    public ShoppingCartTO createShoppingCart(ShoppingCartTO shoppingCart) {
        if (shoppingCart == null || shoppingCart.getUserShoppingCart() == null) {
            throw new IllegalArgumentException("Shopping cart or user cannot be null");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            
            HttpEntity<ShoppingCartTO> request = new HttpEntity<>(shoppingCart, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<ShoppingCartTO> response = restTemplate.exchange(
                    BASEURL + "/shoppingcarts/createShoppingCart",
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<ShoppingCartTO>() {}
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            } else {
                LOGGER.log(Level.WARNING, "Failed to create shopping cart");
            }
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error creating shopping cart", e);
        }
        return null;
    }
    
    private String getAuthenticationToken() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
                if (session != null) {
                    return (String) session.getAttribute("authToken");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error al obtener el token de autenticación", e);
        }
        return null;
    }
}
