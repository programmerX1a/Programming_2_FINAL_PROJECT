package GUI;

import exception.UnauthorizedAccessException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modules.*;
import programming_2_final_project.SceneNavigator;

public class UsersController implements Initializable {

    // ───────────── sidebar ─────────────
    @FXML private Button overview, patients, doctors, appointments, patients_queue,
                         consultations, pharmacy, billing, reports, users, logout;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── form + table ─────────────
    @FXML private TextField username;
    @FXML private TextField password;
    @FXML private ComboBox<String> role_box;
    @FXML private TextField search_bar;
    @FXML private TableView<User> users_list;
    @FXML private TableColumn<User, String> name_col;
    @FXML private TableColumn<User, String> password_col;
    @FXML private TableColumn<User, String> role_col;
    @FXML private Label error;

    private final ObservableList<User> users_array = FXCollections.observableArrayList();
    private Session session;
    private UserService userService;

    // ═════════════ setup ═════════════

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());

        try {
            userService = new UserServiceProxy(new UserServiceImplementation(session), session);
            users_array.setAll(userService.getAll());       // the proxy blocks non-admins here
        } catch (UnauthorizedAccessException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        role_box.getItems().setAll(Role.NAMES);            // only the five roles can be chosen

        name_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        password_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPassword()));
        role_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().getRole()));
        users_list.setItems(users_array);
        users_list.setPlaceholder(new Label("No users to show"));

        users_list.getSelectionModel().selectedItemProperty().addListener((obs, old, u) -> {
            if (u != null) {
                username.setText(u.getName());
                password.setText(u.getPassword());
                role_box.setValue(u.getRole().getRole());
            }
        });

        search_bar.textProperty().addListener((obs, old, text) -> {
            if (userService == null) return;
            try {
                if (text.isBlank()) users_list.setItems(users_array);
                else users_list.setItems(FXCollections.observableArrayList(userService.search(text)));
            } catch (UnauthorizedAccessException exc) {
                error.setText(exc.getMessage());
            }
        });
    }

    // ═════════════ actions ═════════════

    @FXML
    private void add() {
        try {
            User u = userService.add(username.getText(), password.getText(), role_box.getValue());
            users_array.add(u);
            clearForm();
            error.setText("User " + u.getName() + " added");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void update() {
        try {
            User u = users_list.getSelectionModel().getSelectedItem();
            userService.update(u, username.getText(), password.getText(), role_box.getValue());
            users_list.refresh();
            error.setText("User " + u.getName() + " updated");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void remove() {
        try {
            User u = users_list.getSelectionModel().getSelectedItem();
            if (u == null) throw new IllegalArgumentException("Select a user first");

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Remove user " + u.getName() + "?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            userService.remove(u);
            users_array.remove(u);
            clearForm();
            error.setText("User removed");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ helpers ═════════════

    private void clearForm() {
        username.clear();
        password.clear();
        role_box.setValue(null);
        users_list.getSelectionModel().clearSelection();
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