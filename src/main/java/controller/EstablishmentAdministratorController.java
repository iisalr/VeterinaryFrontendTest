package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.EstablishmentTO;
import service.EstablishmentService;
import org.primefaces.PrimeFaces;

/*
 * @author Your Name
 */
@Named("establishmentAdministratorController")
@ViewScoped
public class EstablishmentAdministratorController implements Serializable {

    private static final Logger logger = Logger.getLogger(EstablishmentAdministratorController.class.getName());

    @Inject
    private EstablishmentService establishmentService;

    private List<EstablishmentTO> establishmentsList;
    private EstablishmentTO selectedEstablishment;
    private EstablishmentTO newEstablishment;
    private boolean initialized;
    private List<String> statusTypes;

    @PostConstruct
    public void init() {
        establishmentsList = new ArrayList<>();
        selectedEstablishment = new EstablishmentTO();
        newEstablishment = new EstablishmentTO();

        
        statusTypes = new ArrayList<>();
        statusTypes.add("INACTIVATED_ESTABLISHMENT");
        statusTypes.add("ACTIVED_ESTABLISHMENT");

        initialized = false;
    }

    public void onViewLoad() {
        if (!initialized) {
            loadEstablishments();
            initialized = true;

            // Force update of the form
            PrimeFaces.current().ajax().update("establishmentForm");
        }
    }

    public void loadEstablishments() {
        try {
            logger.log(Level.INFO, "Loading establishments...");
            establishmentsList = establishmentService.getEstablishments();

            if (establishmentsList != null && !establishmentsList.isEmpty()) {
                logger.log(Level.INFO, "Establishments loaded: {0}", establishmentsList.size());
            } else {
                logger.log(Level.INFO, "No establishments found.");
                showMessage("Information", "No establishments found.", FacesMessage.SEVERITY_INFO);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error loading establishments: {0}", e.getMessage());
            showMessage("Error", "Error loading establishments: " + e.getMessage(), FacesMessage.SEVERITY_ERROR);
        }
    }

    public void onEstablishmentSelect(EstablishmentTO establishment) {
        this.selectedEstablishment = establishment;
        logger.log(Level.INFO, "Selected establishment: {0}", selectedEstablishment);
    }

    public void processEstablishmentUpdate() {
        try {
            // Validate required fields
            if (selectedEstablishment.getNameEstablishment() == null || selectedEstablishment.getNameEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar un nombre", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (selectedEstablishment.getLocationEstablishment() == null || selectedEstablishment.getLocationEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar una dirección", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (selectedEstablishment.getPhoneEstablishment() == null || selectedEstablishment.getPhoneEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar un teléfono", FacesMessage.SEVERITY_ERROR);
                return;
            }

            // Call the service to update the establishment
            establishmentService.updateEstablishment(selectedEstablishment);
            showMessage("Éxito", "Establecimiento actualizado correctamente.", FacesMessage.SEVERITY_INFO);

            // Refresh the list of establishments
            loadEstablishments();
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error updating establishment: {0}", e.getMessage());
            showMessage("Error", "No se pudo actualizar el establecimiento: " + e.getMessage(), FacesMessage.SEVERITY_ERROR);
        }
    }

    public void processEstablishmentCreation() {

        try {
            // Validate required fields
            if (selectedEstablishment.getNameEstablishment() == null || selectedEstablishment.getNameEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar un nombre", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (selectedEstablishment.getLocationEstablishment() == null || selectedEstablishment.getLocationEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar una dirección", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (selectedEstablishment.getPhoneEstablishment() == null || selectedEstablishment.getPhoneEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar un teléfono", FacesMessage.SEVERITY_ERROR);
                return;
            }

            // Call the service to create the establishment
            boolean created = establishmentService.createEstablishment(selectedEstablishment);

            if (created) {
                showMessage("Éxito", "Establecimiento creado correctamente.", FacesMessage.SEVERITY_INFO);

                // Refresh the list of establishments
                loadEstablishments();

                // Clear the fields after successful creation
                clearFields();

                // Optional: Close the dialog or reset the form using PrimeFaces
                PrimeFaces.current().executeScript("PF('createEstablishmentDialog').hide()");
            } else {
                showMessage("Error", "No se pudo crear el establecimiento.", FacesMessage.SEVERITY_ERROR);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error creating establishment: {0}", e.getMessage());
            showMessage("Error", "No se pudo crear el establecimiento: " + e.getMessage(), FacesMessage.SEVERITY_ERROR);
        }
    }

    public void clearFields() {
        selectedEstablishment = new EstablishmentTO();
    }

    private void showMessage(String title, String detail, FacesMessage.Severity severity) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, title, detail));
    }

    // Getters and Setters
    public List<EstablishmentTO> getEstablishmentsList() {
        return establishmentsList;
    }

    public EstablishmentTO getSelectedEstablishment() {
        return selectedEstablishment;
    }

    public void setSelectedEstablishment(EstablishmentTO selectedEstablishment) {
        this.selectedEstablishment = selectedEstablishment;
    }

    public EstablishmentTO getNewEstablishment() {
        return newEstablishment;
    }

    public void setNewEstablishment(EstablishmentTO newEstablishment) {
        this.newEstablishment = newEstablishment;
    }

    public List<String> getStatusTypes() {
        return statusTypes;
    }

    public void setStatusTypes(List<String> statusTypes) {
        this.statusTypes = statusTypes;
    }

}
