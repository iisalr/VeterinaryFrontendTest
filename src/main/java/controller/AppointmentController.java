
package controller;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.logging.Logger;

/**
 *
 * @author Sebastian Velazquez Guillen
 */
@Named("appointmentController")
@ViewScoped
public class AppointmentController implements Serializable{
    
    private static final Logger logger = Logger.getLogger(LoginController.class.getName());
}
