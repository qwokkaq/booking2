package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.User;

import java.io.IOException;

public class RegisterController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private ComboBox<String> roleComboBox;
    @FXML
    private Button registerButton;
    @FXML
    private Label usernameErrorLabel;
    @FXML
    private Label passwordErrorLabel;
    @FXML
    private Label confirmPasswordErrorLabel;

    private UserDAO userDAO = new UserDAO();
    private Stage primaryStage;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    public void initialize() {
        // Initialize role combo box with options
        roleComboBox.getItems().addAll("user", "admin");
        roleComboBox.setValue("user"); // Default to "user"
        
        // Clear error labels initially
        clearErrorLabels();
    }

    @FXML
    private void handleRegister() {
        clearErrorLabels();
        
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";
        String confirmPassword = confirmPasswordField.getText() != null ? confirmPasswordField.getText() : "";
        String role = roleComboBox.getValue() != null ? roleComboBox.getValue() : "user";

        // Validate input
        if (!validateInput(username, password, confirmPassword)) {
            return;
        }

        // Check if username already exists
        if (userDAO.usernameExists(username)) {
            showError(usernameErrorLabel, "This username is already taken");
            return;
        }

        // Create new user
        try {
            User newUser = new User(username, password, role);
            userDAO.register(newUser);

            // Show success message
            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("Registration Successful");
            successAlert.setHeaderText(null);
            successAlert.setContentText("Your account has been created successfully!\n\nUsername: " + username + "\n\nYou can now login with your credentials.");
            successAlert.showAndWait();

            // Navigate back to login
            showLoginScreen();
        } catch (Exception e) {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Registration Failed");
            errorAlert.setHeaderText(null);
            errorAlert.setContentText("An error occurred during registration. Please try again.");
            errorAlert.showAndWait();
            e.printStackTrace();
        }
    }

    private boolean validateInput(String username, String password, String confirmPassword) {
        boolean isValid = true;

        // Validate username
        if (username.isEmpty()) {
            showError(usernameErrorLabel, "Username is required");
            isValid = false;
        } else if (username.length() < 3) {
            showError(usernameErrorLabel, "Username must be at least 3 characters");
            isValid = false;
        } else if (username.length() > 20) {
            showError(usernameErrorLabel, "Username must be less than 20 characters");
            isValid = false;
        } else if (!username.matches("^[a-zA-Z0-9_]+$")) {
            showError(usernameErrorLabel, "Username can only contain letters, numbers, and underscores");
            isValid = false;
        }

        // Validate password
        if (password.isEmpty()) {
            showError(passwordErrorLabel, "Password is required");
            isValid = false;
        } else if (password.length() < 4) {
            showError(passwordErrorLabel, "Password must be at least 4 characters");
            isValid = false;
        }

        // Validate confirm password
        if (confirmPassword.isEmpty()) {
            showError(confirmPasswordErrorLabel, "Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            showError(confirmPasswordErrorLabel, "Passwords do not match");
            isValid = false;
        }

        return isValid;
    }

    private void showError(Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setOpacity(1.0);
    }

    private void clearErrorLabels() {
        usernameErrorLabel.setText("");
        usernameErrorLabel.setOpacity(0);
        passwordErrorLabel.setText("");
        passwordErrorLabel.setOpacity(0);
        confirmPasswordErrorLabel.setText("");
        confirmPasswordErrorLabel.setOpacity(0);
    }

    @FXML
    private void handleBackToLogin() {
        showLoginScreen();
    }

    private void showLoginScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/fxml/login.fxml"));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1000, 700);
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
        } catch (IOException e) {
            e.printStackTrace();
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
}

