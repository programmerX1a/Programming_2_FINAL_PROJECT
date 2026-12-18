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

public class PharmacyController implements Initializable {

    // ───────────── sidebar ─────────────
    @FXML private Button overview, patients, doctors, appointments, patients_queue,
                         consultations, pharmacy, billing, reports, users, logout;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── storage tab ─────────────
    @FXML private TableView<Medicine> medicines_list;
    @FXML private TableColumn<Medicine, String> med_id_col;
    @FXML private TableColumn<Medicine, String> med_name_col;
    @FXML private TableColumn<Medicine, String> med_price_col;
    @FXML private TableColumn<Medicine, String> med_quantity_col;
    @FXML private TextField med_id, med_name, med_price, med_quantity, med_search;

    // ───────────── prescriptions tab ─────────────
    @FXML private TableView<Prescription> prescriptions_list;
    @FXML private TableColumn<Prescription, String> rx_id_col;
    @FXML private TableColumn<Prescription, String> rx_patient_col;
    @FXML private TableColumn<Prescription, String> rx_doctor_col;
    @FXML private TableColumn<Prescription, String> rx_date_col;
    @FXML private TableColumn<Prescription, String> rx_status_col;

    @FXML private TableView<PrescriptionItem> items_list;
    @FXML private TableColumn<PrescriptionItem, String> item_medicine_col;
    @FXML private TableColumn<PrescriptionItem, String> item_quantity_col;
    @FXML private TableColumn<PrescriptionItem, String> item_dispensed_col;
    @FXML private TableColumn<PrescriptionItem, String> item_stock_col;
    @FXML private TableColumn<PrescriptionItem, String> item_instructions_col;

    @FXML private Label error;

    private final ObservableList<Medicine> medicines_array = FXCollections.observableArrayList();
    private Session session;
    private PharmacyService pharmacyService;

    // ═════════════ setup ═════════════

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());

        try {
            // prescriptions point to appointments, which need patients and doctors
            PatientService patientService = new PatientServiceProxy(new PatientServiceImplementation(), session);
            DoctorService doctorService = new DoctorProxyService(new DoctorImplementationService(), session);
            AppointmentService appointmentService =
                    new AppointmentServiceImplementation(patientService.getAll(), doctorService.getAllDoctors());

            pharmacyService = new PharmacyServiceProxy(
                    new PharmacyServiceImplementation(appointmentService.getAll()), session);

            medicines_array.setAll(pharmacyService.getMedicines());
            prescriptions_list.getItems().setAll(pharmacyService.getPrescriptions());
        } catch (IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // storage table
        med_id_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getID())));
        med_name_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        med_price_col.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getUnitPrice())));
        med_quantity_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));
        medicines_list.setItems(medicines_array);
        medicines_list.setPlaceholder(new Label("No medicines in storage"));

        medicines_list.getSelectionModel().selectedItemProperty().addListener((obs, old, m) -> {
            if (m != null) {
                med_id.setText(String.valueOf(m.getID()));
                med_name.setText(m.getName());
                med_price.setText(String.valueOf(m.getUnitPrice()));
                med_quantity.setText(String.valueOf(m.getQuantity()));
            }
        });

        // live search
        med_search.textProperty().addListener((obs, old, text) -> {
            if (pharmacyService == null) return;
            if (text.isBlank()) medicines_list.setItems(medicines_array);
            else medicines_list.setItems(FXCollections.observableArrayList(pharmacyService.searchMedicines(text)));
        });

        // prescriptions table
        rx_id_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getID())));
        rx_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getPatient().getName()));
        rx_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getDoctor().getName()));
        rx_date_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getDate().toString()));
        rx_status_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        prescriptions_list.setPlaceholder(new Label("No prescriptions yet"));

        // items of the selected prescription
        item_medicine_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedicine().getName()));
        item_quantity_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));
        item_dispensed_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDispensed())));
        item_stock_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getMedicine().getQuantity())));
        item_instructions_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInstructions()));
        items_list.setPlaceholder(new Label("Select a prescription"));

        prescriptions_list.getSelectionModel().selectedItemProperty().addListener((obs, old, p) -> {
            if (p != null) items_list.getItems().setAll(p.getItems());
            else items_list.getItems().clear();
        });
    }

    // ═════════════ storage actions ═════════════

    @FXML
    private void addMedicine() {
        try {
            Medicine m = pharmacyService.addMedicine(readId(), med_name.getText(), readPrice(), readQuantity());
            medicines_array.add(m);
            clearMedicineForm();
            error.setText(m.getName() + " added with ID " + m.getID());
        } catch (NumberFormatException exc) {
            error.setText("ID, price and quantity must be numbers");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void updateMedicine() {
        try {
            Medicine m = medicines_list.getSelectionModel().getSelectedItem();
            pharmacyService.updateMedicine(m, readId(), med_name.getText(), readPrice(), readQuantity());
            medicines_list.refresh();
            items_list.refresh();
            error.setText(m.getName() + " updated (ID " + m.getID() + ")");
        } catch (NumberFormatException exc) {
            error.setText("ID, price and quantity must be numbers");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void removeMedicine() {
        try {
            Medicine m = medicines_list.getSelectionModel().getSelectedItem();
            if (m == null) throw new IllegalArgumentException("Select a medicine first");

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Remove " + m.getName() + " from storage?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            pharmacyService.removeMedicine(m);         // blocked if a pending prescription needs it
            medicines_array.remove(m);
            clearMedicineForm();
            error.setText("Medicine removed");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ prescription actions ═════════════

    @FXML
    private void dispense() {
        try {
            Prescription p = prescriptions_list.getSelectionModel().getSelectedItem();
            String summary = pharmacyService.dispense(p);   // takes stock from the medicine list
            prescriptions_list.refresh();
            items_list.refresh();
            medicines_list.refresh();
            error.setText(summary);
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void reject() {
        try {
            Prescription p = prescriptions_list.getSelectionModel().getSelectedItem();
            if (p == null) throw new IllegalArgumentException("Select a prescription first");

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Reject prescription " + p.getID() + "?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            pharmacyService.reject(p);
            prescriptions_list.refresh();
            error.setText("Prescription " + p.getID() + " rejected");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ helpers ═════════════

    private double readPrice() {
        if (med_price.getText().isBlank()) throw new IllegalArgumentException("Price is required");
        return Double.parseDouble(med_price.getText().trim());
    }

    private int readQuantity() {
        if (med_quantity.getText().isBlank()) throw new IllegalArgumentException("Quantity is required");
        return Integer.parseInt(med_quantity.getText().trim());
    }
    private Integer readId() {
    String text = med_id.getText().trim();
    return text.isEmpty() ? null : Integer.parseInt(text);   // empty → null → auto ID
    }

    private void clearMedicineForm() {
        med_id.clear(); med_name.clear(); med_price.clear(); med_quantity.clear();
        medicines_list.getSelectionModel().clearSelection();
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