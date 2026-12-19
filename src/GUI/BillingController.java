package GUI;

import exception.UnauthorizedAccessException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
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
import javafx.util.StringConverter;
import modules.*;
import programming_2_final_project.SceneNavigator;

public class BillingController implements Initializable {

    // ───────────── sidebar ─────────────
    @FXML private Button overview, patients, doctors, appointments, patients_queue,
                         consultations, pharmacy, billing, reports, users, logout;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── selection ─────────────
    @FXML private ComboBox<Patient> patient_box;
    @FXML private ListView<Appointment> appointment_list;

    // ───────────── charges ─────────────
    @FXML private TableView<BillItem> charges_table;
    @FXML private TableColumn<BillItem, String> ch_type_col;
    @FXML private TableColumn<BillItem, String> ch_desc_col;
    @FXML private TableColumn<BillItem, String> ch_total_col;
    @FXML private TextField extra_desc;
    @FXML private TextField extra_qty;
    @FXML private TextField extra_price;
    @FXML private Button add_extra_btn;
    @FXML private Button remove_extra_btn;
    @FXML private TextField discount_field;
    @FXML private TextField tax_field;
    @FXML private Label total_label;
    @FXML private Button generate_btn;
    @FXML private TextArea summary_area;

    // ───────────── invoices ─────────────
    @FXML private TableView<Invoice> invoices_table;
    @FXML private TableColumn<Invoice, String> inv_id_col;
    @FXML private TableColumn<Invoice, String> inv_patient_col;
    @FXML private TableColumn<Invoice, String> inv_doctor_col;
    @FXML private TableColumn<Invoice, String> inv_date_col;
    @FXML private TableColumn<Invoice, String> inv_subtotal_col;
    @FXML private TableColumn<Invoice, String> inv_total_col;
    @FXML private TableColumn<Invoice, String> inv_balance_col;
    @FXML private TableColumn<Invoice, String> inv_status_col;

    // ───────────── payment ─────────────
    @FXML private TextField payment_field;

    @FXML private Label error;

    private final ObservableList<BillItem> charges = FXCollections.observableArrayList();
    private final ArrayList<AdditionalCharge> extras = new ArrayList<>();
    private Session session;
    private BillingService billingService;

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

            billingService = new BillingServiceProxy(new BillingServiceImplementation(appointmentService), session);

            patient_box.getItems().setAll(billingService.getPatientsWithCompleted());
            // the table shows the SAME Invoice objects the service keeps, so payments appear right away
            invoices_table.getItems().setAll(billingService.getInvoices());
        } catch (IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // patient dropdown text
        patient_box.setConverter(new StringConverter<Patient>() {
            @Override
            public String toString(Patient p) {
                return p == null ? "" : p.getID() + " - " + p.getName();
            }

            @Override
            public Patient fromString(String s) {
                return null;
            }
        });

        // appointment list text
        appointment_list.setCellFactory(lv -> new ListCell<Appointment>() {
            @Override
            protected void updateItem(Appointment a, boolean empty) {
                super.updateItem(a, empty);
                if (empty || a == null) {
                    setText(null);
                    return;
                }
                boolean invoiced = billingService != null && billingService.hasInvoice(a);
                setText("#" + a.getID() + "  " + a.getDate() + "  " + a.getDoctor().getName()
                        + (invoiced ? "  (invoiced)" : ""));
            }
        });
        appointment_list.setPlaceholder(new Label("Choose a patient"));

        // charges table
        ch_type_col.setCellValueFactory(c -> new SimpleStringProperty(typeOf(c.getValue())));
        ch_desc_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().describe()));
        ch_total_col.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getTotal())));
        charges_table.setItems(charges);
        charges_table.setPlaceholder(new Label("Choose a completed appointment"));

        // invoices table
        inv_id_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getID())));
        inv_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getPatient().getName()));
        inv_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getDoctor().getName()));
        inv_date_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().toString()));
        inv_subtotal_col.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getTotal())));
        inv_total_col.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getFinalTotal())));
        inv_balance_col.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getBalance())));
        inv_status_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        invoices_table.setPlaceholder(new Label("No invoices yet"));

        // step 1: patient → their completed appointments
        patient_box.valueProperty().addListener((o, old, p) -> {
            if (billingService == null) return;
            appointment_list.getItems().setAll(billingService.getCompletedAppointments(p));
        });

        // step 2: appointment → its charges
        appointment_list.getSelectionModel().selectedItemProperty().addListener((o, old, a) -> loadCharges(a));

        // recalculate the preview when discount or tax changes
        discount_field.textProperty().addListener((o, old, v) -> updatePreview());
        tax_field.textProperty().addListener((o, old, v) -> updatePreview());

        // selecting a saved invoice shows its full breakdown and payment state
        invoices_table.getSelectionModel().selectedItemProperty().addListener((o, old, inv) -> showInvoice(inv));

        setFormDisabled(true);
    }

    // ═════════════ actions ═════════════

    @FXML
    private void addExtra() {
        try {
            if (extra_qty.getText().isBlank() || extra_price.getText().isBlank())
                throw new IllegalArgumentException("Quantity and price are required");

            AdditionalCharge c = new AdditionalCharge(
                    extra_desc.getText(),
                    Integer.parseInt(extra_qty.getText().trim()),
                    Double.parseDouble(extra_price.getText().trim()));

            extras.add(c);
            charges.add(c);
            extra_desc.clear();
            extra_qty.clear();
            extra_price.clear();
            updatePreview();
            error.setText("");
        } catch (NumberFormatException exc) {
            error.setText("Quantity and price must be numbers");
        } catch (IllegalArgumentException exc) {
            error.setText(exc.getMessage());
        }
    }

    @FXML
    private void removeExtra() {
        BillItem selected = charges_table.getSelectionModel().getSelectedItem();
        if (!(selected instanceof AdditionalCharge)) {
            error.setText("Select an additional service to remove");
            return;
        }
        extras.remove(selected);
        charges.remove(selected);
        updatePreview();
        error.setText("");
    }

    @FXML
    private void generateInvoice() {
        try {
            Appointment a = appointment_list.getSelectionModel().getSelectedItem();
            if (a == null) throw new IllegalArgumentException("Select a completed appointment");
            double discount = readPercent(discount_field, "Discount");
            double tax = readPercent(tax_field, "Tax");

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Generate the invoice for appointment #" + a.getID() + "?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

            Invoice inv = billingService.createInvoice(a, extras, discount, tax);

            appointment_list.getSelectionModel().clearSelection();   // clears the form
            appointment_list.refresh();                              // shows "(invoiced)"
            invoices_table.getItems().add(inv);
            invoices_table.getSelectionModel().select(inv);          // shows its breakdown, ready to pay
            error.setText(String.format("Invoice #%d generated: %.2f", inv.getID(), inv.getFinalTotal()));
        } catch (NumberFormatException exc) {
            error.setText("Discount and tax must be numbers");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // cash payment: the cashier enters what the client handed over
    @FXML
    private void payInvoice() {
        try {
            Invoice inv = invoices_table.getSelectionModel().getSelectedItem();
            if (inv == null) throw new IllegalArgumentException("Select an invoice in the table first");
            if (payment_field.getText().isBlank()) throw new IllegalArgumentException("Enter the amount paid");

            double cash = Double.parseDouble(payment_field.getText().trim());
            double taken = billingService.pay(inv, cash);    // rejects <= 0 and PAID, takes only what is owed
            double change = cash - taken;

            payment_field.clear();
            invoices_table.refresh();                        // updates Balance and Status
            showInvoice(inv);

            if (inv.getStatus() == InvoiceStatus.PAID)
                error.setText(String.format("Paid %.2f. Invoice settled. Change: %.2f", taken, change));
            else
                error.setText(String.format("Paid %.2f. Remaining balance: %.2f", taken, inv.getBalance()));

        } catch (NumberFormatException exc) {
            error.setText("Amount must be a number");
        } catch (UnauthorizedAccessException | IllegalArgumentException | IllegalStateException exc) {
            error.setText(exc.getMessage());
        }
    }

    // ═════════════ helpers ═════════════

    private void showInvoice(Invoice inv) {
        if (inv == null) return;
        summary_area.setText(inv.finalBill().describe()
                + String.format("%n%nTOTAL:   %.2f", inv.getFinalTotal())
                + String.format("%nPaid:    %.2f", inv.getPaidAmount())
                + String.format("%nBalance: %.2f", inv.getBalance())
                + "\nStatus:  " + inv.getStatus());
    }

    private void loadCharges(Appointment a) {
        charges.clear();
        extras.clear();

        if (a == null || billingService == null) {
            setFormDisabled(true);
            summary_area.clear();
            total_label.setText("Total: 0.00");
            return;
        }
        if (billingService.hasInvoice(a)) {
            setFormDisabled(true);
            summary_area.setText("This appointment is already invoiced.\n"
                    + "Select it in the Invoices table to see the details.");
            total_label.setText("Total: -");
            return;
        }

        charges.setAll(billingService.getAutomaticCharges(a));
        setFormDisabled(false);
        updatePreview();
    }

    // builds a temporary, unsaved invoice to preview the decorated total
    private void updatePreview() {
        Appointment a = appointment_list.getSelectionModel().getSelectedItem();
        if (a == null || charges.isEmpty()) return;
        try {
            Invoice preview = new Invoice(0, a, LocalDate.now(), charges,
                    readPercent(discount_field, "Discount"), readPercent(tax_field, "Tax"), 0);
            summary_area.setText(preview.finalBill().describe()
                    + String.format("%n%nTOTAL: %.2f", preview.getFinalTotal()));
            total_label.setText(String.format("Total: %.2f", preview.getFinalTotal()));
            error.setText("");
        } catch (NumberFormatException exc) {
            total_label.setText("Total: -");
        } catch (IllegalArgumentException exc) {
            total_label.setText("Total: -");
            error.setText(exc.getMessage());
        }
    }

    private double readPercent(TextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) return 0;
        double value = Double.parseDouble(text);
        if (value < 0 || value > 100)
            throw new IllegalArgumentException(name + " must be between 0 and 100");
        return value;
    }

    private String typeOf(BillItem item) {
        if (item instanceof ConsultationCharge) return "Consultation";
        if (item instanceof MedicationCharge)   return "Medication";
        if (item instanceof AdditionalCharge)   return "Additional";
        return "";
    }

    private void setFormDisabled(boolean off) {
        extra_desc.setDisable(off);
        extra_qty.setDisable(off);
        extra_price.setDisable(off);
        add_extra_btn.setDisable(off);
        remove_extra_btn.setDisable(off);
        discount_field.setDisable(off);
        tax_field.setDisable(off);
        generate_btn.setDisable(off);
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
