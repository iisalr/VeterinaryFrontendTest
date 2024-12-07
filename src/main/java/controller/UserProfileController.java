package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.AppointmentTO;
import model.OrderTO;
import model.UserTO;
import org.primefaces.model.file.UploadedFile;
import service.AppointmentService;
import service.OrderService;
import service.UserService;

/*
**
@author Isabella Lozano Ramos
 */
@Named
@ViewScoped
public class UserProfileController implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(UserProfileController.class.getName());

    @Inject
    private UserService userService;

    @Inject
    private OrderService orderService;

    @Inject
    private AppointmentService appointmentService;

    private UserTO user;
    private boolean editing;
    private UserTO originalUser;
    private List<OrderTO> orders;
    private List<AppointmentTO> appointments;
    private UploadedFile uploadedFile;

    @PostConstruct
    public void init() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null) {
                ExternalContext externalContext = facesContext.getExternalContext();
                if (externalContext != null) {
                    Map<String, Object> sessionMap = externalContext.getSessionMap();
                    user = (UserTO) sessionMap.get("userLogged");

                    if (user != null) {
                        originalUser = cloneUser(user);
                        loadUserData();
                    } else {
                        LOGGER.warning("No hay usuario en sesión");
                        addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se encontró información del usuario");
                    }
                } else {
                    LOGGER.severe("ExternalContext es null");
                }
            } else {
                LOGGER.severe("FacesContext es null");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error initializing user profile", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al cargar el perfil");
        }
    }

    private void loadUserData() {
        loadOrders();
        loadAppointments();
    }

    private void loadOrders() {
        try {
            List<OrderTO> allOrders = orderService.administrationOrders(null, null, "EMPTY");
            if (allOrders != null) {
                orders = allOrders.stream()
                        .filter(order -> order.getUserOrder() != null
                        && order.getUserOrder().getIdUser() == user.getIdUser())
                        .toList();
                LOGGER.log(Level.INFO, "Se cargaron {0} órdenes para el usuario {1}",
                        new Object[]{orders.size(), user.getIdUser()});
            } else {
                orders = new ArrayList<>();
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading orders", e);
            orders = new ArrayList<>();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar los pedidos");
        }
    }

    private void loadAppointments() {
        try {
            appointments = appointmentService.getAppointmentsByUser(user.getIdUser());
            LOGGER.log(Level.INFO, "Se cargaron {0} citas para el usuario {1}",
                    new Object[]{appointments.size(), user.getIdUser()});
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading appointments", e);
            appointments = new ArrayList<>();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar las citas");
        }
    }

    public void startEditing() {
        editing = true;
        originalUser = cloneUser(user);
    }

    public void cancelEditing() {
        user = cloneUser(originalUser);
        editing = false;
    }

    private UserTO cloneUser(UserTO original) {
        if (original == null) {
            return null;
        }

        UserTO clone = new UserTO();
        clone.setIdUser(original.getIdUser());
        clone.setNameUser(original.getNameUser());
        clone.setEmailUser(original.getEmailUser());
        clone.setIdDocumentUser(original.getIdDocumentUser());
        clone.setPhoneUser(original.getPhoneUser());
        clone.setTypeUser(original.getTypeUser());
        clone.setImageUser(original.getImageUser());
        clone.setPasswordUser(original.getPasswordUser());
        clone.setStatusUser(original.getStatusUser());
        clone.setAppointmentHistory(original.getAppointmentHistory());
        clone.setAllAppointments(original.getAllAppointments());
        clone.setOrderHistory(original.getOrderHistory());
        clone.setAllOrders(original.getAllOrders());

        return clone;
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, summary, detail));
        }
    }

    public void onPageLoad(ComponentSystemEvent event) {
        init();
        try {
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            user = (UserTO) externalContext.getSessionMap().get("userLogged");

            if (user != null) {
                originalUser = cloneUser(user);
                loadUserData();
            } else {
                LOGGER.warning("No hay usuario en sesión");
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se encontró información del usuario");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error initializing user profile", e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al cargar el perfil");
        }
        if (orders != null) {
            LOGGER.log(Level.INFO, "Número de órdenes cargadas: {0}", orders.size());
        }
        if (appointments != null) {
            LOGGER.log(Level.INFO, "Número de citas cargadas: {0}", appointments.size());
        }
    }

    public List<OrderTO> getOrders() {
        if (orders == null) {
            orders = new ArrayList<>();
        }
        return orders;
    }

    public List<AppointmentTO> getAppointments() {
        if (appointments == null) {
            appointments = new ArrayList<>();
        }
        return appointments;
    }

    public UploadedFile getUploadedFile() {
        return uploadedFile;
    }

    public void setUploadedFile(UploadedFile uploadedFile) {
        this.uploadedFile = uploadedFile;
    }

    public void saveChanges() {
        try {
            LOGGER.log(Level.INFO, "Starting to save changes for user ID: {0}", user.getIdUser());

            // Crear una copia del usuario para la actualización
            UserTO userToUpdate = new UserTO();

            // Copiar datos básicos
            userToUpdate.setIdUser(user.getIdUser());
            userToUpdate.setNameUser(user.getNameUser());
            userToUpdate.setEmailUser(user.getEmailUser());
            userToUpdate.setPhoneUser(user.getPhoneUser());
            userToUpdate.setIdDocumentUser(user.getIdDocumentUser());

            // Mantener datos importantes del usuario original
            userToUpdate.setTypeUser(originalUser.getTypeUser());
            userToUpdate.setStatusUser(originalUser.getStatusUser());
            userToUpdate.setPasswordUser(originalUser.getPasswordUser());

            // Procesar la imagen si se subió una nueva
            if (uploadedFile != null && uploadedFile.getContent() != null && uploadedFile.getContent().length > 0) {
                String base64Image = Base64.getEncoder().encodeToString(uploadedFile.getContent());
                userToUpdate.setImageUser(base64Image);
                LOGGER.log(Level.INFO, "Nueva imagen procesada");
            } else {
                // Mantener la imagen existente si no se subió una nueva
                userToUpdate.setImageUser(originalUser.getImageUser());
            }

            LOGGER.log(Level.INFO, "Sending update request for user: {0} with email: {1}",
                    new Object[]{userToUpdate.getIdUser(), userToUpdate.getEmailUser()});

            UserTO updatedUser = userService.updateUser(userToUpdate);

            if (updatedUser != null) {
                // Actualizar el usuario en sesión
                user = updatedUser;
                ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
                externalContext.getSessionMap().put("userLogged", user);

                editing = false;
                addMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Información actualizada correctamente");
            } else {
                LOGGER.warning("Update failed - no result returned");
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar la información");
                cancelEditing();
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saving changes: {0}", e.getMessage());
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron guardar los cambios");
            cancelEditing();
        }
    }

    public UserTO getUser() {
        return user;
    }

    public void setUser(UserTO user) {
        this.user = user;
    }

    public boolean isEditing() {
        return editing;
    }

    public void setEditing(boolean editing) {
        this.editing = editing;
    }

    public void setOrders(List<OrderTO> orders) {
        this.orders = orders;
    }

    public void setAppointments(List<AppointmentTO> appointments) {
        this.appointments = appointments;
    }

    // Métodos de navegación
    public String goToOrderDetails(Integer orderId) {
        return "orderDetails?faces-redirect=true&orderId=" + orderId;
    }

    public String goToAppointmentDetails(Integer appointmentId) {
        return "appointmentDetails?faces-redirect=true&appointmentId=" + appointmentId;
    }
}