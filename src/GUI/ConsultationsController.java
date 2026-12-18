/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package GUI;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import modules.Session;
import programming_2_final_project.SceneNavigator;

/**
 * FXML Controller class
 *
 * @author PC
 */
public class ConsultationsController implements Initializable {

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

    // user box at the bottom
    @FXML private Label user_display;
    @FXML private Label role_display;

    private Session session;
    public void init(Session session){
        this.session=session;
        user_display.setText(session.getUser().getName());
        role_display.setText(session.getUser().getRole().getRole());
        
        
    }
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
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
    
    
}
