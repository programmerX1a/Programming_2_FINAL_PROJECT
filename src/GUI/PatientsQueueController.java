package GUI;

import exception.UnauthorizedAccessException;
import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modules.*;
import programming_2_final_project.SceneNavigator;

public class PatientsQueueController implements Initializable {

    // ───────────── sidebar ─────────────
    @FXML private Button overview, patients, doctors, appointments, patients_queue,
                         consultations, pharmacy, billing, reports, users, logout;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── 1. check-in ─────────────
    @FXML private TableView<Appointment> checkin_list;
    @FXML private TableColumn<Appointment, String> ci_time_col;
    @FXML private TableColumn<Appointment, String> ci_patient_col;
    @FXML private TableColumn<Appointment, String> ci_doctor_col;
    @FXML private ComboBox<Priority> priority_box;
    @FXML private Button checkin_btn;

    // ───────────── 2. waiting ─────────────
    @FXML private TableView<QueueEntry> queue_list;
    @FXML private TableColumn<QueueEntry, String> q_token_col;
    @FXML private TableColumn<QueueEntry, String> q_patient_col;
    @FXML private TableColumn<QueueEntry, String> q_doctor_col;
    @FXML private TableColumn<QueueEntry, String> q_priority_col;
    @FXML private TableColumn<QueueEntry, String> q_wait_col;
    @FXML private Button call_btn;

    // ───────────── 3. called ─────────────
    @FXML private TableView<QueueEntry> called_list;
    @FXML private TableColumn<QueueEntry, String> c_token_col;
    @FXML private TableColumn<QueueEntry, String> c_patient_col;
    @FXML private TableColumn<QueueEntry, String> c_doctor_col;
    @FXML private Button start_btn;
    @FXML private Button noshow_btn;

    // ───────────── 4. in progress ─────────────
    @FXML private TableView<Appointment> progress_list;
    @FXML private TableColumn<Appointment, String> p_patient_col;
    @FXML private TableColumn<Appointment, String> p_doctor_col;
    @FXML private TableColumn<Appointment, String> p_time_col;

    @FXML private Label error;

    private Session session;
    private QueueService queueService;
    private Timeline autoRefresh;

    // ═════════════ setup ═════════════

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());

        try {
            // patients and doctors are needed to load the appointments
            PatientService patientService = new PatientServiceProxy(new PatientServiceImplementation(), session);
            DoctorService doctorService = new DoctorProxyService(new DoctorImplementationService(), session);
            AppointmentService appointmentService =
                    new AppointmentServiceImplementation(patientService.getAll(), doctorService.getAllDoctors());

            queueService = new QueueServiceProxy(new QueueServiceImplementation(appointmentService), session);
        } catch (IllegalStateException exc) {          // missing or broken data file
            error.setText(exc.getMessage());
            return;
        }

        refresh();

        // every 30 s: complete finished consultations and update the waiting times
        autoRefresh = new Timeline(new KeyFrame(javafx.util.Duration.seconds(5), ev -> refresh()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        priority_box.getItems().setAll(Priority.values());
        priority_box.setValue(Priority.NORMAL);

        ci_time_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTime().toString()));
        ci_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getName()));
        ci_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctor().getName()));

        q_token_col.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getToken()));
        q_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getPatient().getName()));
        q_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getDoctor().getName()));
        q_priority_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPriority().name()));
        q_wait_col.setCellValueFactory(c -> new SimpleStringProperty(
                Duration.between(c.getValue().getCheckInTime(), LocalDateTime.now()).toMinutes() + " min"));

        c_token_col.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getToken()));
        c_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getPatient().getName()));
        c_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getDoctor().getName()));

        p_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getName()));
        p_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctor().getName()));
        p_time_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTime().toString()));

        checkin_list.setPlaceholder(new Label("No appointments to check in today"));
        queue_list.setPlaceholder(new Label("Nobody is waiting"));
        called_list.setPlaceholder(new Label("Nobody called"));
        progress_list.setPlaceholder(new Label("No consultations in progress"));
    }

    // ═════════════ actions ═════════════

    @FXML
    private void checkIn() {
        try {
            QueueEntry e = queueService.checkIn(checkin_list.getSelectionModel().getSelectedItem(),
                                                priority_box.getValue());
            refresh();
            error.setText(e.getAppointment().getPatient().getName() + " checked in, token #" + e.getToken());
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void callNext() {
        try {
            QueueEntry e = queueService.callNext();
            refresh();
            called_list.getSelectionModel().select(e);
            error.setText("Calling token #" + e.getToken() + ": " + e.getAppointment().getPatient().getName());
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void startConsultation() {
        try {
            QueueEntry e = called_list.getSelectionModel().getSelectedItem();
            queueService.start(e);
            refresh();
            error.setText("Consultation started for " + e.getAppointment().getPatient().getName());
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void markNoShow() {
        try {
            QueueEntry e = called_list.getSelectionModel().getSelectedItem();
            if (e == null) throw new IllegalArgumentException("Select a called patient first");

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Mark " + e.getAppointment().getPatient().getName() + " as no-show?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            queueService.noShow(e);
            refresh();
            error.setText("Token #" + e.getToken() + " marked as no-show");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ helpers ═════════════

    private void refresh() {
        try {
            int done = queueService.completeFinished();      // IN_PROGRESS → COMPLETED after 30 min
            checkin_list.getItems().setAll(queueService.getCheckInCandidates());
            queue_list.getItems().setAll(queueService.getWaiting());
            called_list.getItems().setAll(queueService.getCalled());
            progress_list.getItems().setAll(queueService.getInProgress());
            if (done > 0) error.setText(done + " consultation(s) completed");
        } catch (IllegalStateException exc) {               // e.g. saving failed
            error.setText(exc.getMessage());
        }
    }

    private Stage stageOf(ActionEvent e) {
        if (autoRefresh != null) autoRefresh.stop();       // stop the timer when leaving this page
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
        Stage stage = stageOf(e);
        session.logout();
        LoginController c = SceneNavigator.switchTo(stage, "Login");
        c.init(session);
    }
}