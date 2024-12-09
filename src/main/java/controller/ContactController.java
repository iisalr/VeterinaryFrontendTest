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
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.EstablishmentTO;
import service.EstablishmentService;

/**
 *
 * @author Isabella Lozano Ramos
 */
@Named
@ViewScoped
public class ContactController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(ContactController.class.getName());

    @Inject
    private EstablishmentService establishmentService;

    private List<EstablishmentTO> establishments;
    private boolean initialized;

    @PostConstruct
    public void init() {
        establishments = new ArrayList<>();
        initialized = false;
    }

    public void onPageLoad() {
        if (!initialized) {
            loadEstablishments();
            initialized = true;
        }
    }

    private void loadEstablishments() {
        try {
            establishments = establishmentService.getActiveEstablishments();
            LOGGER.log(Level.INFO, "Loaded {0} establishments",
                    establishments != null ? establishments.size() : 0);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading establishments", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Error", "No se pudo cargar la informaciÃ³n de contacto"));
        }
    }

    public String getEstablishmentsJson() {
        try {
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < establishments.size(); i++) {
                EstablishmentTO est = establishments.get(i);
                if (i > 0) {
                    json.append(",");
                }
                json.append("{")
                        .append("\"idEstablishment\":").append(est.getIdEstablishment()).append(",")
                        .append("\"nameEstablishment\":\"").append(est.getNameEstablishment()).append("\",")
                        .append("\"locationEstablishment\":\"").append(est.getLocationEstablishment()).append("\"")
                        .append("}");
            }
            json.append("]");
            return json.toString();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error converting establishments to JSON", e);
            return "[]";
        }
    }

    public String getEstablishmentStatus() {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(Calendar.MINUTE);
        int dayOfWeek = now.get(Calendar.DAY_OF_WEEK);

        //  Domingo
        if (dayOfWeek == Calendar.SUNDAY) {
            if (currentHour < 8) {
                return "closed";
            } else if (currentHour == 9 && currentMinute < 0) {
                return "closed";
            } else if (currentHour >= 14) {
                return "closed";
            } else if (currentHour == 12 && currentMinute >= 00) {
                return "closing-soon";
            }
            return "open";
        }

        // Lunes a Sabado
        if (currentHour < 8) {
            return "closed";
        } else if (currentHour == 7 && currentMinute < 0) {
            return "closed";
        } else if (currentHour >= 17) {
            return "closed";
        } else if (currentHour == 16 && currentMinute >= 0) {
            return "closing-soon";
        }
        return "open";
    }

    public String getStatusText(String status) {
        switch (status) {
            case "open":
                return "Abierto ahora";
            case "closed":
                return "Cerrado ahora";
            case "closing-soon":
                return "Estamos por cerrar";
            default:
                return "";
        }
    }

    public List<EstablishmentTO> getEstablishments() {
        return establishments;
    }

    public void setEstablishments(List<EstablishmentTO> establishments) {
        this.establishments = establishments;
    }
}