package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

/*
@author Isabella Lozano Ramos
 */
@Named("appointmentAdministratorController")
@ViewScoped
public class AppointmentAdministratorController implements Serializable {

    private static final Logger logger = Logger.getLogger(AppointmentAdministratorController.class.getName());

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
    private int selectedEstablishmentIdToEdit;
    private Date selectedDate;
    private String selectedTime;
    private Integer selectedStatusAppointment;
    private UploadedFile vaccineBook;
    private Date timeStampToDate;
    private String appointmentHourToEdit;
    private String dateFilterType;
    private String vaccineBookUrl;

    private List<AppointmentTO> adminAppointments;
    private String firstExactlyDateTime;
    private String secondExactlyDateTime;
    private String appointmentTypeParam;
    private String appointmentStatusParam;
    private Integer establishmentIdParam;

    // Listas para dropdowns
    private List<DetailTO> petTypes;
    private List<DetailTO> appointmentTypes;
    private List<DetailTO> appointmentStatuses;
    private List<EstablishmentTO> establishmentsList;
    private List<String> availableTimeSlots;

    private AppointmentTO selectedAppointment;

    // Estados
    private boolean showVaccineBook;
    private boolean initialized;

    private static final List<String> ALL_TIME_SLOTS = Arrays.asList(
            "08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "12:00", "12:30", "13:00", "13:30", "14:00", "14:30", "15:00", "15:30",
            "16:00", "16:30", "17:00", "17:30"
    );

    @PostConstruct
    public void init() {
        petTypes = new ArrayList<>();
        appointmentTypes = new ArrayList<>();
        appointmentStatuses = new ArrayList<>();
        establishmentsList = new ArrayList<>();
        availableTimeSlots = new ArrayList<>();

        adminAppointments = new ArrayList<>();

        // Modify these lines
        firstExactlyDateTime = null;
        secondExactlyDateTime = null;
        appointmentTypeParam = null;
        establishmentIdParam = null;
        dateFilterType = "RANGE"; // Default to range filtering

        selectedAppointment = new AppointmentTO();
        timeStampToDate = null;
        appointmentHourToEdit = "";
        initialized = false;
    }

    //Loads all important data to start
    public void onViewLoad() {
        if (!initialized) {
            checkUserSession();
            loadInitialData();
            loadAdminAppointments();
            updateAvailableTimeSlots();

            initialized = true;

            // Forzar actualizaciÃ³n del formulario
            PrimeFaces.current().ajax().update("appointmentForm");
        }
    }

    public String redirectToCatalog() {
        return "/catalog?faces-redirect=true";
    }

    //Checks for the user session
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

    public void loadAdminAppointments() {
        try {
            logger.log(Level.INFO, "Loading administrative appointments...");

            // Convert dates based on filter type
            Timestamp startDate = null;
            Timestamp endDate = null;

            if ("RANGE".equals(dateFilterType)) {
                startDate = convertStringToTimestamp(firstExactlyDateTime);
                endDate = convertStringToTimestamp(secondExactlyDateTime);
            } else if ("EXACT".equals(dateFilterType)) {
                Date exactDate = convertStringToDate(firstExactlyDateTime);
                if (exactDate != null) {
                    Calendar startCal = Calendar.getInstance();
                    startCal.setTime(exactDate);
                    startCal.set(Calendar.HOUR_OF_DAY, 0);
                    startCal.set(Calendar.MINUTE, 0);
                    startCal.set(Calendar.SECOND, 0);
                    startCal.set(Calendar.MILLISECOND, 0);

                    Calendar endCal = (Calendar) startCal.clone();
                    endCal.set(Calendar.HOUR_OF_DAY, 23);
                    endCal.set(Calendar.MINUTE, 59);
                    endCal.set(Calendar.SECOND, 59);

                    startDate = new Timestamp(startCal.getTimeInMillis());
                    endDate = new Timestamp(endCal.getTimeInMillis());
                }
            }

            // Prepare other parameters
            String appointmentType = appointmentTypeParam;
            String appointmentStatus = appointmentStatusParam;
            Integer establishmentParam = establishmentIdParam;

            // Fetch appointments
            adminAppointments = appointmentService.administrationAppointments(
                    startDate,
                    endDate,
                    appointmentType,
                    appointmentStatus,
                    establishmentParam
            );

            if (adminAppointments != null && !adminAppointments.isEmpty()) {
                logger.log(Level.INFO, "Administrative appointments loaded: {0}", adminAppointments.size());
            } else {
                logger.log(Level.INFO, "No administrative appointments found.");
                showMessage("Info", "No administrative appointments found.", FacesMessage.SEVERITY_INFO);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error loading administrative appointments: {0}", e.getMessage());
            showMessage("Error", "Error loading administrative appointments: " + e.getMessage(), FacesMessage.SEVERITY_ERROR);
        }
    }

    private Date convertStringToDate(String dateString) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        return format.parse(dateString);
    }

    public void onAppointmentPreview(AppointmentTO appointment) {
        this.selectedAppointment = appointment;
        System.out.println("Selected Appointment: " + selectedAppointment);  // Debugging line
    }

    public void onChangeTypeDateFilter() {
        // Reset date filters when changing filter type
        firstExactlyDateTime = null;
        secondExactlyDateTime = null;

        // Update UI
        PrimeFaces.current().ajax().update("filterForm:startDateFilter");
        PrimeFaces.current().ajax().update("filterForm:endDateFilter");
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

                appointmentStatuses = detailService.detailsByMaster("STATUS_APPOINTMENT");
                logger.log(Level.INFO, "Appointment statuses loaded: {0}",
                        appointmentStatuses != null ? appointmentStatuses.size() : 0);

                establishmentsList = establishmentService.administrationEstablishments("EMPTY", "EMPTY");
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

    public Timestamp convertStringToTimestamp(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }

        try {
            // Existing formats + new format for the date string "Sun Dec 15 18:00:00 CST 2024"
            SimpleDateFormat[] formats = {
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), // Format 1: 2024-12-15 18:00:00
                new SimpleDateFormat("dd/MM/yyyy HH:mm"), // Format 2: 15/12/2024 18:00
                new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US), // Format 3: Sun Dec 15 18:00:00 CST 2024
                new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX") // Format 4: 2024-12-15T18:00:00.000+00:00
            };

            for (SimpleDateFormat format : formats) {
                try {
                    Date parsedDate = format.parse(dateString);
                    return new Timestamp(parsedDate.getTime());
                } catch (ParseException e) {
                    // Continue to next format if the current one fails
                    continue;
                }
            }

            // If no format works, throw an exception
            throw new IllegalArgumentException("Unable to parse date: " + dateString);
        } catch (Exception e) {
            // Log the error
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, "Error converting date: " + dateString, e);
            return null;
        }
    }

    // Method to set the selected time based on the appointment timestamp
    public void setSelectedTimeSlotFromAppointment() {
        if (selectedAppointment != null && selectedAppointment.getDateAppointment() != null) {
            this.appointmentHourToEdit = getTimeFromTimestamp(selectedAppointment.getDateAppointment());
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

    private void setEstablishmentIdToEdit() {
        // Ensure the establishment ID is dynamically set from the selected appointment
        selectedEstablishmentIdToEdit = selectedAppointment.getEstablishmentAppointment().getIdEstablishment();
        selectedEstablishmentId = selectedEstablishmentIdToEdit;
    }

    public void onEstablishmentChange() {
        // Update selectedEstablishmentId dynamically based on user selection
        selectedEstablishmentId = selectedEstablishmentIdToEdit;

        logger.log(Level.INFO, "Establishment changed to: {0}", selectedEstablishmentId);

        // Reset dependent fields
        selectedDate = null;
        selectedTime = null;
        availableTimeSlots = new ArrayList<>(ALL_TIME_SLOTS);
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
                logger.log(Level.INFO, "Querying appointments for date and time: {0}", queryTimestamp);

                // Retrieve existing appointments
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

                    logger.log(Level.INFO, "Busy times found: {0}", busyTimes);

                    availableTimeSlots.removeIf(timeSlot -> {
                        boolean isBusy = busyTimes.contains(timeSlot);
                        if (isBusy) {
                            logger.log(Level.INFO, "Removing busy time slot: {0}", timeSlot);
                        }
                        return isBusy;
                    });
                }

                // Remove past time slots if the selected date is today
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

                logger.log(Level.INFO, "Final available time slots: {0}", availableTimeSlots);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error updating time slots: {0}", e.getMessage());
            e.printStackTrace();
            availableTimeSlots = new ArrayList<>();
            showMessage("Error", "Error loading available time slots.", FacesMessage.SEVERITY_ERROR);
        }
    }

    public void onEditButtonClick(AppointmentTO appointment) {
        selectedAppointment = appointment;

        // Initialize selectedDate for the calendar component
        if (selectedAppointment.getDateAppointment() != null) {
            selectedDate = new Date(selectedAppointment.getDateAppointment().getTime());
        }

        // Initialize selectedTime for the dropdown
        splitDateAndTimeFromAppointment(appointment);
        setEstablishmentIdToEdit();
    }

    public void processAppointmentUpdate() {
        try {
            // Validate required fields
            if (selectedDate == null || selectedTime == null) {
                showMessage("Error", "Please select a date and time.", FacesMessage.SEVERITY_ERROR);
                return;
            }

            // Check time slot availability
            if (!isTimeSlotAvailable(selectedDate, selectedTime)) {
                showMessage("Error", "The selected time slot is no longer available. Please choose another.", FacesMessage.SEVERITY_ERROR);
                updateAvailableTimeSlots();
                return;
            }

            // Combine selectedDate and selectedTime into a Timestamp
            Timestamp newTimestamp = createTimestampFromDateTime(selectedDate, selectedTime);
            selectedAppointment.setDateAppointment(newTimestamp);

            // Validate and set related entities (pet type, appointment type, status, establishment)
            validateAndSetAppointmentDetails();

            // Set vaccine book information if applicable
            if (showVaccineBook && vaccineBook != null) {
                selectedAppointment.setVaccineInformationAppointment(vaccineBook.getFileName());
            }

            // Update the appointment via service
            appointmentService.updateAppointment(selectedAppointment);

            // Show success message
            showMessage("Success", "The appointment was successfully updated.", FacesMessage.SEVERITY_INFO);

            // Refresh table and close dialog
            loadAdminAppointments();
            PrimeFaces.current().executeScript("PF('editAppointmentDialog').hide()");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error updating appointment: {0}", e.getMessage());
            showMessage("Error", "Could not update the appointment.", FacesMessage.SEVERITY_ERROR);
        }
    }

    public String getVaccineBookUrl() {
        if (selectedAppointment != null && selectedAppointment.getVaccineInformationAppointment() != null) {
            return "resources/demo" + selectedAppointment.getVaccineInformationAppointment(); // Adjust the path as needed
        }
        return null; // No image to show
    }

    private void validateAndSetAppointmentDetails() throws Exception {
        // Validate and set pet type
        DetailTO selectedPetTypeDetail = detailService.detailByCode(selectedAppointment.getPetAppointment().getCodeDetail());
        if (selectedPetTypeDetail == null) {
            throw new Exception("Pet type not found.");
        }
        selectedAppointment.setPetAppointment(selectedPetTypeDetail);

        // Validate and set appointment type
        DetailTO selectedAppointmentTypeDetail = detailService.detailByCode(selectedAppointment.getTypeAppointment().getCodeDetail());
        if (selectedAppointmentTypeDetail == null) {
            throw new Exception("Appointment type not found.");
        }
        selectedAppointment.setTypeAppointment(selectedAppointmentTypeDetail);

        // Validate and set appointment status
        DetailTO selectedAppointmentStatusDetail = detailService.detailByCode(selectedAppointment.getStatusAppointment().getCodeDetail());
        if (selectedAppointmentStatusDetail == null) {
            throw new Exception("Appointment status not found.");
        }
        selectedAppointment.setStatusAppointment(selectedAppointmentStatusDetail);

        // Validate and set establishment
        EstablishmentTO selectedEstablishment = establishmentService.getEstablishmentById(selectedEstablishmentIdToEdit);
        if (selectedEstablishment == null) {
            throw new Exception("Establishment not found.");
        }
        selectedAppointment.setEstablishmentAppointment(selectedEstablishment);
    }

    private Timestamp createTimestampFromDateTime(Date date, String time) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            // Parse the time string (HH:mm)
            String[] timeParts = time.split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);

            // Set the parsed time into the calendar
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            return new Timestamp(calendar.getTimeInMillis());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error creating Timestamp from Date and Time: {0}", e.getMessage());
            throw e;
        }
    }

    private String getTimeFromTimestamp(Timestamp timestamp) {
        if (timestamp == null) {
            return null;
        }
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(timestamp.getTime());

            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            // Format time as HH:mm
            return String.format("%02d:%02d", hour, minute);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error extracting time from timestamp: {0}", e.getMessage());
            return null;
        }
    }

    public void splitDateAndTimeFromAppointment(AppointmentTO appointment) {
        if (appointment == null || appointment.getDateAppointment() == null) {
            logger.log(Level.WARNING, "Appointment or date is null.");
            return;
        }

        Timestamp dateAppointment = appointment.getDateAppointment();

        // Step 1: Extract Date and Time for temporary display
        selectedDate = new Date(dateAppointment.getTime());  // Extract Date as Date object
        selectedTime = getTimeFromTimestamp(dateAppointment);  // Extract Time as String (HH:mm)

        // Log the extracted values for debugging
        logger.log(Level.INFO, "Extracted Date: {0}, Extracted Time: {1}", new Object[]{selectedDate, selectedTime});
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

    public void clearFilterFields() {
        // Reset filter-specific fields
        firstExactlyDateTime = "";
        secondExactlyDateTime = "";
        appointmentTypeParam = "";
        appointmentStatusParam = "";
        establishmentIdParam = null;

        // Load appointments with reset filters
        loadAdminAppointments();

        // Reset form inputs visually
        PrimeFaces.current().resetInputs("filterForm:startDateFilter");
        PrimeFaces.current().resetInputs("filterForm:endDateFilter");
        PrimeFaces.current().resetInputs("filterForm:appointmentTypeFilter");
        PrimeFaces.current().resetInputs("filterForm:appointmentStatusFilter");
        PrimeFaces.current().resetInputs("filterForm:establishmentFilter");

        // Force update of the entire form and table
        PrimeFaces.current().ajax().update("appointmentForm:appointmentTable");
    }

    public Date getMinDate() {
        return new Date();
    }

    public Date getMaxDate() {
        // Devolver fecha mÃ¡xima (por ejemplo, 3 meses desde hoy)
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, 3);
        return cal.getTime();
    }

    public List<Integer> getDisabledDays() {
        // 0 = Domingo, 6 = SÃ¡bado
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

    public AppointmentService getAppointmentService() {
        return appointmentService;
    }

    public void setAppointmentService(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    public EstablishmentService getEstablishmentService() {
        return establishmentService;
    }

    public void setEstablishmentService(EstablishmentService establishmentService) {
        this.establishmentService = establishmentService;
    }

    public DetailService getDetailService() {
        return detailService;
    }

    public void setDetailService(DetailService detailService) {
        this.detailService = detailService;
    }

    public List<AppointmentTO> getAdminAppointments() {
        return adminAppointments;
    }

    public void setAdminAppointments(List<AppointmentTO> adminAppointments) {
        this.adminAppointments = adminAppointments;
    }

    public String getFirstExactlyDateTime() {
        return firstExactlyDateTime;
    }

    public void setFirstExactlyDateTime(String firstExactlyDateTime) {
        this.firstExactlyDateTime = firstExactlyDateTime;
    }

    public String getSecondExactlyDateTime() {
        return secondExactlyDateTime;
    }

    public void setSecondExactlyDateTime(String secondExactlyDateTime) {
        this.secondExactlyDateTime = secondExactlyDateTime;
    }

    public String getAppointmentTypeParam() {
        return appointmentTypeParam;
    }

    public void setAppointmentTypeParam(String appointmentTypeParam) {
        this.appointmentTypeParam = appointmentTypeParam;
    }

    public Integer getEstablishmentIdParam() {
        return establishmentIdParam;
    }

    public void setEstablishmentIdParam(Integer establishmentIdParam) {
        this.establishmentIdParam = establishmentIdParam;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void setInitialized(boolean initialized) {
        this.initialized = initialized;
    }

    public AppointmentTO getSelectedAppointment() {
        return selectedAppointment;
    }

    public void setSelectedAppointment(AppointmentTO selectedAppointment) {
        this.selectedAppointment = selectedAppointment;
    }

    public Date getTimeStampToDate() {
        return timeStampToDate;
    }

    public void setTimeStampToDate(Date timeStampToDate) {
        this.timeStampToDate = timeStampToDate;
    }

    public String getAppointmentHourToEdit() {
        return appointmentHourToEdit;
    }

    public void setAppointmentHourToEdit(String appointmentHourToEdit) {
        this.appointmentHourToEdit = appointmentHourToEdit;
    }

    public String getDateFilterType() {
        return dateFilterType;
    }

    public void setDateFilterType(String dateFilterType) {
        this.dateFilterType = dateFilterType;
    }

    public Integer getSelectedStatusAppointment() {
        return selectedStatusAppointment;
    }

    public void setSelectedStatusAppointment(Integer selectedStatusAppointment) {
        this.selectedStatusAppointment = selectedStatusAppointment;
    }

    public String getAppointmentStatusParam() {
        return appointmentStatusParam;
    }

    public void setAppointmentStatusParam(String appointmentStatusParam) {
        this.appointmentStatusParam = appointmentStatusParam;
    }

    public List<DetailTO> getAppointmentStatuses() {
        return appointmentStatuses;
    }

    public void setAppointmentStatuses(List<DetailTO> appointmentStatuses) {
        this.appointmentStatuses = appointmentStatuses;
    }

    public int getSelectedEstablishmentIdToEdit() {
        return selectedEstablishmentIdToEdit;
    }

    public void setSelectedEstablishmentIdToEdit(int selectedEstablishmentIdToEdit) {
        this.selectedEstablishmentIdToEdit = selectedEstablishmentIdToEdit;
    }

    
}