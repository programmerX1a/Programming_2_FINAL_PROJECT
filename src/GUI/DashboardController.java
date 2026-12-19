package GUI;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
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

// Read-only overview: every table is filled from the services, nothing can be edited here
public class DashboardController implements Initializable {

    // ───────────── sidebar ─────────────
    @FXML private Button overview, patients, doctors, appointments, patients_queue,
                         consultations, pharmacy, billing, reports, users, logout;
    @FXML private Label user_display;
    @FXML private Label role_display;

    // ───────────── patients ─────────────
    @FXML private Label patients_title;
    @FXML private TableView<Patient> patients_table;
    @FXML private TableColumn<Patient, String> pat_id_col;
    @FXML private TableColumn<Patient, String> pat_name_col;
    @FXML private TableColumn<Patient, String> pat_age_col;
    @FXML private TableColumn<Patient, String> pat_phone_col;
    @FXML private TableColumn<Patient, String> pat_status_col;

    // ───────────── appointments ─────────────
    @FXML private Label appointments_title;
    @FXML private TableView<Appointment> appointments_table;
    @FXML private TableColumn<Appointment, String> app_id_col;
    @FXML private TableColumn<Appointment, String> app_patient_col;
    @FXML private TableColumn<Appointment, String> app_doctor_col;
    @FXML private TableColumn<Appointment, String> app_date_col;
    @FXML private TableColumn<Appointment, String> app_time_col;
    @FXML private TableColumn<Appointment, String> app_status_col;

    // ───────────── queue ─────────────
    @FXML private Label queue_title;
    @FXML private TableView<QueueEntry> queue_table;
    @FXML private TableColumn<QueueEntry, String> q_token_col;
    @FXML private TableColumn<QueueEntry, String> q_patient_col;
    @FXML private TableColumn<QueueEntry, String> q_priority_col;
    @FXML private TableColumn<QueueEntry, String> q_state_col;

    // ───────────── completed consultations ─────────────
    @FXML private Label consultations_title;
    @FXML private TableView<Appointment> consultations_table;
    @FXML private TableColumn<Appointment, String> con_patient_col;
    @FXML private TableColumn<Appointment, String> con_doctor_col;
    @FXML private TableColumn<Appointment, String> con_date_col;
    @FXML private TableColumn<Appointment, String> con_rx_col;

    // ───────────── medications ─────────────
    @FXML private Label medicines_title;
    @FXML private TableView<Medicine> medicines_table;
    @FXML private TableColumn<Medicine, String> med_id_col;
    @FXML private TableColumn<Medicine, String> med_name_col;
    @FXML private TableColumn<Medicine, String> med_price_col;
    @FXML private TableColumn<Medicine, String> med_stock_col;

    @FXML private Label error;

    private Session session;
    private ArrayList<Prescription> prescriptions = new ArrayList<>();   // used by the consultations table

    // ═════════════ setup ═════════════

    public void init(Session session) {
        this.session = session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());

        // filled one after another, so if a later file fails the earlier tables still show
        try {
            PatientService patientService = new PatientServiceProxy(new PatientServiceImplementation(), session);
            patients_table.getItems().setAll(patientService.getAll());
            patients_title.setText("Patients (" + patients_table.getItems().size() + ")");

            DoctorService doctorService = new DoctorProxyService(new DoctorImplementationService(), session);
            AppointmentService appointmentService =
                    new AppointmentServiceImplementation(patientService.getAll(), doctorService.getAllDoctors());

            // all appointments, by date then time
            ArrayList<Appointment> all = new ArrayList<>(appointmentService.getAll());
            all.sort(Comparator.comparing(Appointment::getDate).thenComparing(Appointment::getTime));
            appointments_table.getItems().setAll(all);
            appointments_title.setText("Appointments (" + all.size() + ")");

            // today's queue: waiting patients in calling order, then the called ones
            QueueService queueService = new QueueServiceProxy(new QueueServiceImplementation(appointmentService), session);
            ArrayList<QueueEntry> queue = new ArrayList<>(queueService.getWaiting());
            queue.addAll(queueService.getCalled());
            queue_table.getItems().setAll(queue);
            queue_title.setText("Queue (" + queue.size() + ")");

            // medicines and prescriptions
            PharmacyService pharmacyService =
                    new PharmacyServiceProxy(new PharmacyServiceImplementation(appointmentService.getAll()), session);
            prescriptions = pharmacyService.getPrescriptions();
            medicines_table.getItems().setAll(pharmacyService.getMedicines());
            medicines_title.setText("Medications (" + medicines_table.getItems().size() + ")");

            // completed consultations = COMPLETED appointments, newest first
            ArrayList<Appointment> completed = new ArrayList<>();
            for (Appointment a : all) {
                if (a.getStatus() == AppointmentStatus.COMPLETED) completed.add(a);
            }
            completed.sort(Comparator.comparing(Appointment::getDate).reversed());
            consultations_table.getItems().setAll(completed);
            consultations_title.setText("Completed consultations (" + completed.size() + ")");

        } catch (IllegalStateException exc) {          // missing or broken data file
            error.setText(exc.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // patients
        pat_id_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getID())));
        pat_name_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        pat_age_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAge())));
        pat_phone_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        pat_status_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus() ? "Active" : "Inactive"));

        // appointments
        app_id_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getID())));
        app_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getName()));
        app_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctor().getName()));
        app_date_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().toString()));
        app_time_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTime().toString()));
        app_status_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));

        // queue
        q_token_col.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getToken()));
        q_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAppointment().getPatient().getName()));
        q_priority_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPriority().name()));
        q_state_col.setCellValueFactory(c -> new SimpleStringProperty(
                (c.getValue().isCalled() ? "Called" : "Waiting") + " since "
                + c.getValue().getCheckInTime().format(DateTimeFormatter.ofPattern("HH:mm"))));

        // completed consultations
        con_patient_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getName()));
        con_doctor_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctor().getName()));
        con_date_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().toString()));
        con_rx_col.setCellValueFactory(c -> new SimpleStringProperty(prescriptionOf(c.getValue())));

        // medications
        med_id_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getID())));
        med_name_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        med_price_col.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getUnitPrice())));
        med_stock_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));

        patients_table.setPlaceholder(new Label("No patients"));
        appointments_table.setPlaceholder(new Label("No appointments"));
        queue_table.setPlaceholder(new Label("Nobody in the queue today"));
        consultations_table.setPlaceholder(new Label("No completed consultations"));
        medicines_table.setPlaceholder(new Label("No medicines in storage"));
    }

    // ═════════════ helpers ═════════════

    // e.g. "3 medicines - DISPENSED", or "None" if the doctor prescribed nothing
    private String prescriptionOf(Appointment a) {
        for (Prescription p : prescriptions) {
            if (p.getAppointment().getID() == a.getID())
                return p.getItems().size() + " medicine(s) - " + p.getStatus();
        }
        return "None";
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
