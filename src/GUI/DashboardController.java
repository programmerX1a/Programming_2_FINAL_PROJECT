/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package GUI;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.*;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import modules.Session;

/**
 * FXML Controller class
 *
 * @author PC
 */
public class DashboardController implements Initializable {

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
        
       
    }    
    
}
