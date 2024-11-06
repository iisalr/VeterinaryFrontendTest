
package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.logging.Logger;
import model.PasswordResetToken;
import org.springframework.mail.javamail.JavaMailSender;
import service.EmailService;
import service.EncryptionSecurityService;
import service.UserService;

/**
 *
 * @author marcelovillalobos
 */
@Named("passwordResetController")
@ViewScoped
public class PasswordResetController implements Serializable {

    private static final Logger logger = Logger.getLogger(PasswordResetController.class.getName());

    @Inject
    private UserService userService;
    private EncryptionSecurityService encryptionSecurityService;
    private EmailService emailService;
    private String email;
    private String newPassword;
    private String confirmNewPassword;
    private int idEncrypted;
    private String baseUrl;
    private final JavaMailSender mailSender = null;

    @PostConstruct
    public void init() {
        email = "";
        newPassword = "";
        confirmNewPassword = "";
        baseUrl = "/VeterinaryFrontendTest";
        emailService = new EmailService();
        userService = new UserService();
        encryptionSecurityService = new EncryptionSecurityService();
    }

    // Actualización del método emailSender en tu clase
    public void emailSender() {
        try {
            // Validar que el email no esté vacío
            if (email == null || email.trim().isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Por favor ingrese un correo electrónico"));
                return;
            }

            // Obtener el ID del usuario
            int id = this.userService.getIdByMail(email);

            // Verificar si se encontró el usuario
            if (id == 0) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se encontró una cuenta con este correo"));
                return;
            }

            // Encriptar el ID
            String encryptedId = encryptionSecurityService.encryptId(id);

            // Crear un token de restablecimiento usando el ID encriptado
            PasswordResetToken passwordResetToken = new PasswordResetToken();
            passwordResetToken = passwordResetToken.createPasswordResetToken(encryptedId); // Usar solo el encryptedId

            // Generar la URL de reset con el token
            String resetUrl = baseUrl + "/passwordRestoreConfirm?token=" + passwordResetToken.getToken();

            // Enviar el correo
            this.emailService.sendPasswordResetEmail(email, resetUrl);

            // Mensaje de éxito
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Se ha enviado un correo con las instrucciones"));

        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ocurrió un error al procesar la solicitud"));
        }
    }

    public void resetPassword() {
        try {
            // Validar que las contraseñas coincidan
            if (!newPassword.equals(confirmNewPassword)) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Las contraseñas no coinciden"));
                return;
            }

            // Validar la fortaleza de la contraseña
            if (!isValidPassword(newPassword)) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                                "La contraseña debe tener al menos 8 caracteres, incluir mayúsculas, minúsculas y números"));
                return;
            }

            // Obtener y desencriptar el ID del token en la URL
            String token = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getRequestParameterMap()
                    .get("token");

            if (token == null || token.trim().isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Token inválido"));
                return;
            }

            int userId = encryptionSecurityService.decryptId(token);

            // Cambiar la contraseña
            this.userService.changePassword(userId, newPassword);

            // Mensaje de éxito
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Contraseña actualizada correctamente"));

        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ocurrió un error al cambiar la contraseña"));
        }
    }

    // Método auxiliar para validar la fortaleza de la contraseña
    private boolean isValidPassword(String password) {
        // Mínimo 8 caracteres
        if (password.length() < 8) {
            return false;
        }

        // Debe contener al menos una mayúscula
        if (!password.matches(".*[A-Z].*")) {
            return false;
        }

        // Debe contener al menos una minúscula
        if (!password.matches(".*[a-z].*")) {
            return false;
        }

        // Debe contener al menos un número
        if (!password.matches(".*\\d.*")) {
            return false;
        }

        return true;
    }

    public UserService getUserService() {
        return userService;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public EmailService getEmailService() {
        return emailService;
    }

    public void setEmailService(EmailService emailService) {
        this.emailService = emailService;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getConfirmNewPassword() {
        return confirmNewPassword;
    }

    public void setConfirmNewPassword(String confirmNewPassword) {
        this.confirmNewPassword = confirmNewPassword;
    }

    public int getIdEncrypted() {
        return idEncrypted;
    }

    public void setIdEncrypted(int idEncrypted) {
        this.idEncrypted = idEncrypted;
    }

}
