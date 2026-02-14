package ui.controllers;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Category;
import services.CategoryService;

import java.util.List;
import java.util.Optional;

public class CategoryManagementController {

    @FXML
    private TableView<Category> categoryTable;

    @FXML
    private TableColumn<Category, String> nameColumn;

    @FXML
    private TableColumn<Category, String> idColumn;

    @FXML
    private TextField categoryNameField;

    @FXML
    private Label statusLabel;

    private final CategoryService categoryService;

    public CategoryManagementController() {
        this.categoryService = new CategoryService();
    }

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        loadCategories();
        statusLabel.setText("");

        categoryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                categoryNameField.setText(newVal.getName());
            }
        });
    }

    private void loadCategories() {
        List<Category> categories = categoryService.getAllCategories();
        categoryTable.setItems(FXCollections.observableArrayList(categories));
        statusLabel.setText("Loaded " + categories.size() + " categories");
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        String name = categoryNameField.getText().trim();
        if (name.isEmpty()) {
            statusLabel.setText("Please enter a category name");
            return;
        }

        try {
            Category category = categoryService.createCategory(name);
            statusLabel.setText("Category created: " + category.getName());
            categoryNameField.clear();
            loadCategories();
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleRename(ActionEvent event) {
        Category selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a category to rename");
            return;
        }

        String newName = categoryNameField.getText().trim();
        if (newName.isEmpty()) {
            statusLabel.setText("Please enter a new name");
            return;
        }

        try {
            categoryService.renameCategory(selected.getId(), newName);
            statusLabel.setText("Category renamed to: " + newName);
            categoryNameField.clear();
            loadCategories();
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        Category selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a category to delete");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete category: " + selected.getName());
        alert.setContentText("This will delete the category and ALL documents in it. Continue?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                categoryService.deleteCategory(selected.getId());
                statusLabel.setText("Category deleted: " + selected.getName());
                categoryNameField.clear();
                loadCategories();
            } catch (Exception e) {
                statusLabel.setText("Error: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadCategories();
        categoryNameField.clear();
    }
}
