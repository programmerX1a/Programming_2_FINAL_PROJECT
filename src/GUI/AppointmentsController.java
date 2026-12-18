package GUI;

import exception.UnauthorizedAccessException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ResourceBundle;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import modules.*;
import programming_2_final_project.SceneNavigator;

public class AppointmentsController implements Initializable {

    // ───────────── sidebar ─────────────
    @FXML private Button overview, patients, doctors, appointments, patients_queue,
                         consultations, pharmacy, billing, reports, users, logout;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── booking form ─────────────
    @FXML private ComboBox<Patient> patient_box;
    @FXML private ComboBox<Doctor> doctor_box;
    @FXML private DatePicker date_picker;
    @FXML private ListView<LocalTime> slot_list;
    @FXML private Button book_btn;

    // ───────────── appointments table ─────────────
    @FXML private TableView<Appointment> appointments_list;
    @FXML private TableColumn<Appointment, String> appt_id_col;
    @FXML private TableColumn<Appointment, String> appt_patient_col;
    @FXML private TableColumn<Appointment, String> appt_doctor_col;
    @FXML private TableColumn<Appointment, String> appt_date_col;
    @FXML private TableColumn<Appointment, String> appt_time_col;
    @FXML private TableColumn<Appointment, String> appt_status_col;
    @FXML private Button cancel_btn;

    @FXML private Label error;

    private final ObservableList<Appointment> appointments_array = FXCollections.observableArrayList();

    private Session session;
    private AppointmentService appointmentService;
    private AppointmentMediator mediator;

    // ═════════════ setup ═════════════

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());

        try {
            PatientService patientService = new PatientServiceProxy(new PatientServiceImplementation(), session);
            DoctorService doctorService = new DoctorProxyService(new DoctorImplementationService(), session);

            appointmentService = new AppointmentServiceProxy(
                    new AppointmentServiceImplementation(patientService.getAll(), doctorService.getAllDoctors()),
                    session);

            // step 1 only offers active patients
            for (Patient p : patientService.getAll())
                if (p.getStatus()) patient_box.getItems().add(p);
            doctor_box.getItems().setAll(doctorService.getAllDoctors());
            appointments_array.setAll(appointmentService.getAll());

        } catch (IllegalStateException exc) {          // missing or broken data file
            error.setText(exc.getMessage());
            return;
        }

        // the mediator coordinates the booking form
        mediator = new AppointmentFormMediator(patient_box, doctor_box, date_picker, slot_list, book_btn, appointmentService);

        patient_box.valueProperty().addListener((o, a, b) -> mediator.patientChanged());
        doctor_box.valueProperty().addListener((o, a, b) -> mediator.doctorChanged());
        date_picker.valueProperty().addListener((o, a, b) -> mediator.dateChanged());
        slot_list.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mediator.slotChanged());
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // how patients and doctors appear in the dropdowns
        showAs(patient_box, p -> p.getID() + " - " + p.getName());
        showAs(doctor_box, d -> d.getName() + " (" + d.getDepartment().getName() + ")");

        // grey out past dates and days the chosen doctor doesn't work
        date_picker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                Doctor d = doctor_box.getValue();
                boolean off = empty || d == null || date.isBefore(LocalDate.now()) || !worksOn(d, date);
                setDisable(off);
            }
        });

        // table columns
        appt_id_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getID())));
        appt_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getName()));
        appt_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctor().getName()));
        appt_date_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().toString()));
        appt_time_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTime().toString()));
        appt_status_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));

        appointments_list.setItems(appointments_array);
        appointments_list.setPlaceholder(new Label("No appointments yet"));
    }

    // ═════════════ actions ═════════════

    @FXML
    private void book() {
        try {
            Appointment a = appointmentService.book(
                    patient_box.getValue(), doctor_box.getValue(),
                    date_picker.getValue(), slot_list.getSelectionModel().getSelectedItem());

            appointments_array.add(a);
            mediator.refreshSlots();                     // the booked time disappears from the list
            error.setText("Booked: " + a.getPatient().getName() + " with "
                    + a.getDoctor().getName() + " on " + a.getDate() + " at " + a.getTime());
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void cancelAppointment() {
        try {
            Appointment a = appointments_list.getSelectionModel().getSelectedItem();
            if (a == null) throw new IllegalArgumentException("Select an appointment in the table first");

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Cancel appointment " + a.getID() + " for " + a.getPatient().getName() + "?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            appointmentService.cancel(a);                // State: throws if it can't be cancelled
            appointments_list.refresh();                 // status column → CANCELLED
            mediator.refreshSlots();                     // the freed time becomes available again
            error.setText("Appointment " + a.getID() + " cancelled");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ helpers ═════════════

    private boolean worksOn(Doctor d, LocalDate date) {
        Days day = Days.valueOf(date.getDayOfWeek().name());
        for (Schedule s : d.getSchedule())
            if (s.getDay() == day) return true;
        return false;
    }

    // shows items in a ComboBox using the given text instead of toString()
    private <T> void showAs(ComboBox<T> box, Function<T, String> text) {
        box.setConverter(new StringConverter<T>() {
            @Override public String toString(T item)  { return item == null ? "" : text.apply(item); }
            @Override public T fromString(String s)   { return null; }
        });
    }

    private Stage stageOf(ActionEvent e) {
        return (Stage) ((Node) e.getSource()).getScene().getWindow();
    }

    // ═════════════ sidebar navigation ═════════════

    @FXML public void switch_overview(ActionEvent e)      { DashboardController c = SceneNavigator.switchTo(stageOf(e), "Dashboard"); c.init(session); }
    @FXML public void switch_patients(ActionEvent e)      { PatientsController c = SceneNavigator.switchTo(stageOf(e), "Patients"); c.init(session); }
    @FXML public void switch_doctors(ActionEvent e)       { DoctorsController c = SceneNavigator.switchTo(stageOf(e), "Doctors"); c.init(session); }
    @FXML public void switch_appointments(ActionEvent e)  { AppointmentsController c = SceneNavigator.switchTo(stageOf(e), "Appointments"); c.init(session); }
    @FXML public void switch_patientsQueue(ActionEvent e) { PatientsQueueController c = SceneNavigator.switchTo(stageOf(e), "PatientsQueue"); c.init(session); }
    @FXML public void switch_consultations(ActionEvent e) { ConsultationsController c = SceneNavigator.switchTo(stageOf(e), "Consultations"); c.init(session); }
    @FXML public void switch_pharmacy(ActionEvent e)      { PharmacyController c = SceneNavigator.switchTo(stageOf(e), "Pharmacy"); c.init(session); }
    @FXML public void switch_billing(ActionEvent e)       { BillingController c = SceneNavigator.switchTo(stageOf(e), "Billing"); c.init(session); }
    @FXML public void switch_reports(ActionEvent e)       { ReportsController c = SceneNavigator.switchTo(stageOf(e), "Reports"); c.init(session); }
    @FXML public void switch_users(ActionEvent e)         { UsersController c = SceneNavigator.switchTo(stageOf(e), "Users"); c.init(session); }

    @FXML
    public void switch_login(ActionEvent e) {
        session.logout();
        LoginController c = SceneNavigator.switchTo(stageOf(e), "Login");
        c.init(session);
    }
}