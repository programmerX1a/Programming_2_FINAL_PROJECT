/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package GUI;

import FileUtil.PatientAdapter;
import FileUtil.PatientWriteAdapter;
import FileUtil.ReaderAdapter;
import FileUtil.WriterAdapter;
import exception.UnauthorizedAccessException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modules.Patient;
import modules.PatientBuilder;
import modules.Permissions;
import modules.Session;
import programming_2_final_project.SceneNavigator;

/**
 * FXML Controller class
 *
 * @author PC
 */
public class PatientsController implements Initializable {

    /**
     * Initializes the controller class.
     */
    @FXML private Button patients;
    @FXML private Button appointments;
    @FXML private Button patients_queue;
    @FXML private Button consultations;
    @FXML private Button pharmacy;
    @FXML private Button billing;
    @FXML private Button reports;
    @FXML private Button users;
    @FXML private Button doctors;
    @FXML private Button overview;
    
    @FXML private TableView<Patient> patients_list;
    @FXML private TableColumn<Patient, String> patient_id_col;
    @FXML private TableColumn<Patient, String> patient_name_col;
    @FXML private TableColumn<Patient, String> phone_col;
    @FXML private TableColumn<Patient, String> age_col;
    @FXML private TableColumn<Patient, String> status_col;
    @FXML private TableColumn<Patient, String> emergency_contact_col;     
    @FXML private TableColumn<Patient, String> address_col;
    
    
    @FXML private TextField id;
    @FXML private TextField name;
    @FXML private TextField phone;
    @FXML private TextField address;
    @FXML private TextField emergency_contact;
    @FXML private TextField age;
    @FXML private TextField search_bar;
    @FXML private Label error;


    

    // user box at the bottom
    @FXML private Label user_display;
    @FXML private Label role_display;
    private ObservableList<Patient> patients_array=FXCollections.observableArrayList(); 
    private Session session;
    public void init(Session session){
        this.session=session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());
        
        
        
        
    }
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        patient_id_col.setCellValueFactory(c -> new SimpleStringProperty(Integer.toString(c.getValue().getID())));
        patient_name_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        phone_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        age_col.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(Integer.toString(c.getValue().getAge()))));
        emergency_contact_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmergencyContact()));
        address_col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAddress()));
        status_col.setCellValueFactory(c -> new SimpleStringProperty(Boolean.toString(c.getValue().getStatus())));   // placeholder for now 
        patients_list.setItems(patients_array);
        ReaderAdapter readAdapter=new PatientAdapter();
        ArrayList<Patient> patientz=readAdapter.getEntities("patients.txt");
        patients_array.addAll(patientz);
        
        patients_list.getSelectionModel().selectedItemProperty().addListener((obs, old, p) -> {
            if (p!= null){
                id.setText(Integer.toString(p.getID()));
                name.setText(p.getName());
                phone.setText(p.getPhone());
                address.setText(p.getAddress());
                emergency_contact.setText(p.getEmergencyContact());
                age.setText(Integer.toString((p.getAge())));
            }
        });
        
        
        
    }
    public void switch_overview(ActionEvent e){
        DashboardController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Dashboard");
        controller.init(session);
        
    }
    public void switch_patientsQueue(ActionEvent e){
        PatientsQueueController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "PatientsQueue");
        controller.init(session);
        
    }
    public void switch_doctors(ActionEvent e){
        DoctorsController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Doctors");
        controller.init(session);
        
    }
    public void switch_appointments(ActionEvent e){
        AppointmentsController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Appointments");
        controller.init(session);
        
    }
    public void switch_billing(ActionEvent e){
        BillingController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Billing");
        controller.init(session);
        
    }
    public void switch_consultations(ActionEvent e){
        ConsultationsController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Consultations");
        controller.init(session);
        
    }
    public void switch_users(ActionEvent e){
        UsersController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Users");
        controller.init(session);
        
    }
    public void switch_reports(ActionEvent e){
        ReportsController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Reports");
        controller.init(session);
        
    }
    public void switch_pharmacy(ActionEvent e){
        PharmacyController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Pharmacy");
        controller.init(session);
        
    }
    public void switch_patients(ActionEvent e){
        PatientsController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Patients");
        controller.init(session);
        
    }
    public void switch_login(ActionEvent e){
        LoginController controller=SceneNavigator.switchTo((Stage) ((Node)e.getSource()).getScene().getWindow(), "Login");
        session.logout();
        controller.init(session);
        
    }
    public void add(ActionEvent e){
        try{
            session.can(Permissions.REGISTER_PATIENTS);
            Integer id_,age_;
            if(id.getText().isBlank())id_=null;
            else id_=Integer.parseInt(id.getText());
            
            if(age.getText().isBlank())age_=null;
            else age_=Integer.parseInt(age.getText());
            
            for(Patient pi:patients_array){
                if(id_!=null&&pi.getID()==id_)
                    throw new IllegalArgumentException("Duplicate IDs");
            }
            if(name.getText().isBlank()){
                throw new IllegalArgumentException("Name Cannot be empty");
            }
            if( age_!=null&&(age_<12 || age_>100)){
                throw new IllegalArgumentException("Invalid Age");
                
            }
            Patient p = new PatientBuilder()                       
                    .setID(id_)                     
                    .setName(name.getText())
                    .setStatus(true)
                    .setPhone(phone.getText())
                    .setAddress(address.getText())
                    .setEmergencyContact(emergency_contact.getText())
                    .setAge(age_).build();
            patients_array.add(p);
            WriterAdapter writeAdapter=new PatientWriteAdapter();
            writeAdapter.writeEntities(new ArrayList<>(patients_array), "patients.txt");
            error.setText("");
        }
        catch(NumberFormatException exc){
            error.setText("Number fields cannot contain alphabets");
        }
        catch(UnauthorizedAccessException | IllegalArgumentException exc){
            error.setText(exc.getMessage());
        }
        
        
        
        
    }
    public void remove(ActionEvent e){
        try{
            session.can(Permissions.UPDATE_PATIENTS);
            Patient p=patients_list.getSelectionModel().getSelectedItem();
            int index=patients_array.indexOf(p);
            p.setActivity(false);
            patients_array.set(index,p);
            WriterAdapter writeAdapter=new PatientWriteAdapter();
            writeAdapter.writeEntities(new ArrayList<>(patients_array), "patients.txt");
            error.setText("");
            
            
            
            
            
            
        }
        catch(UnauthorizedAccessException exc){
            error.setText(exc.getMessage());
        }
        
        
    }
    public void search(ActionEvent e){
        try{
            
            String name_result=search_bar.getText();
            if(name_result.isEmpty()){
                patients_list.setItems(patients_array);
            }
            else{
                ObservableList<Patient> results=FXCollections.observableArrayList();
                for(Patient p:patients_array){
                    if(p.getName().equals(name_result)){
                        results.add(p);
                    }
                }
                patients_list.setItems(results);
                error.setText("");
                
            }
        }
        catch(UnauthorizedAccessException  exc){
            error.setText(exc.getMessage());
        }
        
        
    }
    public void update(ActionEvent e){
        try{
            session.can(Permissions.UPDATE_PATIENTS);
            Integer id_,age_;
            if(id.getText().isBlank())id_=null;
            else id_=Integer.parseInt(id.getText());
            
            if(age.getText().isBlank())age_=null;
            else age_=Integer.parseInt(age.getText());
            
            Patient p=patients_list.getSelectionModel().getSelectedItem();
            for(Patient pi:patients_array){
                if(id_!=null&&pi.getID()==id_ && pi!=p)
                    throw new IllegalArgumentException("Duplicate IDs");
            }
            if(name.getText().isBlank()){
                throw new IllegalArgumentException("Name Cannot be empty");
            }
            if(age_!=null&&age_<12 || age_>100){
                throw new IllegalArgumentException("Invalid Age");
                
            }
            if(!p.getStatus()){
                throw new IllegalArgumentException("User is deactivated and cannot be updated");
            }
            
            int index=patients_array.indexOf(p);
            p = new PatientBuilder()                       
                    .setID(id_)                     
                    .setName(name.getText())
                    .setStatus(true)
                    .setPhone(phone.getText())
                    .setAddress(address.getText())
                    .setEmergencyContact(emergency_contact.getText())
                    .setAge(age_).build();
            patients_array.set(index, p);
            WriterAdapter writeAdapter=new PatientWriteAdapter();
            writeAdapter.writeEntities(new ArrayList<>(patients_array), "patients.txt");
            error.setText("");
            
            
            
            
            
        }
        catch(NumberFormatException exc){
            error.setText("Number fields cannot contain alphabets");
        }
        catch(UnauthorizedAccessException | IllegalArgumentException | NullPointerException exc){
            error.setText(exc.getMessage());
        }
        
        
    }
    
}
