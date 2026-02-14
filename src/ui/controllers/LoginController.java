package ui.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import models.User;
import services.AuthenticationService;
import services.FollowService;

import java.util.List;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    private final AuthenticationService authService;
    private final FollowService followService;

    public LoginController() {
        this.authService = AuthenticationService.getInstance();
        this.followService = new FollowService();
    }

    @FXML
    public void initialize() {
        errorLabel.setText("");

        passwordField.setOnAction(event -> handleLogin(event));
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }

        try {
            User user = authService.login(username, password);

            showNotificationsIfAny(user);

            loadMainWindow();

            closeLoginWindow();

        } catch (Exception e) {
            showError("Login failed: " + e.getMessage());
        }
    }

    private void showNotificationsIfAny(User user) {
        try {
            List<String> notifications = followService.getUpdateNotifications(user.getId());

            if (!notifications.isEmpty()) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/notification.fxml"));
                Parent root = loader.load();

                NotificationController controller = loader.getController();
                controller.setNotifications(notifications);

                Stage notificationStage = new Stage();
                notificationStage.setTitle("Document Updates");
                notificationStage.setScene(new Scene(root));
                notificationStage.setResizable(false);
                notificationStage.showAndWait();
            }
        } catch (Exception e) {
            System.err.println("Error showing notifications: " + e.getMessage());
        }
    }

    private void loadMainWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/main_window.fxml"));
            Parent root = loader.load();

            Stage mainStage = new Stage();
            mainStage.setTitle("MediaLab Documents");
            mainStage.setScene(new Scene(root, 1200, 800));
            mainStage.setOnCloseRequest(event -> {
                System.exit(0);
            });
            mainStage.show();

        } catch (Exception e) {
            showError("Error loading main window: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void closeLoginWindow() {
        Stage stage = (Stage) loginButton.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}
