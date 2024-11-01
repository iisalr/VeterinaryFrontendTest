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
/*
@author Isabella Lozano Ramos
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
        try {
            if (!validateRegistration()) {
                FacesContext.getCurrentInstance().validationFailed();
                return null;
            }

            if (profileImage != null && profileImage.getContent() != null) {
                String base64Image = Base64.getEncoder().encodeToString(profileImage.getContent());
                userRegister.setImageUser(base64Image);
            }

            Integer response = userService.register(userRegister);
            if (response != null && response > 0) {
                logger.log(Level.INFO, "Usuario registrado exitosamente con ID: {0}", response);
                addMessage(FacesMessage.SEVERITY_INFO, 
                        "Registro Exitoso", 
                        "Su cuenta ha sido creada correctamente");
                clearRegistrationFields();
                return "/login.xhtml?faces-redirect=true";
            } else {
                addMessage(FacesMessage.SEVERITY_ERROR, 
                        "Error de Registro", 
                        "No se pudo completar el registro. Por favor, intente nuevamente.");
                return null;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en el registro", e);
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Error del Sistema", 
                    "Ocurrió un error al procesar su solicitud. Por favor, intente más tarde.");
            return null;
        }
    }

    private boolean validateRegistration() {
        boolean isValid = true;

        if (userRegister.getNameUser() == null || userRegister.getNameUser().trim().isEmpty()) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Campo Requerido", 
                    "Por favor, ingrese su nombre completo");
            isValid = false;
        }

        if (userRegister.getIdDocumentUser() == null || userRegister.getIdDocumentUser().trim().isEmpty()) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Campo Requerido", 
                    "Por favor, ingrese su número de identificación");
            isValid = false;
        }

        if (userRegister.getEmailUser() == null || userRegister.getEmailUser().trim().isEmpty()) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Campo Requerido", 
                    "Por favor, ingrese su correo electrónico");
            isValid = false;
        } else if (!isValidEmail(userRegister.getEmailUser())) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Correo Inválido", 
                    "Por favor, ingrese un correo electrónico válido");
            isValid = false;
        }

        if (userRegister.getPhoneUser() == null || userRegister.getPhoneUser().trim().isEmpty()) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Campo Requerido", 
                    "Por favor, ingrese su número telefónico");
            isValid = false;
        }

        if (userRegister.getPasswordUser() == null || userRegister.getPasswordUser().trim().isEmpty()) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Campo Requerido", 
                    "Por favor, ingrese una contraseña");
            isValid = false;
        } else if (userRegister.getPasswordUser().length() < 8) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Contraseña Inválida", 
                    "La contraseña debe tener al menos 8 caracteres");
            isValid = false;
        }

        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Campo Requerido", 
                    "Por favor, confirme su contraseña");
            isValid = false;
        } else if (!userRegister.getPasswordUser().equals(confirmPassword)) {
            addMessage(FacesMessage.SEVERITY_ERROR, 
                    "Contraseñas No Coinciden", 
                    "Las contraseñas ingresadas no coinciden");
            isValid = false;
        }

        return isValid;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesMessage message = new FacesMessage(severity, summary, detail);
        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    private void clearRegistrationFields() {
        try {
            userRegister = new UserTO();
            userRegister.setNameUser("");
            userRegister.setEmailUser("");
            userRegister.setPhoneUser("");
            userRegister.setIdDocumentUser("");
            userRegister.setPasswordUser("");
            userRegister.setImageUser("");
            confirmPassword = "";
            profileImage = null;
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error al limpiar campos de registro", e);
        }
    }

    // Getters y Setters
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