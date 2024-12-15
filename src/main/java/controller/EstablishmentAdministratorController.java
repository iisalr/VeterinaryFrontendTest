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
import model.DetailTO;
import model.EstablishmentTO;
import service.EstablishmentService;
import org.primefaces.PrimeFaces;
import service.DetailService;

/*
 * @author Your Name
 */
@Named("establishmentAdministratorController")
@ViewScoped
public class EstablishmentAdministratorController implements Serializable {

    private static final Logger logger = Logger.getLogger(EstablishmentAdministratorController.class.getName());

    @Inject
    private EstablishmentService establishmentService;

    @Inject
    private DetailService detailService;
    
    private List<EstablishmentTO> establishmentsList;
    private EstablishmentTO selectedEstablishment;
    private EstablishmentTO newEstablishment;
    private boolean initialized;
    private List<DetailTO> statusTypes;
    private String search;
    private String searchText;
    private String statusFilter;

    @PostConstruct
    public void init() {
        establishmentsList = new ArrayList<>();
        selectedEstablishment = null;
        newEstablishment = new EstablishmentTO();
        this.newEstablishment.setStatusEstablishment(new DetailTO());
        statusTypes = new ArrayList<>();
        search = "";
        searchText = "EMPTY";
        statusFilter = "EMPTY";
        initialized = false;
    }

    public void onViewLoad() {
        if (!initialized) {
            loadEstablishments();
            getAllStatus();
            initialized = true;
            PrimeFaces.current().ajax().update("establishmentForm");
        }
    }
    
    public void getAllStatus() {
        try {
            List<DetailTO> statusEstablishmentList = detailService.detailsByMaster("STATUS_ESTABLISHMENT");

            if (statusEstablishmentList != null) {
                this.statusTypes = statusEstablishmentList;
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Información", "No se encontraron detalles de establecimientos para cargar."));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al obtener el estado de los establecimientos", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ocurrió un error al intentar cargar los detalles de establecimiento. Inténtelo de nuevo."));
        }
    }

    public void loadEstablishments() {
        try {
            
            if(this.search.isEmpty()){
                this.searchText = "EMPTY";
            }else{
                this.searchText = this.search;
            }
            establishmentsList = establishmentService.administrationEstablishments(searchText,statusFilter);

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
            
            selectedEstablishment.setStatusEstablishment(detailService.detailByCode(selectedEstablishment.getStatusEstablishment().getCodeDetail()));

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
            if (newEstablishment.getNameEstablishment() == null || newEstablishment.getNameEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar un nombre", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (newEstablishment.getLocationEstablishment() == null || newEstablishment.getLocationEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar una dirección", FacesMessage.SEVERITY_ERROR);
                return;
            }

            if (newEstablishment.getPhoneEstablishment() == null || newEstablishment.getPhoneEstablishment().isEmpty()) {
                showMessage("Error", "Debe ingresar un teléfono", FacesMessage.SEVERITY_ERROR);
                return;
            }
            if(this.newEstablishment.getStatusEstablishment().getCodeDetail().isEmpty()){
                showMessage("Error", "Debe ingresar un estado", FacesMessage.SEVERITY_ERROR);
                return;
            }
            this.newEstablishment.setStatusEstablishment(this.detailService.detailByCode(this.newEstablishment.getStatusEstablishment().getCodeDetail()));
            boolean created = establishmentService.createEstablishment(newEstablishment);

            if (created) {
                showMessage("Éxito", "Establecimiento creado correctamente.", FacesMessage.SEVERITY_INFO);

                loadEstablishments();
                this.newEstablishment = new EstablishmentTO();
                this.newEstablishment.setStatusEstablishment(new DetailTO());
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

    public List<DetailTO> getStatusTypes() {
        return statusTypes;
    }

    public void setStatusTypes(List<DetailTO> statusTypes) {
        this.statusTypes = statusTypes;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getSearchText() {
        return searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public String getStatusFilter() {
        return statusFilter;
    }

    public void setStatusFilter(String statusFilter) {
        this.statusFilter = statusFilter;
    }

}