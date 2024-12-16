package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import model.AppointmentTO;
import model.DetailTO;
import model.EstablishmentTO;
import model.UserTO;
import org.primefaces.PrimeFaces;
import org.primefaces.model.file.UploadedFile;
import service.AppointmentService;
import service.DetailService;
import service.EstablishmentService;

/*
@author Isabella Lozano Ramos
 */
@Named("appointmentController")
@ViewScoped
public class AppointmentController implements Serializable {

    private static final Logger logger = Logger.getLogger(AppointmentController.class.getName());

    @Inject
    private AppointmentService appointmentService;
    
    @Inject
    private EstablishmentService establishmentService;
    
    @Inject
    private DetailService detailService;

    // Campos de formulario
    private Integer selectedPetType;
    private Integer selectedAppointmentType;
    private Integer selectedEstablishmentId;
    private Date selectedDate;
    private String selectedTime;
    private UploadedFile vaccineBook;

    // Listas para dropdowns
    private List<DetailTO> petTypes;
    private List<DetailTO> appointmentTypes;
    private List<EstablishmentTO> establishmentsList;
    private List<String> availableTimeSlots;

    // Estados
    private boolean showVaccineBook;
    private boolean initialized;

    private static final List<String> ALL_TIME_SLOTS = Arrays.asList(
            "08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "12:00", "12:30", "13:00", "13:30", "14:00", "14:30", "15:00", "15:30",
            "16:00"
    );

    @PostConstruct
    public void init() {
        petTypes = new ArrayList<>();
        appointmentTypes = new ArrayList<>();
        establishmentsList = new ArrayList<>();
        availableTimeSlots = new ArrayList<>();
        initialized = false;
    }

    public void onViewLoad() {
        if (!initialized) {
            checkUserSession();
            loadInitialData();
            initialized = true;

            // Forzar actualización del formulario
            PrimeFaces.current().ajax().update("appointmentForm");
        }
    }

    public String redirectToCatalog() {
        return "/catalog?faces-redirect=true";
    }

    private void checkUserSession() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
                if (session == null || session.getAttribute("userLogged") == null) {
                    logger.log(Level.WARNING, "No user session found");
                    context.getExternalContext().redirect(context.getExternalContext().getRequestContextPath() + "/login.xhtml");
                    return;
                }
                logger.log(Level.INFO, "Valid user session found");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error checking session: {0}", e.getMessage());
        }
    }

    public void loadInitialData() {
        try {
            logger.log(Level.INFO, "Loading initial data...");

            // Verificar si hay token antes de hacer las llamadas
            FacesContext context = FacesContext.getCurrentInstance();
            HttpSession session = (HttpSession) context.getExternalContext().getSession(false);

            if (session != null && session.getAttribute("authToken") != null) {
                logger.log(Level.INFO, "Token found in session");

                // Cargar los datos en orden
                petTypes = detailService.detailsByMaster("TYPE_ANIMAL");
                logger.log(Level.INFO, "Pet types loaded: {0}",
                        petTypes != null ? petTypes.size() : 0);

                appointmentTypes = detailService.detailsByMaster("TYPE_APPOINTMENT");
                logger.log(Level.INFO, "Appointment types loaded: {0}",
                        appointmentTypes != null ? appointmentTypes.size() : 0);

                establishmentsList = establishmentService.getActiveEstablishments();
                logger.log(Level.INFO, "Establishments loaded: {0}",
                        establishmentsList != null ? establishmentsList.size() : 0);

                initialized = true;
            } else {
                logger.log(Level.WARNING, "No auth token found in session");
                FacesContext.getCurrentInstance().getExternalContext()
                        .redirect(FacesContext.getCurrentInstance()
                                .getExternalContext().getRequestContextPath() + "/login.xhtml");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error loading initial data", e);
            showMessage("Error", "No se pudieron cargar los datos iniciales",
                    FacesMessage.SEVERITY_ERROR);
        }
    }

    public void onAppointmentTypeChange() {
        if (selectedAppointmentType != null) {
            DetailTO selectedType = appointmentTypes.stream()
                    .filter(type -> type.getIdDetail() == selectedAppointmentType)
                    .findFirst()
                    .orElse(null);

            if (selectedType != null) {
                showVaccineBook = "VACCINATION_APPOINTMENT".equals(selectedType.getCodeDetail());
                logger.log(Level.INFO, "Appointment type changed. Show vaccine book: {0}", showVaccineBook);
            }
        } else {
            showVaccineBook = false;
        }
    }

    public void onEstablishmentChange() {
        logger.log(Level.INFO, "Establishment changed to: {0}", selectedEstablishmentId);
        selectedDate = null;
        selectedTime = null;
        availableTimeSlots = new ArrayList<>();
    }

    public void onDateSelect() {
        logger.log(Level.INFO, "Date selected: {0}", selectedDate);
        if (selectedDate != null && selectedEstablishmentId != null) {
            updateAvailableTimeSlots();
        }
    }

    private void updateAvailableTimeSlots() {
        try {
            availableTimeSlots = new ArrayList<>(ALL_TIME_SLOTS);

            if (selectedDate != null && selectedEstablishmentId != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(selectedDate);
                if (selectedTime != null) {
                    String[] timeParts = selectedTime.split(":");
                    cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeParts[0]));
                    cal.set(Calendar.MINUTE, Integer.parseInt(timeParts[1]));
                }
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);

                Timestamp queryTimestamp = new Timestamp(cal.getTimeInMillis());
                logger.log(Level.INFO, "Consultando citas para fecha y hora: {0}", queryTimestamp);

                // Obtener citas existentes
                List<Timestamp> busySlots = appointmentService.existingAppointmentsByDate(
                        queryTimestamp, selectedEstablishmentId);

                if (busySlots != null && !busySlots.isEmpty()) {
                    Set<String> busyTimes = busySlots.stream()
                            .map(ts -> {
                                Calendar busyCal = Calendar.getInstance();
                                busyCal.setTimeInMillis(ts.getTime());
                                return String.format("%02d:%02d",
                                        busyCal.get(Calendar.HOUR_OF_DAY),
                                        busyCal.get(Calendar.MINUTE));
                            })
                            .collect(Collectors.toSet());

                    logger.log(Level.INFO, "Horarios ocupados encontrados: {0}", busyTimes);

                    availableTimeSlots.removeIf(timeSlot -> {
                        boolean isBusy = busyTimes.contains(timeSlot);
                        if (isBusy) {
                            logger.log(Level.INFO, "Removiendo horario ocupado: {0}", timeSlot);
                        }
                        return isBusy;
                    });
                }

                // borrar horarios pasados si es hoy
                Calendar todayCal = Calendar.getInstance();
                boolean isToday = cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR)
                        && cal.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH)
                        && cal.get(Calendar.DAY_OF_MONTH) == todayCal.get(Calendar.DAY_OF_MONTH);

                if (isToday) {
                    final int currentHour = todayCal.get(Calendar.HOUR_OF_DAY);
                    final int currentMinute = todayCal.get(Calendar.MINUTE);

                    availableTimeSlots.removeIf(timeSlot -> {
                        String[] parts = timeSlot.split(":");
                        int slotHour = Integer.parseInt(parts[0]);
                        int slotMinute = Integer.parseInt(parts[1]);
                        return slotHour < currentHour
                                || (slotHour == currentHour && slotMinute <= currentMinute);
                    });
                }

                logger.log(Level.INFO, "Horarios disponibles finales: {0}", availableTimeSlots);
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error updating time slots: {0}", e.getMessage());
            e.printStackTrace();
            availableTimeSlots = new ArrayList<>();
            showMessage("Error", "Error al cargar los horarios disponibles",
                    FacesMessage.SEVERITY_ERROR);
        }
    }

    public void scheduleAppointment() {
        try {
            if (!validateFields()) {
                return;
            }

            // Verificar disponibilidad del horario seleccionado
            if (!isTimeSlotAvailable(selectedDate, selectedTime)) {
                showMessage("Error",
                        "El horario seleccionado ya no está disponible. Por favor seleccione otro horario.",
                        FacesMessage.SEVERITY_ERROR);
                updateAvailableTimeSlots();
                return;
            }

            AppointmentTO appointment = new AppointmentTO();

            try {
                // 1. Usuario actual
                HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                        .getExternalContext().getSession(false);
                UserTO currentUser = (UserTO) session.getAttribute("userLogged");
                if (currentUser == null) {
                    showMessage("Error", "No se encontró la sesión del usuario",
                            FacesMessage.SEVERITY_ERROR);
                    return;
                }
                appointment.setUserAppointment(currentUser);

                // 2. Tipo de mascota
                DetailTO selectedPetTypeDetail = null;
                for (DetailTO type : petTypes) {
                    if (type.getIdDetail() == selectedPetType) {
                        selectedPetTypeDetail = new DetailTO();
                        selectedPetTypeDetail.setIdDetail(type.getIdDetail());
                        selectedPetTypeDetail.setCodeDetail(type.getCodeDetail());
                        selectedPetTypeDetail.setValueDetail(type.getValueDetail());
                        selectedPetTypeDetail.setDescriptionDetail(type.getDescriptionDetail());
                        selectedPetTypeDetail.setMasterDetail(type.getMasterDetail());
                        break;
                    }
                }
                if (selectedPetTypeDetail == null) {
                    throw new RuntimeException("Tipo de mascota no encontrado");
                }
                appointment.setPetAppointment(selectedPetTypeDetail);

                // 3. Tipo de cita
                DetailTO selectedAppointmentTypeDetail = null;
                for (DetailTO type : appointmentTypes) {
                    if (type.getIdDetail() == selectedAppointmentType) {
                        selectedAppointmentTypeDetail = new DetailTO();
                        selectedAppointmentTypeDetail.setIdDetail(type.getIdDetail());
                        selectedAppointmentTypeDetail.setCodeDetail(type.getCodeDetail());
                        selectedAppointmentTypeDetail.setValueDetail(type.getValueDetail());
                        selectedAppointmentTypeDetail.setDescriptionDetail(type.getDescriptionDetail());
                        selectedAppointmentTypeDetail.setMasterDetail(type.getMasterDetail());
                        break;
                    }
                }
                if (selectedAppointmentTypeDetail == null) {
                    throw new RuntimeException("Tipo de cita no encontrado");
                }
                appointment.setTypeAppointment(selectedAppointmentTypeDetail);

                // 4. Estado inicial
                DetailTO statusAppointment = new DetailTO();
                statusAppointment.setCodeDetail("SCHEDULED_APPOINTMENT");
                appointment.setStatusAppointment(statusAppointment);

                // 5. Fecha y hora
                if (selectedDate != null && selectedTime != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(selectedDate);

                    String[] timeParts = selectedTime.split(":");
                    cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeParts[0]));
                    cal.set(Calendar.MINUTE, Integer.parseInt(timeParts[1]));
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);

                    appointment.setDateAppointment(new Timestamp(cal.getTimeInMillis()));
                    logger.log(Level.INFO, "Fecha de cita configurada: {0}",
                            appointment.getDateAppointment().toString());
                }

                // 6. Establecimiento
                EstablishmentTO selectedEstablishment = null;
                for (EstablishmentTO est : establishmentsList) {
                    if (est.getIdEstablishment() != null
                            && est.getIdEstablishment().equals(selectedEstablishmentId)) {
                        selectedEstablishment = est;
                        break;
                    }
                }
                if (selectedEstablishment == null) {
                    throw new RuntimeException("Establecimiento no encontrado");
                }
                appointment.setEstablishmentAppointment(selectedEstablishment);

                // 7. Información de vacunas si aplica
                if (showVaccineBook && vaccineBook != null) {
                    ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance()
                            .getExternalContext().getContext();
                    String imagesPath = servletContext.getRealPath("/resources/demo/images");
                    File directory = new File(imagesPath);
                    if (!directory.exists()) {
                        directory.mkdirs();
                    }
                    String fileName = System.currentTimeMillis() + "_"
                            + vaccineBook.getFileName().replaceAll("\\s+", "_");
                    File file = new File(imagesPath + File.separator + fileName);
                    try ( InputStream input = vaccineBook.getInputStream();  
                          FileOutputStream output = new FileOutputStream(file)) {

                            byte[] buffer = new byte[1024];
                            int length;
                            while ((length = input.read(buffer)) > 0) {
                                output.write(buffer, 0, length);
                            }
                        appointment.setVaccineInformationAppointment("/images/" + fileName);
                    }
                }

                // 8. Crear la cita
                logger.log(Level.INFO, "Intentando crear cita para usuario: {0}",
                        currentUser.getNameUser());

                AppointmentTO createdAppointment = appointmentService.createAppointment(appointment);

                if (createdAppointment != null) {
                    String contextPath = FacesContext.getCurrentInstance()
                            .getExternalContext().getRequestContextPath();
                    FacesContext.getCurrentInstance().getExternalContext()
                            .redirect(contextPath + "/appointment-success.xhtml");

                    showMessage("Éxito", "Cita agendada correctamente",
                            FacesMessage.SEVERITY_INFO);

                    // Actualizar la lista de horarios disponibles
                    updateAvailableTimeSlots();

                    // Limpiar el formulario
                    clearFields();
                    PrimeFaces.current().ajax().update("appointmentForm");

                } else {
                    showMessage("Error", "No se pudo agendar la cita",
                            FacesMessage.SEVERITY_ERROR);
                }

            } catch (RuntimeException e) {
                logger.log(Level.SEVERE, "Error al preparar los datos de la cita: {0}",
                        e.getMessage());
                showMessage("Error", "Error al preparar los datos: " + e.getMessage(),
                        FacesMessage.SEVERITY_ERROR);
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error general al agendar la cita: {0}", e.getMessage());
            showMessage("Error", "Error al agendar la cita: " + e.getMessage(),
                    FacesMessage.SEVERITY_ERROR);
        }
    }

    private Timestamp getAppointmentTimestamp() {
        try {
            // Convertir la fecha y hora seleccionada a timestamp
            Calendar cal = Calendar.getInstance();
            cal.setTime(selectedDate);

            // Parsear la hora seleccionada
            String[] timeParts = selectedTime.split(":");
            cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeParts[0]));
            cal.set(Calendar.MINUTE, Integer.parseInt(timeParts[1]));
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);

            return new Timestamp(cal.getTimeInMillis());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error creating appointment timestamp: {0}", e.getMessage());
            throw e;
        }
    }

    private boolean isTimeSlotAvailable(Date date, String time) {
        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);

            // Obtener citas existentes solo con la fecha
            List<Timestamp> busySlots = appointmentService.existingAppointmentsByDate(
                    new Timestamp(cal.getTimeInMillis()),
                    selectedEstablishmentId);

            // Verificar si hay alguna cita en el mismo horario
            String timeToCheck = time;  // HH:mm formato

            return busySlots.stream().noneMatch(ts -> {
                Calendar busyCal = Calendar.getInstance();
                busyCal.setTimeInMillis(ts.getTime());
                String busyTime = String.format("%02d:%02d",
                        busyCal.get(Calendar.HOUR_OF_DAY),
                        busyCal.get(Calendar.MINUTE));
                return busyTime.equals(timeToCheck);
            });
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error checking time slot availability: {0}", e.getMessage());
            return false;
        }
    }

    private boolean validateFields() {
        if (selectedPetType == null) {
            showMessage("Error", "Debe seleccionar el tipo de mascota",
                    FacesMessage.SEVERITY_ERROR);
            return false;
        }

        if (selectedAppointmentType == null) {
            showMessage("Error", "Debe seleccionar el tipo de cita",
                    FacesMessage.SEVERITY_ERROR);
            return false;
        }

        if (selectedEstablishmentId == null) {
            showMessage("Error", "Debe seleccionar un establecimiento",
                    FacesMessage.SEVERITY_ERROR);
            return false;
        }

        if (selectedDate == null) {
            showMessage("Error", "Debe seleccionar una fecha",
                    FacesMessage.SEVERITY_ERROR);
            return false;
        }

        if (selectedTime == null) {
            showMessage("Error", "Debe seleccionar una hora",
                    FacesMessage.SEVERITY_ERROR);
            return false;
        }

        if (showVaccineBook && vaccineBook == null) {
            showMessage("Error", "Debe adjuntar el libro de vacunas",
                    FacesMessage.SEVERITY_ERROR);
            return false;
        }

        return true;
    }

    public void clearFields() {
        selectedPetType = null;
        selectedAppointmentType = null;
        selectedEstablishmentId = null;
        selectedDate = null;
        selectedTime = null;
        vaccineBook = null;
        showVaccineBook = false;
        availableTimeSlots = new ArrayList<>();
    }

    public Date getMinDate() {
        return new Date();
    }

    public Date getMaxDate() {
        // Devolver fecha máxima (por ejemplo, 3 meses desde hoy)
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, 3);
        return cal.getTime();
    }

    public List<Integer> getDisabledDays() {
        // 0 = Domingo, 6 = Sábado
        return Arrays.asList(0, 6);
    }

    private void showMessage(String title, String detail, FacesMessage.Severity severity) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, title, detail));
    }

    public Integer getSelectedPetType() {
        return selectedPetType;
    }

    public void setSelectedPetType(Integer selectedPetType) {
        this.selectedPetType = selectedPetType;
    }

    public Integer getSelectedAppointmentType() {
        return selectedAppointmentType;
    }

    public void setSelectedAppointmentType(Integer selectedAppointmentType) {
        this.selectedAppointmentType = selectedAppointmentType;
        onAppointmentTypeChange();
    }

    public Integer getSelectedEstablishmentId() {
        return selectedEstablishmentId;
    }

    public void setSelectedEstablishmentId(Integer selectedEstablishmentId) {
        this.selectedEstablishmentId = selectedEstablishmentId;
    }

    public Date getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(Date selectedDate) {
        this.selectedDate = selectedDate;
    }

    public String getSelectedTime() {
        return selectedTime;
    }

    public void setSelectedTime(String selectedTime) {
        this.selectedTime = selectedTime;
    }

    public UploadedFile getVaccineBook() {
        return vaccineBook;
    }

    public void setVaccineBook(UploadedFile vaccineBook) {
        this.vaccineBook = vaccineBook;
    }

    public List<DetailTO> getPetTypes() {
        return petTypes;
    }

    public List<DetailTO> getAppointmentTypes() {
        return appointmentTypes;
    }

    public List<EstablishmentTO> getEstablishmentsList() {
        return establishmentsList;
    }

    public List<String> getAvailableTimeSlots() {
        return availableTimeSlots;
    }

    public boolean isShowVaccineBook() {
        return showVaccineBook;
    }
}