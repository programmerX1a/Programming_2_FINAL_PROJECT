/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMain.java to edit this template
 */
package programming_2_final_project;

import java.io.IOException;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 *
 * @author PC
 * @param <T>
 */
public class SceneNavigator<T> {
 
    public static <T> T switchTo(Stage stage, String fxmlName) {
        try {
            FXMLLoader loader= new FXMLLoader(SceneNavigator.class.getResource("/GUI/"+fxmlName+".fxml")); 
            Parent root=loader.load();
            stage.setScene(new Scene(root));
            stage.show();
            return loader.getController();
        } catch (IOException | NullPointerException e) {
            throw new IllegalStateException("Could not load screen: " + fxmlName, e);
        }
    }

   
    
}
