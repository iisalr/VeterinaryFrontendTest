package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.AppointmentTO;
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
import java.util.Collections;

/**
 *
 * @author Sebastián Velázquez Guillén
 */
@Named
@ApplicationScoped
public class AppointmentService implements Serializable {

    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger LOGGER = Logger.getLogger(AppointmentService.class.getName());

    public List<Timestamp> existingAppointmentsByDate(Timestamp currentTimestamp, Integer establishmentIdParam) {
        List<Timestamp> datesList = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<List<Timestamp>> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/appointments/datesAppointmentsByEstablishment?localDateTime=%s&establishmentIdParam=%s",
                    BASEURL, currentTimestamp, establishmentIdParam);

            ResponseEntity<List<Timestamp>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<Timestamp>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener detalles del servidor", e);
        }
        return datesList;
    }

    public AppointmentTO createAppointment(AppointmentTO appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<AppointmentTO> request = new HttpEntity<>(appointment, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<AppointmentTO> response = restTemplate.exchange(
                    BASEURL + "/appointments/createAppointment",
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<AppointmentTO>() {
            }
            );
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            } else {
                LOGGER.log(Level.WARNING,
                        "Invalid HTTP status: {0}",
                        response.getStatusCodeValue());
                throw new RuntimeException("Failed to register appointment. Invalid HTTP status: "
                        + response.getStatusCodeValue());
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error registering appointment", e);
            throw new RuntimeException("Failed to register appointment", e);
        }
    }

    public AppointmentTO updateAppointment(AppointmentTO appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<AppointmentTO> request = new HttpEntity<>(appointment, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<AppointmentTO> response = restTemplate.exchange(
                    BASEURL + "/appointments/updateAppointment",
                    HttpMethod.PUT,
                    request,
                    new ParameterizedTypeReference<AppointmentTO>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            } else {
                LOGGER.log(Level.WARNING,
                        "Invalid HTTP status: {0}",
                        response.getStatusCodeValue());
                throw new RuntimeException("Failed to update appointment. Invalid HTTP status: "
                        + response.getStatusCodeValue());
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error updating appointment", e);
            throw new RuntimeException("Failed to update appointment", e);
        }
    }

    public List<AppointmentTO> getAdminAppointments(
            Timestamp firstExactlyDateTime,
            Timestamp secondExactlyDateTime,
            String appointmentTypeParam,
            Integer establishmentIdParam) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<Void> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASEURL + "/appointments/adminAppointments");

            if (firstExactlyDateTime != null) {
                builder.queryParam("firstExactlyDateTime", firstExactlyDateTime.toString());
            }

            if (secondExactlyDateTime != null) {
                builder.queryParam("secondExactlyDateTime", secondExactlyDateTime.toString());
            }

            builder.queryParam("appointmentTypeParam", appointmentTypeParam != null ? appointmentTypeParam : "EMPTY");

            if (establishmentIdParam != null) {
                builder.queryParam("establishmentIdParam", establishmentIdParam);
            }

            String url = builder.build().encode().toUriString();

            ResponseEntity<List<AppointmentTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<AppointmentTO>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }

            LOGGER.log(Level.WARNING, "Invalid HTTP status: {0}", response.getStatusCodeValue());
            return Collections.emptyList();

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error getting admin appointments", e);
            return Collections.emptyList();
        }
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
