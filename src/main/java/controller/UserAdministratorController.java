
package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DetailTO;
import model.UserTO;
import org.primefaces.PrimeFaces;
import org.springframework.util.StringUtils;
import service.DetailService;
import service.UserService;

/**
 *
 * @author Sebastián Velázquez Guillén
 */
@Named("userAdministratorController")
@ViewScoped
public class UserAdministratorController implements Serializable{
    
    private static final Logger logger = Logger.getLogger(UserAdministratorController.class.getName());
    @Inject
    private DetailService detailService;
    @Inject
    private UserService userService;
    private List<DetailTO> statusDetailList;
    private List<DetailTO> rolDetailList;
    private List<UserTO> userList;
    private UserTO selectedUser;
    private String searchText;
    private String searchParam;
    private String rolParam;
    private String statusParam;  
    
    @PostConstruct
    public void init() {
        this.selectedUser = null;
        this.searchParam = "EMPTY";
        this.searchText = "";
        this.rolParam = "EMPTY";
        this.statusParam = "EMPTY";
        this.statusDetailList = null;
        this.rolDetailList = null;
        this.userList = new ArrayList<>();
    }
    
    public void onViewLoad() {
        try {
            if (userList.isEmpty()) {
                this.getAllDetails();
                this.updateUserData();
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al cargar los usuarios.", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No se pudieron cargar los usuarios"));
        }
    }
    
    public void updateUserData(){
        try {
            if (searchText != null && !searchText.isEmpty()) {
                this.searchParam = this.searchText;
            } else {
                searchParam = "EMPTY";
            }

            List<UserTO> results = userService.administrationUsers(searchParam, statusParam, rolParam);
            if (results != null) {
                this.userList = results;
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No se encontraron usuarios"));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error getting product data", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al buscar los usuarios"));
        }
    }
    
    public void updateUser() {
        try {
            UserTO user = this.userService.getUserById(selectedUser.getIdUser());
            DetailTO statusUser = this.detailService.detailByCode(selectedUser.getStatusUser().getCodeDetail());
            DetailTO rolUser = this.detailService.detailByCode(selectedUser.getTypeUser().getCodeDetail());
            user.setStatusUser(statusUser);
            user.setTypeUser(rolUser);
            userService.updateUser(user);
            PrimeFaces.current().ajax().update("form");
            PrimeFaces.current().ajax().update("updateUserForm");
            updateUserData();
            selectedUser = null;

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Usuario guardado correctamente"));

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al guardar el usuario", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo guardar el usuario"));
        }
    }
    
    public void getAllDetails(){
        try {
            List<DetailTO> statusUser = detailService.detailsByMaster("STATUS_USER");
            List<DetailTO> rolUser = detailService.detailsByMaster("ROL_USER");

            if (statusUser != null && rolUser != null) {
                this.statusDetailList = statusUser;
                this.rolDetailList = rolUser;
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Información", "No se encontraron detalles de ordenes para cargar."));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al obtener el estado de las ordenes", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ocurrió un error al intentar cargar los detalles de ordenes. Inténtelo de nuevo."));
        }
    }

    public UserTO getSelectedUser() {
        return selectedUser;
    }

    public void setSelectedUser(UserTO selectedUser) {
        this.selectedUser = selectedUser;
    }

    public String getSearchParam() {
        return searchParam;
    }

    public void setSearchParam(String searchParam) {
        this.searchParam = searchParam;
    }

    public String getRolParam() {
        return rolParam;
    }

    public void setRolParam(String rolParam) {
        this.rolParam = rolParam;
    }

    public String getStatusParam() {
        return statusParam;
    }

    public void setStatusParam(String statusParam) {
        this.statusParam = statusParam;
    }

    public String getSearchText() {
        return searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public List<DetailTO> getStatusDetailList() {
        return statusDetailList;
    }

    public void setStatusDetailList(List<DetailTO> statusDetailList) {
        this.statusDetailList = statusDetailList;
    }

    public List<DetailTO> getRolDetailList() {
        return rolDetailList;
    }

    public void setRolDetailList(List<DetailTO> rolDetailList) {
        this.rolDetailList = rolDetailList;
    }

    public List<UserTO> getUserList() {
        return userList;
    }

    public void setUserList(List<UserTO> userList) {
        this.userList = userList;
    }
}
