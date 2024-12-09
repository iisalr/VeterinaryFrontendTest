/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import model.AppointmentTO;
import model.DetailTO;
import model.EstablishmentTO;
import model.UserTO;
import service.AppointmentService;
import service.DetailService;
import service.EstablishmentService;

/**
 *
 * @author Isabella Lozano Ramos
 */
@Named("appointmentHistoryController")
@ViewScoped
public class AppointmentHistoryController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(AppointmentHistoryController.class.getName());

    @Inject
    private AppointmentService appointmentService;

    @Inject
    private DetailService detailService;

    @Inject
    private EstablishmentService establishmentService;

    private List<AppointmentTO> appointments;
    private List<DetailTO> appointmentTypes;
    private List<EstablishmentTO> establishments;
    private boolean initialized;

    // para los filtros
    private Integer selectedEstablishment;
    private String selectedAppointmentType;
    private Date dateFrom;
    private Date dateTo;

    @PostConstruct
    public void init() {
        appointments = new ArrayList<>();
        appointmentTypes = new ArrayList<>();
        establishments = new ArrayList<>();
        initialized = false;
    }

    public void onPageLoad() {
        if (!initialized) {
            loadInitialData();
            initialized = true;
        }
    }

    private void loadInitialData() {
        try {
            // Obtiene el token primero para asegurar la autenticación
            String token = getAuthToken();
            if (token == null) {
                LOGGER.warning("No se encontró token de autenticación");
                return;
            }

            //  cargar los tipos de citas
            try {
                appointmentTypes = detailService.detailsByMaster("TYPE_APPOINTMENT");
                LOGGER.log(Level.INFO, "Loaded {0} appointment types",
                        appointmentTypes != null ? appointmentTypes.size() : 0);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error loading appointment types", e);
                appointmentTypes = new ArrayList<>();
            }

            //  cargar establecimientos
            try {
                establishments = establishmentService.getEstablishments();
                LOGGER.log(Level.INFO, "Loaded {0} establishments",
                        establishments != null ? establishments.size() : 0);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error loading establishments", e);
                establishments = new ArrayList<>();
            }

            // cargar citas del usuario
            loadUserAppointments();

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in loadInitialData", e);
        }
    }

    private String getAuthToken() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
                if (session != null) {
                    return (String) session.getAttribute("authToken");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting auth token", e);
        }
        return null;
    }

    private void loadUserAppointments() {
        try {
            UserTO user = getCurrentUser();
            if (user != null) {
                LOGGER.log(Level.INFO, "Loading appointments for user ID: {0}", user.getIdUser());
                appointments = appointmentService.getAppointmentsByUser(user.getIdUser());

                System.out.println("Citas cargadas: " + (appointments != null ? appointments.size() : 0));

                if (appointments != null) {
                    appointments.sort((a1, a2)
                            -> a2.getDateAppointment().compareTo(a1.getDateAppointment()));
                } else {
                    appointments = new ArrayList<>();
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading appointments", e);
            appointments = new ArrayList<>();
        }
    }

    private UserTO getCurrentUser() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                return (UserTO) context.getExternalContext().getSessionMap().get("userLogged");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting current user", e);
        }
        return null;
    }

    private void showMessage(String summary, String detail) {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                context.addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, detail));
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error showing message", e);
        }
    }

    public void applyFilters() {
        try {
            LOGGER.log(Level.INFO, "Applying filters - Establishment: {0}, Type: {1}",
                    new Object[]{selectedEstablishment, selectedAppointmentType});

            UserTO user = getCurrentUser();
            if (user != null) {
                // Convertir fechas a formato 
                String fromDateStr = dateFrom != null
                        ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateFrom) : null;
                String toDateStr = dateTo != null
                        ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateTo) : null;

                LOGGER.log(Level.INFO, "Date range: {0} to {1}", new Object[]{fromDateStr, toDateStr});

                // Obteniene las citas
                List<AppointmentTO> allAppointments = appointmentService.clientAppointments(
                        fromDateStr,
                        toDateStr,
                        selectedAppointmentType != null ? selectedAppointmentType : "EMPTY",
                        selectedEstablishment,
                        getCurrentUser().getIdUser()
                        
                );

                // Filtrar por el usuario actual
                appointments = allAppointments.stream()
                        .filter(app -> app.getUserAppointment() != null
                        && app.getUserAppointment().getIdUser() == user.getIdUser())
                        .collect(Collectors.toList());

                // Si hay un establecimiento seleccionado, filtrar por él
                if (selectedEstablishment != null) {
                    appointments = appointments.stream()
                            .filter(app -> app.getEstablishmentAppointment().getIdEstablishment()
                            .equals(selectedEstablishment))
                            .collect(Collectors.toList());
                }

                // Ordenar de más reciente a menos reciente
                appointments.sort((a1, a2)
                        -> a2.getDateAppointment().compareTo(a1.getDateAppointment()));

                LOGGER.log(Level.INFO, "Found {0} appointments for user {1} after filtering",
                        new Object[]{appointments.size(), user.getIdUser()});
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error applying filters", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Error", "No se pudieron aplicar los filtros"));
        }
    }

    public void clearFilters() {
        LOGGER.info("Clearing all filters");
        selectedEstablishment = null;
        selectedAppointmentType = null;
        dateFrom = null;
        dateTo = null;
        loadUserAppointments();
    }

    public List<AppointmentTO> getAppointments() {
        return appointments;
    }

    public void setAppointments(List<AppointmentTO> appointments) {
        this.appointments = appointments;
    }

    public List<DetailTO> getAppointmentTypes() {
        return appointmentTypes;
    }

    public void setAppointmentTypes(List<DetailTO> appointmentTypes) {
        this.appointmentTypes = appointmentTypes;
    }

    public List<EstablishmentTO> getEstablishments() {
        return establishments;
    }

    public void setEstablishments(List<EstablishmentTO> establishments) {
        this.establishments = establishments;
    }

    public Integer getSelectedEstablishment() {
        return selectedEstablishment;
    }

    public void setSelectedEstablishment(Integer selectedEstablishment) {
        this.selectedEstablishment = selectedEstablishment;
    }

    public String getSelectedAppointmentType() {
        return selectedAppointmentType;
    }

    public void setSelectedAppointmentType(String selectedAppointmentType) {
        this.selectedAppointmentType = selectedAppointmentType;
    }

    public Date getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(Date dateFrom) {
        this.dateFrom = dateFrom;
    }

    public Date getDateTo() {
        return dateTo;
    }

    public void setDateTo(Date dateTo) {
        this.dateTo = dateTo;
    }
}