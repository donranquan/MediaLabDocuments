package ui.controllers;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import models.Category;
import models.Document;
import models.User;
import persistence.CategoryRepository;
import services.AuthenticationService;
import services.DocumentService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DocumentSearchController {

    @FXML
    private ComboBox<Category> categoryFilter;

    @FXML
    private TextField titleField;

    @FXML
    private TextField authorField;

    @FXML
    private TableView<Document> resultsTable;

    @FXML
    private TableColumn<Document, String> titleColumn;

    @FXML
    private TableColumn<Document, String> authorColumn;

    @FXML
    private TableColumn<Document, String> categoryColumn;

    @FXML
    private TableColumn<Document, LocalDateTime> createdAtColumn;

    @FXML
    private TableColumn<Document, Integer> versionColumn;

    @FXML
    private Label statusLabel;

    private final DocumentService documentService;
    private final AuthenticationService authService;
    private final CategoryRepository categoryRepository;

    public DocumentSearchController() {
        this.documentService = new DocumentService();
        this.authService = AuthenticationService.getInstance();
        this.categoryRepository = CategoryRepository.getInstance();
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadCategories();
        statusLabel.setText("");
    }

    private void setupTableColumns() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("authorName"));
        versionColumn.setCellValueFactory(new PropertyValueFactory<>("currentVersion"));

        categoryColumn.setCellValueFactory(cellData -> {
            String categoryId = cellData.getValue().getCategoryId();
            Category category = categoryRepository.getById(categoryId);
            return new javafx.beans.property.SimpleStringProperty(category != null ? category.getName() : "Unknown");
        });

        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        createdAtColumn.setCellFactory(column -> new TableCell<>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.format(item));
            }
        });
    }

    private void loadCategories() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) return;

        List<Category> allCategories = categoryRepository.getAll();
        List<Category> accessibleCategories = allCategories.stream()
                .filter(cat -> currentUser.hasAccessToCategory(cat.getId()))
                .toList();

        categoryFilter.setItems(FXCollections.observableArrayList(accessibleCategories));

        categoryFilter.setConverter(new StringConverter<>() {
            @Override
            public String toString(Category category) {
                return category != null ? category.getName() : "All Categories";
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        });
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        try {
            User currentUser = authService.getCurrentUser();

            String categoryId = null;
            Category selectedCategory = categoryFilter.getSelectionModel().getSelectedItem();
            if (selectedCategory != null) {
                categoryId = selectedCategory.getId();
            }

            String title = titleField.getText().trim();
            if (title.isEmpty()) title = null;

            String author = authorField.getText().trim();
            if (author.isEmpty()) author = null;

            List<Document> results = documentService.searchDocuments(categoryId, title, author, currentUser);
            resultsTable.setItems(FXCollections.observableArrayList(results));
            statusLabel.setText("Found " + results.size() + " document(s)");

        } catch (Exception e) {
            statusLabel.setText("Error searching: " + e.getMessage());
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        categoryFilter.getSelectionModel().clearSelection();
        titleField.clear();
        authorField.clear();
        resultsTable.setItems(FXCollections.observableArrayList());
        statusLabel.setText("");
    }

    @FXML
    private void handleView(ActionEvent event) {
        Document selectedDocument = resultsTable.getSelectionModel().getSelectedItem();
        if (selectedDocument == null) {
            statusLabel.setText("Please select a document to view");
            return;
        }

        openDocumentViewer(selectedDocument);
    }

    private void openDocumentViewer(Document document) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/document_viewer.fxml"));
            Parent root = loader.load();

            DocumentViewerController controller = loader.getController();
            controller.setDocument(document, authService.getCurrentUser());

            Stage stage = new Stage();
            stage.setTitle("View Document");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (Exception e) {
            statusLabel.setText("Error opening document viewer: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
