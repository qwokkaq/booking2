package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;

import java.io.IOException;

public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;

    private UserDAO userDAO = new UserDAO();
    private Stage primaryStage;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        
        if (username == null || username.trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Input Required");
            alert.setHeaderText(null);
            alert.setContentText("Please enter your username!");
            alert.showAndWait();
            return;
        }
        
        if (password == null || password.trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Input Required");
            alert.setHeaderText(null);
            alert.setContentText("Please enter your password!");
            alert.showAndWait();
            return;
        }
        
        User user = userDAO.login(username, password);
        if (user != null) {
            try {
                showMainScreen(user);
            } catch (IOException e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Loading Main Window");
                alert.setHeaderText("Failed to load main window");
                alert.setContentText("Error: " + e.getMessage() + "\n\nPlease check the console for details.");
                alert.showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Unexpected Error");
                alert.setHeaderText("An error occurred");
                alert.setContentText("Error: " + e.getMessage() + "\n\nPlease check the console for details.");
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login Failed");
            alert.setHeaderText(null);
            alert.setContentText("Invalid username or password!");
            alert.showAndWait();
        }
    }
    
    @FXML
    private void handleForgotPassword() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Forgot Password");
        alert.setHeaderText(null);
        alert.setContentText("Please contact the administrator to reset your password.\nEmail: admin@hotelbooking.com");
        alert.showAndWait();
    }
    
    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/fxml/register.fxml"));
            Parent root = loader.load();
            RegisterController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1000, 700);
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Failed to load registration screen.");
            alert.showAndWait();
        }
    }
    
    @FXML
    private void handleTerms() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Terms and Services");
        alert.setHeaderText("Terms of Service");
        alert.setContentText("By using this service, you agree to our terms and conditions.\n\nPlease read the full terms at: www.hotelbooking.com/terms");
        alert.showAndWait();
    }

    private void showMainScreen(User user) throws IOException {
        try {
            // Load main window FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/fxml/main.fxml"));
            if (loader.getLocation() == null) {
                throw new IOException("Cannot find main.fxml file. Path: /resources/fxml/main.fxml");
            }
            
            Parent root = loader.load();
            MainController controller = loader.getController();
            
            if (controller == null) {
                throw new IOException("MainController is null. Check fx:controller in main.fxml");
            }
            
            // Set user and stage before showing
            controller.setUser(user);
            controller.setPrimaryStage(primaryStage);

            // Create and configure the main window
            Scene scene = new Scene(root, 1200, 800);
            primaryStage.setTitle("Hotel Booking System - Main Window");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
            primaryStage.show();
            
            System.out.println("Main window loaded successfully for user: " + user.getUsername());
        } catch (Exception e) {
            System.err.println("Error in showMainScreen: " + e.getMessage());
            e.printStackTrace();
            throw new IOException("Failed to load main window: " + e.getMessage(), e);
        }
    }
}

