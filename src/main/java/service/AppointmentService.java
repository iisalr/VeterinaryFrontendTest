package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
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
import java.util.ArrayList;
import java.util.Date;
import org.springframework.web.util.UriComponentsBuilder;

/*
@author Isabella Lozano Ramos
 */
@Named
@ApplicationScoped
public class AppointmentService implements Serializable {

    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger logger = Logger.getLogger(AppointmentService.class.getName());

    public List<AppointmentTO> administrationAppointments(
            Timestamp firstExactlyDateTime,
            Timestamp secondExactlyDateTime,
            String appointmentTypeParam,
            String appointmentStatusParam,
            Integer establishmentIdParam) {
        List<AppointmentTO> appointmentList = new ArrayList<>();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<?> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String formattedFirstDateTime = null;
            String formattedSecondDateTime = null;

            if (firstExactlyDateTime != null) {
                formattedFirstDateTime = dateFormat.format(new Date(firstExactlyDateTime.getTime()));
            }

            if (secondExactlyDateTime != null) {
                formattedSecondDateTime = dateFormat.format(new Date(secondExactlyDateTime.getTime()));
            }

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASEURL + "/appointments/adminAppointments");

            if (formattedFirstDateTime != null) {
                builder.queryParam("firstExactlyDateTime", formattedFirstDateTime);
            }
            if (formattedSecondDateTime != null) {
                builder.queryParam("secondExactlyDateTime", formattedSecondDateTime);
            }

            builder.queryParam("appointmentTypeParam",
                    (appointmentTypeParam == null || appointmentTypeParam.isEmpty()) ? "EMPTY" : appointmentTypeParam);
            
            builder.queryParam("appointmentStatusParam",
                    (appointmentStatusParam == null || appointmentStatusParam.isEmpty()) ? "EMPTY" : appointmentStatusParam);

            if (establishmentIdParam != null) {
                builder.queryParam("establishmentIdParam", establishmentIdParam);
            }

            ResponseEntity<List<AppointmentTO>> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<AppointmentTO>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error al obtener citas del servidor", e);
        }
        return appointmentList;
    }
    
    public List<AppointmentTO> clientAppointments(
            String firstExactlyDateTime,
            String secondExactlyDateTime,
            String appointmentTypeParam,
            Integer establishmentIdParam,
            Integer idUser) {
        List<AppointmentTO> appointmentList = new ArrayList<>();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<?> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String formattedFirstDateTime = null;
            String formattedSecondDateTime = null;

            if (firstExactlyDateTime != null && !firstExactlyDateTime.isEmpty()) {
                try {
                    Timestamp timestamp = Timestamp.valueOf(firstExactlyDateTime);
                    formattedFirstDateTime = dateFormat.format(new Date(timestamp.getTime()));
                } catch (IllegalArgumentException e) {
                    logger.log(Level.WARNING, "Invalid first date format: {0}", firstExactlyDateTime);
                }
            }

            if (secondExactlyDateTime != null && !secondExactlyDateTime.isEmpty()) {
                try {
                    Timestamp timestamp = Timestamp.valueOf(secondExactlyDateTime);
                    formattedSecondDateTime = dateFormat.format(new Date(timestamp.getTime()));
                } catch (IllegalArgumentException e) {
                    logger.log(Level.WARNING, "Invalid second date format: {0}", secondExactlyDateTime);
                }
            }

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASEURL + "/appointments/clientAppointments");

            if (formattedFirstDateTime != null) {
                builder.queryParam("firstExactlyDateTime", formattedFirstDateTime);
            }
            if (formattedSecondDateTime != null) {
                builder.queryParam("secondExactlyDateTime", formattedSecondDateTime);
            }

            builder.queryParam("appointmentTypeParam",
                    (appointmentTypeParam == null || appointmentTypeParam.isEmpty()) ? "EMPTY" : appointmentTypeParam);

            if (establishmentIdParam != null) {
                builder.queryParam("establishmentIdParam", establishmentIdParam);
            }
            
            builder.queryParam("idUser", idUser);

            ResponseEntity<List<AppointmentTO>> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<AppointmentTO>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error al obtener citas del servidor", e);
        }
        return appointmentList;
    }

    public List<Timestamp> existingAppointmentsByDate(Timestamp currentTimestamp, Integer establishmentIdParam) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            HttpEntity<Void> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String formattedDate = dateFormat.format(new Date(currentTimestamp.getTime()));

            String url = UriComponentsBuilder.fromHttpUrl(BASEURL + "/appointments/datesAppointmentsByEstablishment")
                    .queryParam("localDateTime", formattedDate)
                    .queryParam("establishmentIdParam", establishmentIdParam)
                    .build()
                    .encode()
                    .toUriString();

            logger.log(Level.INFO, "Getting busy appointments from: {0}", url);

            ResponseEntity<List<Timestamp>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<Timestamp>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                List<Timestamp> busyDates = response.getBody();
                if (busyDates != null) {
                    logger.log(Level.INFO, "Retrieved {0} busy appointments", busyDates.size());
                }
                return busyDates != null ? busyDates : new ArrayList<>();
            }

        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error getting busy appointments: {0}", e.getMessage());
        }
        return new ArrayList<>();
    }

    public AppointmentTO createAppointment(AppointmentTO appointment) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            HttpEntity<AppointmentTO> request = new HttpEntity<>(appointment, headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = BASEURL + "/appointments/createAppointment";
            logger.log(Level.INFO, "Creating appointment at: {0}", url);

            ResponseEntity<AppointmentTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    AppointmentTO.class
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                logger.log(Level.INFO, "Appointment created successfully");
                return response.getBody();
            }

        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error creating appointment: {0}", e.getMessage());
            throw e;
        }
        return null;
    }

    public List<AppointmentTO> getAppointmentsByUser(Integer userId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            HttpEntity<Void> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = UriComponentsBuilder.fromHttpUrl(BASEURL + "/appointments/appointmentsByUser")
                    .queryParam("userIdParam", userId)
                    .toUriString();

            logger.log(Level.INFO, "Getting appointments for user: {0}", userId);

            ResponseEntity<List<AppointmentTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<AppointmentTO>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                List<AppointmentTO> appointments = response.getBody();
                logger.log(Level.INFO, "Retrieved {0} appointments for user",
                        appointments != null ? appointments.size() : 0);
                return appointments;
            }

        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error getting appointments for user: {0}", e.getMessage());
        }
        return new ArrayList<>();
    }
    
    public AppointmentTO updateAppointment(AppointmentTO appointment) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Add authorization header if authentication token exists
            String authToken = getAuthenticationToken();
            if (authToken != null) {
                headers.set("Authorization", "Bearer " + authToken);
            }

            // Create request entity
            HttpEntity<AppointmentTO> request = new HttpEntity<>(appointment, headers);
            RestTemplate restTemplate = new RestTemplate();

            // Define the update endpoint
            String url = BASEURL + "/appointments/updateAppointment";
            logger.log(Level.INFO, "Updating appointment at: {0}", url);

            // Send PUT request
            ResponseEntity<AppointmentTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    request,
                    AppointmentTO.class
            );

            // Check HTTP status code and return the updated appointment
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                logger.log(Level.INFO, "Appointment updated successfully: {0}", response.getBody());
                return response.getBody();
            }
        } catch (RestClientException e) {
            logger.log(Level.SEVERE, "Error updating appointment: {0}", e.getMessage());
            throw e;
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