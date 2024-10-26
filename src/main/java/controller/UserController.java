package controller;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.logging.Logger;
import model.AuthResponse;
import model.UserTO;
import service.UserService;

/**
 *
 * @author Sebastián Velázquez Guillén
 */


@Named("userController")
@SessionScoped
public class UserController implements Serializable {
    private static final Logger logger = Logger.getLogger(UserController.class.getName());
    
    @Inject
    private UserService userService;
    
    private AuthResponse authResponse;
    private UserTO userLogged;
    
    @PostConstruct
    public void init() {
        authResponse = new AuthResponse();
        userLogged = new UserTO();
    }
    
    public void showUser() {
        authResponse = userService.login("88493715", "miContraseñaSegura");
        System.out.println(authResponse.getToken());
        System.out.println(authResponse.getUser().getNameUser());
    }
    
    public void createUser() {
        UserTO user = new UserTO("Alberto", "alberto@gmmail.com", "77777", "88888", "image", "MyPass");
        Integer response = userService.register(user);
        System.out.println(response);
    }
    
    public void changePassword() {
        Integer response = userService.changePassword(3, "contra12345678");
        System.out.println(response);
    }

    public UserService getUserService() {
        return userService;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public UserTO getUserLogged() {
        return userLogged;
    }

    public void setUserLogged(UserTO userLogged) {
        this.userLogged = userLogged;
    }

    public AuthResponse getAuthResponse() {
        return authResponse;
    }

    public void setAuthResponse(AuthResponse authResponse) {
        this.authResponse = authResponse;
    }
}
