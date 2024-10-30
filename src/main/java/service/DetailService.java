package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DetailTO;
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
 * @author Sebastián Velázquez Guillén
 */
@Named
@ApplicationScoped
public class DetailService implements Serializable {

    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger LOGGER = Logger.getLogger(DetailService.class.getName());
    
    public List<DetailTO> detailsByMaster(String masterCodeParam) {
        List<DetailTO> detailList = new ArrayList<>();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            
            HttpEntity<?> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();
            
            String url = String.format("%s/details/detailsByMaster?masterCode=%s",
                    BASEURL, masterCodeParam);
            
            ResponseEntity<List<DetailTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<List<DetailTO>>() {}
            );
            
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }
            
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener detalles del servidor", e);
        }
        return detailList;
    }
    
    public DetailTO detailsByCode(String detailCodeParam) {
        DetailTO detail = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            
            HttpEntity<DetailTO> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();
            
            String url = String.format("%s/details/detailByCode?detailCode=%s",
                    BASEURL, detailCodeParam);
            
            ResponseEntity<DetailTO> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<DetailTO>() {}
            );
            
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }
            
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener detalles del servidor", e);
        }
        return detail;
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
