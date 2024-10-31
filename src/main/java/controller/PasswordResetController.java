/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.logging.Logger;
import model.AuthResponse;
import model.UserTO;
import service.EmailService;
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
    private EmailService emailService;
    private String email;
    private String newPassword;
    private String confirmNewPassword;
    private int idEncrypted;

    
    @PostConstruct
    public void init() {
       email = "";
       newPassword = "";
       confirmNewPassword = "";
       emailService = new EmailService();
       userService = new UserService();
    }

    public void emailSender(){
        int id = 0;
        id=this.userService.getIdByMail(email);
        //System.out.println("Email:" + email);
        //System.out.println("ID:" + id);
        this.emailService.sendPasswordResetEmail(email, "");
        
    }
    
    public void resetPassword(){
        //Validar de newPassword y confirmNewPassword sean iguales, sino mandar un erro (Ejemplo loginController para el error)
        //Desencriptar id del url idEncrypted
        this.userService.changePassword(null/**Aquí poner nombre de la variable temporal del id desencriptado*/, newPassword);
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
