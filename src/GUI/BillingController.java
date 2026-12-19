package GUI;

import FileUtil.InvoiceReaderAdapter;
import FileUtil.InvoiceWriteAdapter;
import FileUtil.PatientAdapter;
import FileUtil.PaymentReaderAdapter;
import FileUtil.PaymentWriteAdapter;
import exception.BillingPersistenceException;
import exception.InvalidPaymentException;
import exception.UnauthorizedAccessException;
import java.math.BigDecimal;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modules.BillingOperations;
import modules.BillingService;
import modules.DiscountStrategy;
import modules.Invoice;
import modules.InvoiceItem;
import modules.InvoiceState;
import modules.Payment;
import modules.PaymentMethod;
import modules.Session;
import programming_2_final_project.SceneNavigator;

public class BillingController implements Initializable {

    // Sidebar
    @FXML private Button overview;
    @FXML private Button patients;
    @FXML private Button appointments;
    @FXML private Button patients_queue;
    @FXML private Button consultations;
    @FXML private Button pharmacy;
    @FXML private Button billing;
    @FXML private Button reports;
    @FXML private Button users;
    @FXML private Button doctors;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // Feedback & Summary Header
    @FXML private Label feedback_label;
    @FXML private Label total_revenue_label;
    @FXML private Label total_outstanding_label;
    @FXML private Label unpaid_count_label;

    // Invoices Table & Filter
    @FXML private TextField search_field;
    @FXML private ComboBox<String> state_filter;
    @FXML private TableView<Invoice> invoices_table;
    @FXML private TableColumn<Invoice, String> inv_id_col;
    @FXML private TableColumn<Invoice, String> inv_patient_col;
    @FXML private TableColumn<Invoice, String> inv_date_col;
    @FXML private TableColumn<Invoice, String> inv_total_col;
    @FXML private TableColumn<Invoice, String> inv_balance_col;
    @FXML private TableColumn<Invoice, String> inv_state_col;

    // Selected Invoice Details
    @FXML private Label selected_invoice_title;
    @FXML private Label selected_invoice_meta;
    @FXML private Label selected_state_badge;
    @FXML private TableView<InvoiceItem> items_table;
    @FXML private TableColumn<InvoiceItem, String> item_desc_col;
    @FXML private TableColumn<InvoiceItem, String> item_qty_col;
    @FXML private TableColumn<InvoiceItem, String> item_price_col;
    @FXML private TableColumn<InvoiceItem, String> item_amount_col;

    // Payment Summary & Form
    @FXML private Label subtotal_label;
    @FXML private Label discount_label;
    @FXML private Label total_label;
    @FXML private Label paid_label;
    @FXML private Label remaining_label;
    @FXML private TextField payment_amount_field;
    @FXML private ComboBox<String> payment_method_box;
    @FXML private TextField payment_ref_field;
    @FXML private ListView<String> payment_history_list;

    // New Invoice Controls
    @FXML private TextField new_patient_id_field;
    @FXML private ComboBox<InvoiceItem.Type> new_item_type_box;
    @FXML private TextField new_item_desc_field;
    @FXML private TextField new_item_qty_field;
    @FXML private TextField new_item_price_field;
    @FXML private ComboBox<String> discount_type_box;
    @FXML private TextField discount_value_field;
    @FXML private ListView<String> draft_items_list;

    private Session session;
    private BillingService billingService;
    private BillingOperations.Creator invoiceCreator;
    private BillingOperations.Payments paymentProcessor;
    private BillingOperations.Reporter billingReporter;

    private final ObservableList<Invoice> invoiceRows = FXCollections.observableArrayList();
    private final ObservableList<InvoiceItem> itemRows = FXCollections.observableArrayList();
    private final List<InvoiceItem> draftItems = new ArrayList<>();
    private final DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    @SuppressWarnings("unchecked")
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.billingService = new BillingService(
                new InvoiceReaderAdapter(),
                new InvoiceWriteAdapter(),
                new PaymentReaderAdapter(),
                new PaymentWriteAdapter(),
                new PatientAdapter()
        );
        this.invoiceCreator = billingService;
        this.paymentProcessor = billingService;
        this.billingReporter = billingService;

        configureTables();
        configureControls();

        try {
            billingService.loadAll();
            refreshInvoicesTable();
        } catch (BillingPersistenceException ex) {
            showError(ex.getMessage());
        }
    }

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());
        refreshSummaryCards();
    }

    private void configureTables() {
        inv_id_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInvoiceId()));
        inv_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatientName()));
        inv_date_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIssueDate().toString()));
        inv_total_col.setCellValueFactory(c -> new SimpleStringProperty("EGP " + c.getValue().getTotalAmount()));
        inv_balance_col.setCellValueFactory(c -> new SimpleStringProperty("EGP " + c.getValue().getRemainingBalance()));
        inv_state_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getState().getDisplayName()));
        invoices_table.setItems(invoiceRows);

        item_desc_col.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getType().name() + " - " + c.getValue().getDescription()));
        item_qty_col.setCellValueFactory(c -> new SimpleStringProperty(Integer.toString(c.getValue().getQuantity())));
        item_price_col.setCellValueFactory(c -> new SimpleStringProperty("EGP " + c.getValue().getUnitPrice()));
        item_amount_col.setCellValueFactory(c -> new SimpleStringProperty("EGP " + c.getValue().getLineTotal()));
        items_table.setItems(itemRows);

        invoices_table.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldInv, selected) -> showInvoiceDetails(selected));
    }

    private void configureControls() {
        state_filter.setItems(FXCollections.observableArrayList("ALL", "UNPAID", "PARTIALLY_PAID", "PAID"));
        state_filter.setValue("ALL");

        payment_method_box.setItems(FXCollections.observableArrayList("Cash", "Card", "Bank Transfer"));
        payment_method_box.setValue("Cash");

        new_item_type_box.setItems(FXCollections.observableArrayList(InvoiceItem.Type.values()));
        new_item_type_box.setValue(InvoiceItem.Type.CONSULTATION);

        discount_type_box.setItems(FXCollections.observableArrayList("None", "Percent", "Fixed"));
        discount_type_box.setValue("None");
    }

    @FXML
    public void handleFilter(ActionEvent e) {
        String filter = state_filter.getValue();
        String query = search_field.getText();
        List<Invoice> filtered;
        if (query != null && !query.isBlank()) {
            filtered = billingReporter.searchInvoices(query);
        } else if (filter == null || filter.equals("ALL")) {
            filtered = billingReporter.getAllInvoices();
        } else {
            filtered = billingReporter.getInvoicesByState(InvoiceState.valueOf(filter));
        }
        invoiceRows.setAll(filtered);
        clearError();
    }

    @FXML
    public void handleAddDraftItem(ActionEvent e) {
        try {
            InvoiceItem item = new InvoiceItem(
                    new_item_type_box.getValue(),
                    new_item_desc_field.getText(),
                    Integer.parseInt(new_item_qty_field.getText().trim()),
                    new BigDecimal(new_item_price_field.getText().trim())
            );
            draftItems.add(item);
            draft_items_list.getItems().add(
                    item.getType() + ": " + item.getDescription()
                    + " x" + item.getQuantity() + " = EGP " + item.getLineTotal());

            new_item_desc_field.clear();
            new_item_qty_field.clear();
            new_item_price_field.clear();
            showSuccess("Added item to draft.");
        } catch (NumberFormatException ex) {
            showError("Quantity must be an integer and price must be a valid number.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    public void handleGenerateInvoice(ActionEvent e) {
        try {
            int patientId = Integer.parseInt(new_patient_id_field.getText().trim());
            BigDecimal discVal = discount_value_field.getText().isBlank()
                    ? BigDecimal.ZERO
                    : new BigDecimal(discount_value_field.getText().trim());
            DiscountStrategy discount = DiscountStrategy.create(discount_type_box.getValue(), discVal);

            Invoice created = invoiceCreator.generateInvoice(session, patientId, draftItems, discount);
            draftItems.clear();
            draft_items_list.getItems().clear();
            new_patient_id_field.clear();
            discount_value_field.clear();
            discount_type_box.setValue("None");

            refreshInvoicesTable();
            invoices_table.getSelectionModel().select(created);
            refreshSummaryCards();
            showSuccess("Invoice " + created.getInvoiceId() + " generated.");
        } catch (NumberFormatException ex) {
            showError("Patient ID and discount value must be numeric.");
        } catch (UnauthorizedAccessException | IllegalArgumentException | BillingPersistenceException ex) {
            showError(ex.getMessage());
        }
    }

    @FXML
    public void handleProcessPayment(ActionEvent e) {
        Invoice selected = invoices_table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select an invoice first.");
            return;
        }
        try {
            BigDecimal amount = new BigDecimal(payment_amount_field.getText().trim());
            PaymentMethod method = PaymentMethod.create(payment_method_box.getValue());
            Payment payment = paymentProcessor.recordPayment(
                    session, selected.getInvoiceId(), amount, method, payment_ref_field.getText());

            payment_amount_field.clear();
            payment_ref_field.clear();
            invoices_table.refresh();
            showInvoiceDetails(selected);
            refreshSummaryCards();
            showSuccess("Recorded " + payment.getPaymentId() + " (EGP " + payment.getAmount() + ").");
        } catch (NumberFormatException ex) {
            showError("Payment amount must be a valid number.");
        } catch (UnauthorizedAccessException | InvalidPaymentException
                 | IllegalArgumentException | BillingPersistenceException ex) {
            showError(ex.getMessage());
        }
    }

    private void showInvoiceDetails(Invoice inv) {
        if (inv == null) {
            selected_invoice_title.setText("No Invoice Selected");
            selected_invoice_meta.setText("");
            selected_state_badge.setText("-");
            itemRows.clear();
            payment_history_list.getItems().clear();
            subtotal_label.setText("EGP 0.00");
            discount_label.setText("EGP 0.00");
            total_label.setText("EGP 0.00");
            paid_label.setText("EGP 0.00");
            remaining_label.setText("EGP 0.00");
            return;
        }

        selected_invoice_title.setText("Invoice " + inv.getInvoiceId());
        selected_invoice_meta.setText("Patient: " + inv.getPatientName()
                + " • ID: " + inv.getPatientId() + " • " + inv.getIssueDate());
        selected_state_badge.setText(inv.getState().getDisplayName());
        styleStateBadge(inv.getState());

        itemRows.setAll(inv.getItems());
        subtotal_label.setText("EGP " + inv.getSubtotal());
        discount_label.setText("EGP " + inv.getDiscountAmount() + " (" + inv.getDiscountStrategy().getLabel() + ")");
        total_label.setText("EGP " + inv.getTotalAmount());
        paid_label.setText("EGP " + inv.getPaidAmount());
        remaining_label.setText("EGP " + inv.getRemainingBalance());

        ObservableList<String> historyItems = FXCollections.observableArrayList();
        for (Payment p : paymentProcessor.getPaymentHistory(inv.getInvoiceId())) {
            historyItems.add(p.getPaidAt().format(dtFmt)
                    + " • EGP " + p.getAmount()
                    + " • " + p.getMethodName()
                    + " • " + p.getReference());
        }
        payment_history_list.setItems(historyItems);
    }

    private void styleStateBadge(InvoiceState state) {
        String bg = switch (state) {
            case PAID -> "#dcfce7";
            case PARTIALLY_PAID -> "#fef3c7";
            case UNPAID -> "#fee2e2";
        };
        String fg = switch (state) {
            case PAID -> "#166534";
            case PARTIALLY_PAID -> "#92400e";
            case UNPAID -> "#991b1b";
        };
        selected_state_badge.setStyle(
                "-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                + "; -fx-padding: 4 10 4 10; -fx-background-radius: 12; -fx-font-weight: bold;");
    }

    private void refreshInvoicesTable() {
        invoiceRows.setAll(billingReporter.getAllInvoices());
    }

    private void refreshSummaryCards() {
        if (session == null) {
            return;
        }
        try {
            Invoice.Summary summary = billingReporter.getSummary(session);
            total_revenue_label.setText("EGP " + summary.totalRevenue());
            total_outstanding_label.setText("EGP " + summary.totalOutstanding());
            unpaid_count_label.setText(Integer.toString(summary.unpaidCount() + summary.partiallyPaidCount()));
        } catch (UnauthorizedAccessException ex) {
            total_revenue_label.setText("Restricted");
            total_outstanding_label.setText("Restricted");
            unpaid_count_label.setText("-");
        }
    }

    private void showError(String msg) {
        feedback_label.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        feedback_label.setText(msg);
    }

    private void showSuccess(String msg) {
        feedback_label.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        feedback_label.setText(msg);
    }

    private void clearError() {
        feedback_label.setText("");
    }

    public void switch_overview(ActionEvent e) {
        DashboardController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Dashboard");
        c.init(session);
    }

    public void switch_patientsQueue(ActionEvent e) {
        PatientsQueueController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "PatientsQueue");
        c.init(session);
    }

    public void switch_doctors(ActionEvent e) {
        DoctorsController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Doctors");
        c.init(session);
    }

    public void switch_appointments(ActionEvent e) {
        AppointmentsController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Appointments");
        c.init(session);
    }

    public void switch_billing(ActionEvent e) {
        BillingController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Billing");
        c.init(session);
    }

    public void switch_consultations(ActionEvent e) {
        ConsultationsController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Consultations");
        c.init(session);
    }

    public void switch_users(ActionEvent e) {
        UsersController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Users");
        c.init(session);
    }

    public void switch_reports(ActionEvent e) {
        ReportsController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Reports");
        c.init(session);
    }

    public void switch_pharmacy(ActionEvent e) {
        PharmacyController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Pharmacy");
        c.init(session);
    }

    public void switch_patients(ActionEvent e) {
        PatientsController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Patients");
        c.init(session);
    }

    public void switch_login(ActionEvent e) {
        LoginController c = SceneNavigator.switchTo((Stage) ((Node) e.getSource()).getScene().getWindow(), "Login");
        session.logout();
        c.init(session);
    }
}
