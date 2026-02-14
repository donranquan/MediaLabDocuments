package ui.controllers;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Category;
import models.User;
import models.UserRole;
import services.CategoryService;
import services.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserManagementController {

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, String> usernameColumn;

    @FXML
    private TableColumn<User, String> fullNameColumn;

    @FXML
    private TableColumn<User, UserRole> roleColumn;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField fullNameField;

    @FXML
    private ComboBox<UserRole> roleComboBox;

    @FXML
    private ListView<Category> categoriesListView;

    @FXML
    private Label statusLabel;

    private final UserService userService;
    private final CategoryService categoryService;

    public UserManagementController() {
        this.userService = new UserService();
        this.categoryService = new CategoryService();
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        setupRoleComboBox();
        loadCategories();
        loadUsers();
        statusLabel.setText("");
    }

    private void setupTableColumns() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
    }

    private void setupRoleComboBox() {
        roleComboBox.setItems(FXCollections.observableArrayList(UserRole.values()));
        roleComboBox.getSelectionModel().selectFirst();
    }

    private void loadCategories() {
        List<Category> categories = categoryService.getAllCategories();
        categoriesListView.setItems(FXCollections.observableArrayList(categories));
        categoriesListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        categoriesListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });
    }

    private void loadUsers() {
        try {
            List<User> users = userService.getAllUsers();
            userTable.setItems(FXCollections.observableArrayList(users));
            statusLabel.setText("Loaded " + users.size() + " users");
        } catch (Exception e) {
            statusLabel.setText("Error loading users: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddUser(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String fullName = fullNameField.getText().trim();
        UserRole role = roleComboBox.getSelectionModel().getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || role == null) {
            statusLabel.setText("Please fill all fields");
            return;
        }

        List<Category> selectedCategories = categoriesListView.getSelectionModel().getSelectedItems();
        List<String> categoryIds = new ArrayList<>();
        for (Category category : selectedCategories) {
            categoryIds.add(category.getId());
        }

        try {
            userService.createUser(username, password, fullName, role, categoryIds);
            statusLabel.setText("User created: " + username);
            clearForm();
            loadUsers();
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteUser(ActionEvent event) {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a user to delete");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete user: " + selected.getUsername());
        alert.setContentText("Are you sure you want to delete this user?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                userService.deleteUser(selected.getId());
                statusLabel.setText("User deleted: " + selected.getUsername());
                loadUsers();
            } catch (Exception e) {
                statusLabel.setText("Error: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadCategories();
        loadUsers();
        clearForm();
    }

    private void clearForm() {
        usernameField.clear();
        passwordField.clear();
        fullNameField.clear();
        roleComboBox.getSelectionModel().selectFirst();
        categoriesListView.getSelectionModel().clearSelection();
    }
}
