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
public class EstablishmentService implements Serializable {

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

    public List<EstablishmentTO> getActiveEstablishments() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            HttpEntity<Void> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = BASEURL + "/establishments/activeEstablishment";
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

    public List<EstablishmentTO> administrationEstablishments(String searchParam, String statusParam) {
        List<EstablishmentTO> establishmentList = new ArrayList<>();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<?> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/establishments/establishmentBySearchAdmin?searchParam=%s&statusParam=%s",
                    BASEURL, searchParam, statusParam);

            ResponseEntity<List<EstablishmentTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<EstablishmentTO>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }

        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error al obtener los establecimientos del servidor", e);
        }
        return establishmentList;
    }

    public void updateEstablishment(EstablishmentTO establishment) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            HttpEntity<EstablishmentTO> request = new HttpEntity<>(establishment, headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = BASEURL + "/establishments/updateEstablishment"; // Adjust the endpoint as necessary
            logger.log(Level.INFO, "Updating establishment at: {0}", url);

            ResponseEntity<Void> response = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    request,
                    Void.class
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                logger.log(Level.INFO, "Establishment updated successfully.");
            } else {
                logger.log(Level.WARNING, "Failed to update establishment: {0}", response.getStatusCode());
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error updating establishment: {0}", e.getMessage());
        }

    }
    
    public EstablishmentTO getEstablishmentById(int establishmentId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            HttpEntity request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/establishments/establishmentById?id=%d", BASEURL, establishmentId);

            ResponseEntity<EstablishmentTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<EstablishmentTO>() {
            }
            );
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                EstablishmentTO establishment = response.getBody();
                if (establishment != null) {
                    logger.log(Level.INFO, "Establecimiento encontrado: {0} con ID: {1}", new Object[]{establishment.getNameEstablishment(), establishment.getIdEstablishment()});
                    return establishment;
                } else {
                    logger.warning("La respuesta del servidor es exitosa pero el establecimiento es null");
                }
            } else {
                logger.log(Level.WARNING, "Error en la respuesta del servidor: {0}", response.getStatusCodeValue());
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error al obtener el establecimiento con ID: " + establishmentId + ". Error: " + e.getMessage(), e);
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

    public boolean createEstablishment(EstablishmentTO establishment) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            HttpEntity<EstablishmentTO> request = new HttpEntity<>(establishment, headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = BASEURL + "/establishments/createEstablishment";
            logger.log(Level.INFO, "Creating establishment at: {0}", url);

            ResponseEntity<Void> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Void.class
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                logger.log(Level.INFO, "Establishment created successfully.");
                return true;
            } else {
                logger.log(Level.WARNING, "Failed to create establishment: {0}", response.getStatusCode());
                return false;
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error creating establishment: {0}", e.getMessage());
            return false;
        }
    }
}
