package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.UserTO;
import java.io.Serializable;
import org.primefaces.model.file.UploadedFile;
import service.UserService;
import java.util.Base64;

/**
 *
 * @author Isabella Lozano Ramos
 */
@Named("registerController")
@ViewScoped 
public class RegisterController implements Serializable {

    private static final Logger logger = Logger.getLogger(RegisterController.class.getName());
    
    @Inject
    private UserService userService;

    private UserTO userRegister;
    private String confirmPassword;
    private UploadedFile profileImage;
    
    @PostConstruct
    public void init() {
        userRegister = new UserTO();
        clearRegistrationFields();
    }

    public String register() {
        if (!validateRegistration()) {
            return null;
        }

        try {
            if (profileImage != null && profileImage.getContent() != null) {
                String base64Image = Base64.getEncoder().encodeToString(profileImage.getContent());
                userRegister.setImageUser(base64Image);
            }
            Integer response = userService.register(userRegister);
            if (response != null && response > 0) {
                logger.log(Level.INFO, "Usuario registrado exitosamente con ID: {0}", response);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito",
                                "Usuario registrado correctamente"));
                clearRegistrationFields();
                return "/login.xhtml?faces-redirect=true";
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                                "No se pudo registrar el usuario"));
                return null;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en el registro", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Error al registrar usuario"));
            return null;
        }
    }

    private boolean validateRegistration() {
        if (userRegister.getNameUser() == null || userRegister.getNameUser().trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "El nombre completo es requerido"));
            return false;
        }

        if (userRegister.getIdDocumentUser() == null || userRegister.getIdDocumentUser().trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "El número de identificación es requerido"));
            return false;
        }

        if (userRegister.getEmailUser() == null || userRegister.getEmailUser().trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "El correo electrónico es requerido"));
            return false;
        }

        if (userRegister.getPhoneUser() == null || userRegister.getPhoneUser().trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "El número telefónico es requerido"));
            return false;
        }

        if (userRegister.getPasswordUser() == null || userRegister.getPasswordUser().length() < 8) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "La contraseña debe tener al menos 8 caracteres"));
            return false;
        }

        if (!userRegister.getPasswordUser().equals(confirmPassword)) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Las contraseñas no coinciden"));
            return false;
        }

        return true;
    }

    private void clearRegistrationFields() {
        userRegister = new UserTO();
        userRegister.setNameUser("");
        userRegister.setEmailUser("");
        userRegister.setPhoneUser("");
        userRegister.setIdDocumentUser("");
        userRegister.setPasswordUser("");
        userRegister.setImageUser("");
        confirmPassword = "";
        profileImage = null;
    }

    public UserService getUserService() {
        return userService;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public UserTO getUserRegister() {
        return userRegister;
    }

    public void setUserRegister(UserTO userRegister) {
        this.userRegister = userRegister;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public UploadedFile getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(UploadedFile profileImage) {
        this.profileImage = profileImage;
    }
}
