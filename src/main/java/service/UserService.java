
package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.AuthResponse;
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
//@Service
public class UserService implements Serializable{
    
    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());

    public UserService() {
    }
    
    public AuthResponse login(String userPram, String passwordParam) {
        AuthResponse authResponseLogin = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            //AuthResponse authResponse = GetJWT.getJWT();
            //if (authResponse != null) {
            //    headers.setBearerAuth(authResponse.getToken());
            //}
            HttpEntity request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<AuthResponse> response
                    = restTemplate.exchange("http://localhost:8080/VeterinaryBackendTest/api/users/verifiedUser?userPram="+userPram+"&passwordParam="+passwordParam, HttpMethod.GET, request,
                            
                            new ParameterizedTypeReference<AuthResponse>() {
                    });
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                authResponseLogin = response.getBody();
            }
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, null, e);
        }
        return authResponseLogin;
    }
}
