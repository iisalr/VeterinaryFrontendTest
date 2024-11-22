
package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.EstablishmentTO;
import model.Util;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;



/**
 *
 * @author Sebastián Velázquez Guillen
 */
@Named
@ApplicationScoped
public class EstablishmentService implements Serializable{
    
    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger logger = Logger.getLogger(EstablishmentService.class.getName());
    
    public List<EstablishmentTO> getEstablishments() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            HttpEntity<Void> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = BASEURL + "/establishments/allEstablishment";
            logger.log(Level.INFO, "Getting establishments from: {0}", url);

            ResponseEntity<List<EstablishmentTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<EstablishmentTO>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                List<EstablishmentTO> establishments = response.getBody();
                logger.log(Level.INFO, "Retrieved {0} establishments",
                        establishments != null ? establishments.size() : 0);
                return establishments;
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error getting establishments: {0}", e.getMessage());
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
