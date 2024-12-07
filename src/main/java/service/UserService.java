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

    public List<UserTO> administrationUsers(String searchParam, String statusParam,
            String rolParam) {
        List<UserTO> userList = new ArrayList<>();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<?> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/users/usersBySearch?searchParam=%s&statusParam=%s&rolParam=%s",
                    BASEURL, searchParam, statusParam, rolParam);

            ResponseEntity<List<UserTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<UserTO>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener usuarios del servidor", e);
        }
        return userList;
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

    public UserTO updateUser(UserTO user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        try {
            LOGGER.log(Level.INFO, "Updating user - ID: {0}, Email: {1}, Type: {2}, Status: {3}",
                    new Object[]{
                        user.getIdUser(),
                        user.getEmailUser(),
                        user.getTypeUser() != null ? user.getTypeUser().getCodeDetail() : "null",
                        user.getStatusUser() != null ? user.getStatusUser().getCodeDetail() : "null"
                    });

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
                LOGGER.info("Token added to headers for update");
            } else {
                LOGGER.warning("No authentication token found");
                return null;
            }

            HttpEntity<UserTO> request = new HttpEntity<>(user, headers);
            RestTemplate restTemplate = new RestTemplate();

            LOGGER.info("Sending update request to: " + BASEURL + "/users/updateUser");

            ResponseEntity<UserTO> response = restTemplate.exchange(
                    BASEURL + "/users/updateUser",
                    HttpMethod.PUT,
                    request,
                    new ParameterizedTypeReference<UserTO>() {
            });

            if (response.getStatusCode().is2xxSuccessful()) {
                LOGGER.info("User updated successfully with ID: " + user.getIdUser());
                return response.getBody();
            } else {
                LOGGER.log(Level.WARNING, "Update failed with status: {0}", response.getStatusCode());
                return null;
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error updating user: {0}", e.getMessage());
            return null;
        }
    }

    public UserTO getUserById(int userId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            HttpEntity request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/users/userById?idParam=%d", BASEURL, userId);

            ResponseEntity<UserTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<UserTO>() {
            }
            );
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                UserTO user = response.getBody();
                if (user != null) {
                    LOGGER.log(Level.INFO, "Usuario encontrado: {0} con ID: {1}", new Object[]{user.getNameUser(), user.getIdUser()});
                    return user;
                } else {
                    LOGGER.warning("La respuesta del servidor es exitosa pero el usuario es null");
                }
            } else {
                LOGGER.log(Level.WARNING, "Error en la respuesta del servidor: {0}", response.getStatusCodeValue());
            }
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener el usuario con ID: " + userId + ". Error: " + e.getMessage(), e);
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
