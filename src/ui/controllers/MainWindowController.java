package ui.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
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
            UserRepository.getInstance().saveToFile();
            CategoryRepository.getInstance().saveToFile();
            DocumentRepository.getInstance().saveToFile();
            FollowRepository.getInstance().saveToFile();

            authService.logout();

            Platform.exit();
            System.exit(0);
        } catch (Exception e) {
            System.err.println("Error during logout: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
