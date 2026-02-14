package ui.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import models.User;
import persistence.CategoryRepository;
import persistence.DocumentRepository;
import persistence.FollowRepository;
import persistence.UserRepository;
import services.AuthenticationService;
import services.FollowService;

public class MainWindowController {

    @FXML
    private Label userLabel;

    @FXML
    private Label categoriesCountLabel;

    @FXML
    private Label documentsCountLabel;

    @FXML
    private Label followedCountLabel;

    @FXML
    private TabPane mainTabPane;

    @FXML
    private Tab categoryManagementTab;

    @FXML
    private Tab userManagementTab;

    private final AuthenticationService authService;
    private final FollowService followService;

    public MainWindowController() {
        this.authService = AuthenticationService.getInstance();
        this.followService = new FollowService();
    }

    @FXML
    public void initialize() {
        loadUserInfo();
        loadUserSpecificTabs();
        refreshSummary();
    }

    private void loadUserInfo() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            userLabel.setText("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        }
    }

    private void loadUserSpecificTabs() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            if (!currentUser.getRole().canManageCategories()) {
                mainTabPane.getTabs().remove(categoryManagementTab);
            }
            if (!currentUser.getRole().canManageUsers()) {
                mainTabPane.getTabs().remove(userManagementTab);
            }
        }
    }

    @FXML
    public void refreshSummary() {
        try {
            int categoriesCount = CategoryRepository.getInstance().getAll().size();
            categoriesCountLabel.setText(String.valueOf(categoriesCount));

            int documentsCount = DocumentRepository.getInstance().getAll().size();
            documentsCountLabel.setText(String.valueOf(documentsCount));

            User currentUser = authService.getCurrentUser();
            if (currentUser != null) {
                int followedCount = followService.getFollowedDocuments(currentUser.getId()).size();
                followedCountLabel.setText(String.valueOf(followedCount));
            }
        } catch (Exception e) {
            System.err.println("Error refreshing summary: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            // Save all data before logging out
            UserRepository.getInstance().saveToFile();
            CategoryRepository.getInstance().saveToFile();
            DocumentRepository.getInstance().saveToFile();
            FollowRepository.getInstance().saveToFile();

            // Logout the current user
            authService.logout();

            // Close the main window
            Stage currentStage = (Stage) userLabel.getScene().getWindow();
            currentStage.close();

            // Reopen the login window
            openLoginWindow();

        } catch (Exception e) {
            System.err.println("Error during logout: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void openLoginWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/login.fxml"));
            Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.setTitle("MediaLab Documents - Login");
            loginStage.setScene(new Scene(root));
            loginStage.setResizable(false);
            loginStage.setOnCloseRequest(event -> {
                System.exit(0);
            });
            loginStage.show();

        } catch (Exception e) {
            System.err.println("Error opening login window: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
