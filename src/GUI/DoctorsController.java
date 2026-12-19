package GUI;

import exception.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modules.*;
import programming_2_final_project.SceneNavigator;
import GUI.*;

/**
 * FXML Controller class
 *
 * @author PC
 */
public class DoctorsController implements Initializable {

    // ───────────── sidebar ─────────────
    @FXML private Button patients;
    @FXML private Button appointments;
    @FXML private Button patients_queue;
    @FXML private Button consultations;
    @FXML private Button pharmacy;
    @FXML private Button billing;
    @FXML private Button reports;
    @FXML private Button users;
    @FXML private Button doctors;
    @FXML private Button logout;

    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── doctors table ─────────────
    @FXML private TableView<Doctor> doctors_list;
    @FXML private TableColumn<Doctor, String> doctor_id_col;
    @FXML private TableColumn<Doctor, String> doctor_name_col;
    @FXML private TableColumn<Doctor, String> department_col;
    @FXML private TableColumn<Doctor, String> fee_col;
    @FXML private TableColumn<Doctor, String> schedule_col;

    // ───────────── doctor form ─────────────
    @FXML private TextField id;
    @FXML private TextField name;
    @FXML private ComboBox<Department> department_box;
    @FXML private TextField fee;

    // ───────────── schedule editor ─────────────
    @FXML private ComboBox<Days> day_box;
    @FXML private Spinner<Integer> start_hour;
    @FXML private Spinner<Integer> end_hour;
    @FXML private ListView<Schedule> schedule_list;

    // ───────────── departments ─────────────
    @FXML private TextField department_name;
    @FXML private ListView<Department> department_list;

    // ───────────── header ─────────────
    @FXML private TextField search_bar;
    @FXML private Label error;

    private final ObservableList<Doctor> doctors_array = FXCollections.observableArrayList();
    private final ObservableList<Department> departments_array = FXCollections.observableArrayList();

    private Session session;
    private DoctorService doctorService;

    // ═════════════ setup ═════════════

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());

        try {
            doctorService = new DoctorProxyService(new DoctorImplementationService(), session);
            doctors_array.setAll(doctorService.getAllDoctors());
            departments_array.setAll(doctorService.getAllDepartments());
        } catch (IllegalStateException exc) {          // a data file is missing or broken
            error.setText(exc.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        doctor_id_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getID())));
        doctor_name_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        department_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepartment().getName()));
        fee_col.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getFee())));
        schedule_col.setCellValueFactory(c -> new SimpleStringProperty(scheduleText(c.getValue())));

        day_box.getItems().setAll(Days.values());
        start_hour.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 9));
        end_hour.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 24, 17));

        doctors_list.setItems(doctors_array);
        department_box.setItems(departments_array);
        department_list.setItems(departments_array);
        id.setEditable(true);

        // clicking a doctor fills the form and shows their working hours
        doctors_list.getSelectionModel().selectedItemProperty().addListener((obs, old, d) -> {
            if (d != null) {
                id.setText(String.valueOf(d.getID()));
                name.setText(d.getName());
                fee.setText(String.valueOf(d.getFee()));
                department_box.setValue(findDepartment(d.getDepartment().getID()));
                schedule_list.getItems().setAll(d.getSchedule());
            } else {
                schedule_list.getItems().clear();
            }
        });
    }

    // ═════════════ doctors ═════════════

    @FXML
    private void add() {
        try {
            Doctor d = new Doctor(nextDoctorId(), readDepartment(), readName(), readFee(), new ArrayList<Schedule>());
            doctorService.addDoctor(d);                 // proxy checks MANAGE_DOCTORS → real adds + saves
            doctors_array.add(d);
            clearForm();
            error.setText("");
        } catch (NumberFormatException exc) {
            error.setText("Enter numbers for fields that require numbers");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void update() {
        try {
            Doctor old = doctors_list.getSelectionModel().getSelectedItem();
            if (old == null) throw new IllegalArgumentException("Select a doctor first");

            Doctor updated = new Doctor(nextDoctorId(), readDepartment(), readName(), readFee(), new ArrayList<Schedule>());
            doctorService.updateDoctor(old, updated);   // keeps the existing schedule

            doctors_array.set(doctors_array.indexOf(old), updated);
            doctors_list.getSelectionModel().select(updated);
            error.setText("");
        } catch (NumberFormatException exc) {
            error.setText("Enter numbers for fields that require numbers");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void remove() {
        try {
            Doctor d = doctors_list.getSelectionModel().getSelectedItem();
            if (d == null) throw new IllegalArgumentException("Select a doctor first");

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Remove " + d.getName() + "? This cannot be undone.", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            doctorService.removeDoctor(d);
            doctors_array.remove(d);
            clearForm();
            error.setText("");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void search() {
        String text = search_bar.getText().trim();
        if (text.isEmpty()) {
            doctors_list.setItems(doctors_array);
        } else {
            doctors_list.setItems(FXCollections.observableArrayList(doctorService.searchDoctors(text)));
        }
        error.setText("");
    }

    // ═════════════ schedules ═════════════

    @FXML
    private void addHours() {
        try {
            Doctor d = doctors_list.getSelectionModel().getSelectedItem();
            if (d == null) throw new IllegalArgumentException("Select a doctor first");
            if (day_box.getValue() == null) throw new IllegalArgumentException("Choose a day");

            Schedule s = new Schedule(day_box.getValue(),
                    new Hours(start_hour.getValue(), end_hour.getValue()));   // Hours validates start < end
            doctorService.addSchedule(d, s);                                   // Doctor checks overlaps

            schedule_list.getItems().setAll(d.getSchedule());
            doctors_list.refresh();
            error.setText("");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void removeHours() {
        try {
            Doctor d = doctors_list.getSelectionModel().getSelectedItem();
            if (d == null) throw new IllegalArgumentException("Select a doctor first");

            doctorService.removeSchedule(d, schedule_list.getSelectionModel().getSelectedItem());

            schedule_list.getItems().setAll(d.getSchedule());
            doctors_list.refresh();
            error.setText("");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ departments ═════════════

    @FXML
    private void addDepartment() {
        try {
            Department dep = doctorService.addDepartment(department_name.getText());   // checks MANAGE_DEPARTMENTS
            departments_array.add(dep);
            department_name.clear();
            error.setText("");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void removeDepartment() {
        try {
            Department dep = department_list.getSelectionModel().getSelectedItem();
            if (dep == null) throw new IllegalArgumentException("Select a department first");

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Remove department " + dep.getName() + "?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            doctorService.removeDepartment(dep);       // blocked if the department still has doctors
            departments_array.remove(dep);
            error.setText("");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ helpers ═════════════

    private String readName() {
        if (name.getText().isBlank()) throw new IllegalArgumentException("Name cannot be empty");
        return name.getText().trim();
    }

    private Department readDepartment() {
        if (department_box.getValue() == null) throw new IllegalArgumentException("Choose a department");
        return department_box.getValue();
    }

    private double readFee() {
        if (fee.getText().isBlank()) throw new IllegalArgumentException("Fee is required");
        double value = Double.parseDouble(fee.getText().trim());   // NumberFormatException → caught by caller
        if (value < 0) throw new IllegalArgumentException("Fee cannot be negative");
        return value;
    }

    private int nextDoctorId() {
    String text = id.getText().trim();

    if (text.isEmpty()) {                                   // nothing typed → auto ID
        int max = 0;
        for (Doctor d : doctors_array) max = Math.max(max, d.getID());
        return max + 1;
    }

    int chosen = Integer.parseInt(text);                     // typed → use it (NumberFormatException → caught)
    if (chosen <= 0)
        throw new IllegalArgumentException("ID must be a positive number");
    return chosen;
    }

    private Department findDepartment(int depId) {
        for (Department dep : departments_array)
            if (dep.getID() == depId) return dep;
        return null;
    }

    private String scheduleText(Doctor d) {
        if (d.getSchedule().isEmpty()) return "No hours set";
        StringBuilder sb = new StringBuilder();
        for (Schedule s : d.getSchedule()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(s);
        }
        return sb.toString();
    }

    private void clearForm() {
        id.clear();
        name.clear();
        fee.clear();
        department_box.setValue(null);
        schedule_list.getItems().clear();
        doctors_list.getSelectionModel().clearSelection();
    }

    private Stage stageOf(ActionEvent e) {
        return (Stage) ((Node) e.getSource()).getScene().getWindow();
    }

    // ═════════════ sidebar navigation ═════════════

    @FXML
    public void switch_overview(ActionEvent e) {
        DashboardController controller = SceneNavigator.switchTo(stageOf(e), "Dashboard");
        controller.init(session);
    }

    @FXML
    public void switch_patients(ActionEvent e) {
        PatientsController controller = SceneNavigator.switchTo(stageOf(e), "Patients");
        controller.init(session);
    }

    @FXML
    public void switch_doctors(ActionEvent e) {
        DoctorsController controller = SceneNavigator.switchTo(stageOf(e), "Doctors");
        controller.init(session);
    }

    @FXML
    public void switch_appointments(ActionEvent e) {
        AppointmentsController controller = SceneNavigator.switchTo(stageOf(e), "Appointments");
        controller.init(session);
    }

    @FXML
    public void switch_patientsQueue(ActionEvent e) {
        PatientsQueueController controller = SceneNavigator.switchTo(stageOf(e), "PatientsQueue");
        controller.init(session);
    }

    @FXML
    public void switch_consultations(ActionEvent e) {
        ConsultationsController controller = SceneNavigator.switchTo(stageOf(e), "Consultations");
        controller.init(session);
    }

    @FXML
    public void switch_pharmacy(ActionEvent e) {
        PharmacyController controller = SceneNavigator.switchTo(stageOf(e), "Pharmacy");
        controller.init(session);
    }

    @FXML
    public void switch_billing(ActionEvent e) {
        BillingController controller = SceneNavigator.switchTo(stageOf(e), "Billing");
        controller.init(session);
    }

    @FXML
    public void switch_reports(ActionEvent e) {
        ReportsController controller = SceneNavigator.switchTo(stageOf(e), "Reports");
        controller.init(session);
    }

    @FXML
    public void switch_users(ActionEvent e) {
        UsersController controller = SceneNavigator.switchTo(stageOf(e), "Users");
        controller.init(session);
    }

    @FXML
    public void switch_login(ActionEvent e) {
        session.logout();
        LoginController controller = SceneNavigator.switchTo(stageOf(e), "Login");
        controller.init(session);
    }
}