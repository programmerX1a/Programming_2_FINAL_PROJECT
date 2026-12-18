package GUI;

import exception.UnauthorizedAccessException;
import java.net.URL;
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

public class ConsultationsController implements Initializable {

    // ───────────── sidebar ─────────────
    @FXML private Button overview, patients, doctors, appointments, patients_queue,
                         consultations, pharmacy, billing, reports, users, logout;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── visit selection ─────────────
    @FXML private ComboBox<Patient> patient_box;
    @FXML private ComboBox<Doctor> doctor_box;
    @FXML private ListView<Appointment> appointment_list;

    // ───────────── prescription ─────────────
    @FXML private ComboBox<Medicine> medicine_box;
    @FXML private TextField quantity_field;
    @FXML private TextField instructions_field;
    @FXML private Button add_item_btn, remove_item_btn, complete_btn;
    @FXML private TableView<PrescriptionItem> items_table;
    @FXML private TableColumn<PrescriptionItem, String> item_medicine_col;
    @FXML private TableColumn<PrescriptionItem, String> item_quantity_col;
    @FXML private TableColumn<PrescriptionItem, String> item_instructions_col;

    @FXML private Label error;

    private final ObservableList<PrescriptionItem> items = FXCollections.observableArrayList();
    private Session session;
    private ConsultationService consultationService;
    private ConsultationMediator mediator;

    // ═════════════ setup ═════════════

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());

        try {
            PatientService patientService = new PatientServiceProxy(new PatientServiceImplementation(), session);
            DoctorService doctorService = new DoctorProxyService(new DoctorImplementationService(), session);
            AppointmentService appointmentService =
                    new AppointmentServiceImplementation(patientService.getAll(), doctorService.getAllDoctors());

            consultationService = new ConsultationServiceProxy(
                    new ConsultationServiceImplementation(appointmentService), session);
        } catch (IllegalStateException exc) {
            error.setText(exc.getMessage());
            return;
        }

        mediator = new ConsultationFormMediator(patient_box, doctor_box, appointment_list,
                medicine_box, quantity_field, instructions_field,
                add_item_btn, remove_item_btn, complete_btn, items, consultationService);

        // components only report changes; the mediator decides what reacts
        patient_box.valueProperty().addListener((o, a, b) -> mediator.patientChanged());
        doctor_box.valueProperty().addListener((o, a, b) -> mediator.doctorChanged());
        appointment_list.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mediator.appointmentChanged());
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showAs(patient_box, p -> p.getID() + " - " + p.getName());
        showAs(doctor_box, d -> d.getName() + " (" + d.getDepartment().getName() + ")");
        showAs(medicine_box, m -> m.getName() + " (" + m.getQuantity() + " in stock)");

        appointment_list.setCellFactory(lv -> new ListCell<Appointment>() {
            @Override
            protected void updateItem(Appointment a, boolean empty) {
                super.updateItem(a, empty);
                setText(empty || a == null ? null
                        : "#" + a.getID() + "  " + a.getDate() + " " + a.getTime());
            }
        });
        appointment_list.setPlaceholder(new Label("Choose a patient and doctor"));

        item_medicine_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedicine().getName()));
        item_quantity_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));
        item_instructions_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInstructions()));
        items_table.setItems(items);
        items_table.setPlaceholder(new Label("No medicines added"));
    }

    // ═════════════ actions ═════════════

    @FXML
    private void addItem() {
        try {
            Medicine m = medicine_box.getValue();
            if (m == null) throw new IllegalArgumentException("Choose a medicine");
            if (quantity_field.getText().isBlank()) throw new IllegalArgumentException("Quantity is required");
            int qty = Integer.parseInt(quantity_field.getText().trim());
            if (instructions_field.getText().isBlank()) throw new IllegalArgumentException("Instructions are required");
            if (instructions_field.getText().contains(","))
                throw new IllegalArgumentException("Instructions cannot contain commas");
            for (PrescriptionItem i : items)
                if (i.getMedicine() == m) throw new IllegalArgumentException(m.getName() + " is already in the prescription");

            items.add(new PrescriptionItem(m, qty, 0, instructions_field.getText().trim()));   // validates qty > 0
            medicine_box.setValue(null);
            quantity_field.clear();
            instructions_field.clear();
            mediator.itemsChanged();
            error.setText("");
        } catch (NumberFormatException exc) {
            error.setText("Quantity must be a whole number");
        } catch (IllegalArgumentException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void removeItem() {
        PrescriptionItem selected = items_table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            error.setText("Select an item to remove");
            return;
        }
        items.remove(selected);
        mediator.itemsChanged();
        error.setText("");
    }

    @FXML
    private void complete() {
        try {
            Appointment a = appointment_list.getSelectionModel().getSelectedItem();
            String who = a == null ? "" : a.getPatient().getName();

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    items.isEmpty() ? "Complete the consultation for " + who + " without a prescription?"
                                    : "Create the prescription and complete the consultation for " + who + "?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            Prescription p = consultationService.complete(a, items);
            mediator.reset();                       // completed visits disappear from the lists
            error.setText(p == null ? "Consultation completed"
                    : "Consultation completed. Prescription #" + p.getID() + " sent to the pharmacy");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ helpers ═════════════

    private <T> void showAs(ComboBox<T> box, Function<T, String> text) {
        box.setConverter(new StringConverter<T>() {
            @Override public String toString(T item) { return item == null ? "" : text.apply(item); }
            @Override public T fromString(String s)  { return null; }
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