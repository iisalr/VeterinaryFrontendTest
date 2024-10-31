package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.AuthResponse;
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
 * @author Sebastián Velázquez Guillén
 */
@Named
@ApplicationScoped
public class UserService implements Serializable {
    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());

    public UserService() {
    }

    public AuthResponse login(String userParam, String passwordParam) {
        AuthResponse authResponseLogin = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<AuthResponse> response
                    = restTemplate.exchange(BASEURL + "/users/verifiedUser?userParam=" + userParam + "&passwordParam=" + passwordParam, HttpMethod.GET, request,
                            new ParameterizedTypeReference<AuthResponse>() {
                    });
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                authResponseLogin = response.getBody();
            } else {
                return null;
            }
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, null, e);
        }
        return authResponseLogin;
    }
    
    public Integer getIdByMail(String emailUserParam) {
        Integer userIdParam = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<Integer> response
                    = restTemplate.exchange(BASEURL + "/users/userByMail?emailUserParam=" + emailUserParam, HttpMethod.GET, request,
                            new ParameterizedTypeReference<Integer>() {
                    });
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                userIdParam = response.getBody();
            } else {
                return null;
            }
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, null, e);
        }
        return userIdParam;
    }

    public Integer register(UserTO user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<UserTO> request = new HttpEntity<>(user, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Integer> response = restTemplate.exchange(
                    BASEURL + "/users/createUser",
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<Integer>() {
            }
            );
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            } else {
                LOGGER.log(Level.WARNING,
                        "Invalid HTTP status: {0}",
                        response.getStatusCodeValue());
                throw new RuntimeException("Failed to register user. Invalid HTTP status: "
                        + response.getStatusCodeValue());
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error registering user", e);
            throw new RuntimeException("Failed to register user", e);
        }
    }

    public Integer changePassword(Integer idParam, String newPasswordParam) {
        if (idParam == null || idParam <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        if (newPasswordParam == null || newPasswordParam.isEmpty() || newPasswordParam.length() < 8) {
            throw new IllegalArgumentException("Invalid new password");
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity request = new HttpEntity<>(headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Integer> response = restTemplate.exchange(
                    BASEURL + "/users/updatePassword?idParam=" + idParam + "&passwordParam=" + newPasswordParam,
                    HttpMethod.PUT,
                    request,
                    new ParameterizedTypeReference<Integer>() {
            }
            );
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            } else {
                LOGGER.log(Level.WARNING,
                        "Invalid HTTP status: {0}",
                        response.getStatusCodeValue());
                throw new RuntimeException("Failed to update password. Invalid HTTP status: "
                        + response.getStatusCodeValue());
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error updating password", e);
            throw new RuntimeException("Failed to update password", e);
        }
    }
}
