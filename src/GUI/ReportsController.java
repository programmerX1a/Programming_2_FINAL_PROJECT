package GUI;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modules.*;
import programming_2_final_project.SceneNavigator;

// Shows the activity recorded in the Session (read-only)
public class ReportsController implements Initializable {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ───────────── sidebar ─────────────
    @FXML private Button overview, patients, doctors, appointments, patients_queue,
                         consultations, pharmacy, billing, reports, users, logout;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── activity log ─────────────
    @FXML private Label logs_title;
    @FXML private TableView<Log> logs_table;
    @FXML private TableColumn<Log, String> log_time_col;
    @FXML private TableColumn<Log, String> log_desc_col;

    private Session session;

    // ═════════════ setup ═════════════

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());

        ArrayList<Log> logs = new ArrayList<>(session.getLogs());
        Collections.reverse(logs);                          // newest first
        logs_table.getItems().setAll(logs);
        logs_title.setText("Activity log (" + logs.size() + ")");
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        log_time_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTime().format(TIME_FORMAT)));
        log_desc_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        logs_table.setPlaceholder(new Label("No activity recorded yet"));
    }

    private Stage stageOf(ActionEvent e) {
        return (Stage) ((Node) e.getSource()).getScene().getWindow();
    }

    // ═════════════ sidebar navigation ═════════════

    @FXML
    public void switch_overview(ActionEvent e) {
        DashboardController c = SceneNavigator.switchTo(stageOf(e), "Dashboard");
        c.init(session);
    }

    @FXML
    public void switch_patients(ActionEvent e) {
        PatientsController c = SceneNavigator.switchTo(stageOf(e), "Patients");
        c.init(session);
    }

    @FXML
    public void switch_doctors(ActionEvent e) {
        DoctorsController c = SceneNavigator.switchTo(stageOf(e), "Doctors");
        c.init(session);
    }

    @FXML
    public void switch_appointments(ActionEvent e) {
        AppointmentsController c = SceneNavigator.switchTo(stageOf(e), "Appointments");
        c.init(session);
    }

    @FXML
    public void switch_patientsQueue(ActionEvent e) {
        PatientsQueueController c = SceneNavigator.switchTo(stageOf(e), "PatientsQueue");
        c.init(session);
    }

    @FXML
    public void switch_consultations(ActionEvent e) {
        ConsultationsController c = SceneNavigator.switchTo(stageOf(e), "Consultations");
        c.init(session);
    }

    @FXML
    public void switch_pharmacy(ActionEvent e) {
        PharmacyController c = SceneNavigator.switchTo(stageOf(e), "Pharmacy");
        c.init(session);
    }

    @FXML
    public void switch_billing(ActionEvent e) {
        BillingController c = SceneNavigator.switchTo(stageOf(e), "Billing");
        c.init(session);
    }

    @FXML
    public void switch_reports(ActionEvent e) {
        ReportsController c = SceneNavigator.switchTo(stageOf(e), "Reports");
        c.init(session);
    }

    @FXML
    public void switch_users(ActionEvent e) {
        UsersController c = SceneNavigator.switchTo(stageOf(e), "Users");
        c.init(session);
    }

    @FXML
    public void switch_login(ActionEvent e) {
        session.logout();
        LoginController c = SceneNavigator.switchTo(stageOf(e), "Login");
        c.init(session);
    }
}
