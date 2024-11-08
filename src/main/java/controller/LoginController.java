package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.AuthResponse;
import model.UserTO;
import service.UserService;
import java.io.IOException;
import model.ShoppingCartTO;
import service.ShoppingCartService;

/*
@author Isabella Lozano Ramos
 */
@Named("loginController")
@ViewScoped
public class LoginController implements Serializable {

    private static final Logger logger = Logger.getLogger(LoginController.class.getName());

    @Inject
    private UserService userService;
    @Inject
    private ShoppingCartService shoppingCartService;
    private AuthResponse authResponse;
    private UserTO userLogged;
    private String loginIdentifier;
    private String loginPassword;

    @PostConstruct
    public void init() {
        authResponse = new AuthResponse();
        userLogged = new UserTO();
        this.clearLoginFields();
    }

    public void checkExpiredSession() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            HttpSession session = (HttpSession) context.getExternalContext().getSession(false);

            String expired = context.getExternalContext()
                    .getRequestParameterMap()
                    .get("expired");

            if (expired != null && expired.equals("true") && (session == null || session.isNew())) {
                context.addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN,
                                "Sesión Expirada",
                                "Su sesión ha expirado. Por favor, inicie sesión nuevamente."));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al verificar la sesión expirada", e);
        }
    }

    public String login() {
        if (!validateLogin()) {
            return null;
        }
        try {
            this.authResponse = userService.login(loginIdentifier, loginPassword);
            if (authResponse != null && authResponse.getToken() != null) {
                userLogged = authResponse.getUser();

                logger.log(Level.INFO, "Usuario {0} ha iniciado sesión exitosamente", userLogged.getNameUser());

                FacesContext context = FacesContext.getCurrentInstance();
                HttpSession session = (HttpSession) context.getExternalContext().getSession(true);

                context.getExternalContext().getSessionMap().put("userLogged", userLogged);
                session.setAttribute("authToken", authResponse.getToken());
                ShoppingCartTO shoppingCart;
                shoppingCart = shoppingCartService.getShoppingCartByUser(userLogged);
                if (shoppingCart == null) {
                    shoppingCart = new ShoppingCartTO();
                    shoppingCart.setUserShoppingCart(userLogged);
                    shoppingCart.setProductsShoppingCart("");
                    shoppingCartService.createShoppingCart(shoppingCart);
                }
                String redirectUrl = (String) session.getAttribute("login_redirect");
                session.removeAttribute("login_redirect");

                clearLoginFields();
                if (redirectUrl != null && !redirectUrl.equals("/login.xhtml")) {
                    try {
                        context.getExternalContext().redirect(
                                context.getExternalContext().getRequestContextPath() + redirectUrl);
                        return null;
                    } catch (IOException e) {
                        logger.log(Level.WARNING, "Error en redirección a {0}", redirectUrl);
                    }
                }
                String defaultRedirect = userLogged.getTypeUser().getCodeDetail().equals("CLIENT_USER")
                        ? "/catalog.xhtml"
                        : "/productAdministrator.xhtml";

                try {
                    context.getExternalContext().redirect(
                            context.getExternalContext().getRequestContextPath() + defaultRedirect);
                    return null;
                } catch (IOException e) {
                    return defaultRedirect + "?faces-redirect=true";
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                                "Credenciales inválidas. Por favor, verifique sus datos."));
                return null;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en el login", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Error al iniciar sesión. Por favor, intente más tarde."));
            return null;
        }
    }

    public String logout() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            HttpSession session = (HttpSession) context.getExternalContext().getSession(false);

            if (session != null) {
                UserTO user = (UserTO) session.getAttribute("userLogged");
                if (user != null) {
                    logger.log(Level.INFO, "Usuario {0} ha cerrado sesión", user.getNameUser());
                }
                session.removeAttribute("userLogged");
                session.removeAttribute("authToken");
                session.invalidate();
            }
            context.getExternalContext().invalidateSession();

            try {
                context.getExternalContext().redirect(
                        context.getExternalContext().getRequestContextPath() + "/login.xhtml");
                return null;
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Error al redireccionar después del logout", e);
                return "/login?faces-redirect=true";
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error durante el proceso de logout", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Error al Cerrar Sesión",
                            "No se pudo cerrar la sesión correctamente. Por favor, intente nuevamente."));
            return null;
        }
    }

    private boolean validateLogin() {
        boolean isValid = true;
        FacesContext context = FacesContext.getCurrentInstance();

        if (loginIdentifier == null || loginIdentifier.trim().isEmpty()) {
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Campo Requerido",
                            "Por favor, ingrese su correo electrónico, cédula o teléfono"));
            isValid = false;
        }

        if (loginPassword == null || loginPassword.trim().isEmpty()) {
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Campo Requerido",
                            "Por favor, ingrese su contraseña"));
            isValid = false;
        }

        return isValid;
    }

    private void clearLoginFields() {
        try {
            this.loginIdentifier = "";
            this.loginPassword = "";
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error al limpiar campos de login", e);
        }
    }

    // Getters y Setters
    public UserService getUserService() {
        return userService;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public AuthResponse getAuthResponse() {
        return authResponse;
    }

    public void setAuthResponse(AuthResponse authResponse) {
        this.authResponse = authResponse;
    }

    public UserTO getUserLogged() {
        return userLogged;
    }

    public void setUserLogged(UserTO userLogged) {
        this.userLogged = userLogged;
    }

    public String getLoginIdentifier() {
        return loginIdentifier;
    }

    public void setLoginIdentifier(String loginIdentifier) {
        this.loginIdentifier = loginIdentifier;
    }

    public String getLoginPassword() {
        return loginPassword;
    }

    public void setLoginPassword(String loginPassword) {
        this.loginPassword = loginPassword;
    }

    public ShoppingCartService getShoppingCartService() {
        return shoppingCartService;
    }

    public void setShoppingCartService(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }

}
