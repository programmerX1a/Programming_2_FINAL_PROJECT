/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package GUI;

import exception.LoginAuthenticationException;
import java.io.FileNotFoundException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modules.Session;
import modules.User;
import programming_2_final_project.SceneNavigator;

/**
 * FXML Controller class
 *
 * @author PC
 */
public class LoginController implements Initializable {

    /**
     * Initializes the controller class.
     */
    @FXML private TextField name;
    @FXML private TextField password;
    @FXML private Label error;
    private Session session;
    public void init(Session session){
        this.session=session;
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
       
       
    }
    public void submit(ActionEvent e){
         String username=name.getText();
        String pass=password.getText();
        try {
            User user=LoginAuthenticator.authenticate(username,pass);
            error.setText("");
         
            DashboardController controller=SceneNavigator.switchTo(  (Stage)(((Node)e.getSource()).getScene().getWindow()) ,"Dashboard");
            session.login(user);
            
            controller.init(session);
            
        } catch (FileNotFoundException | LoginAuthenticationException ex) {
            error.setText(ex.getMessage());
        }
        
    }
    
    
}
