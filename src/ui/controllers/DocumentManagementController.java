package ui.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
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
import java.util.Optional;

public class DocumentManagementController {

    @FXML
    private ComboBox<Category> categoryComboBox;

    @FXML
    private TableView<Document> documentsTable;

    @FXML
    private TableColumn<Document, String> titleColumn;

    @FXML
    private TableColumn<Document, String> authorColumn;

    @FXML
    private TableColumn<Document, LocalDateTime> createdAtColumn;

    @FXML
    private TableColumn<Document, Integer> versionColumn;

    @FXML
    private Button viewButton;

    @FXML
    private Button createButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button refreshButton;

    @FXML
    private Label statusLabel;

    private final DocumentService documentService;
    private final AuthenticationService authService;
    private final CategoryRepository categoryRepository;

    public DocumentManagementController() {
        this.documentService = new DocumentService();
        this.authService = AuthenticationService.getInstance();
        this.categoryRepository = CategoryRepository.getInstance();
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadCategories();
        adjustButtonsBasedOnRole();
        statusLabel.setText("");
    }

    private void setupTableColumns() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("authorName"));
        versionColumn.setCellValueFactory(new PropertyValueFactory<>("currentVersion"));

        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        createdAtColumn.setCellFactory(column -> new TableCell<>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatter.format(item));
                }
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

        categoryComboBox.setItems(FXCollections.observableArrayList(accessibleCategories));

        categoryComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Category category) {
                return category != null ? category.getName() : "";
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        });

        if (!accessibleCategories.isEmpty()) {
            categoryComboBox.getSelectionModel().selectFirst();
            handleCategorySelection(null);
        }
    }

    private void adjustButtonsBasedOnRole() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            boolean canEdit = currentUser.getRole().canCreateDocuments();
            createButton.setVisible(canEdit);
            createButton.setManaged(canEdit);
            editButton.setVisible(canEdit);
            editButton.setManaged(canEdit);
            deleteButton.setVisible(canEdit);
            deleteButton.setManaged(canEdit);
        }
    }

    @FXML
    private void handleCategorySelection(ActionEvent event) {
        Category selectedCategory = categoryComboBox.getSelectionModel().getSelectedItem();
        if (selectedCategory == null) {
            documentsTable.setItems(FXCollections.observableArrayList());
            return;
        }

        try {
            User currentUser = authService.getCurrentUser();
            List<Document> documents = documentService.getDocumentsByCategory(selectedCategory.getId(), currentUser);
            documentsTable.setItems(FXCollections.observableArrayList(documents));
            statusLabel.setText("Loaded " + documents.size() + " document(s)");
        } catch (Exception e) {
            showError("Error loading documents: " + e.getMessage());
        }
    }

    @FXML
    private void handleView(ActionEvent event) {
        Document selectedDocument = documentsTable.getSelectionModel().getSelectedItem();
        if (selectedDocument == null) {
            showError("Please select a document to view");
            return;
        }

        openDocumentViewer(selectedDocument);
    }

    @FXML
    private void handleCreate(ActionEvent event) {
        Category selectedCategory = categoryComboBox.getSelectionModel().getSelectedItem();
        if (selectedCategory == null) {
            showError("Please select a category first");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create New Document");
        dialog.setHeaderText("Enter document details");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Document Title");

        TextField authorField = new TextField();
        authorField.setPromptText("Author Name");
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            authorField.setText(currentUser.getFullName());
        }

        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Document Content");
        contentArea.setPrefRowCount(10);

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Author:"), 0, 1);
        grid.add(authorField, 1, 1);
        grid.add(new Label("Content:"), 0, 2);
        grid.add(contentArea, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                documentService.createDocument(
                        titleField.getText(),
                        authorField.getText(),
                        selectedCategory.getId(),
                        contentArea.getText()
                );
                statusLabel.setText("Document created successfully");
                handleCategorySelection(null);
            } catch (Exception e) {
                showError("Error creating document: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleEdit(ActionEvent event) {
        Document selectedDocument = documentsTable.getSelectionModel().getSelectedItem();
        if (selectedDocument == null) {
            showError("Please select a document to edit");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Document");
        dialog.setHeaderText("Edit document content (title and category cannot be changed)");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        Label titleLabel = new Label(selectedDocument.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold;");

        TextArea contentArea = new TextArea();
        contentArea.setText(selectedDocument.getLatestVersion().getContent());
        contentArea.setPrefRowCount(10);

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleLabel, 1, 0);
        grid.add(new Label("New Content:"), 0, 1);
        grid.add(contentArea, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                documentService.updateDocument(selectedDocument.getId(), contentArea.getText());
                statusLabel.setText("Document updated to version " + (selectedDocument.getCurrentVersion() + 1));
                handleCategorySelection(null);
            } catch (Exception e) {
                showError("Error updating document: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        Document selectedDocument = documentsTable.getSelectionModel().getSelectedItem();
        if (selectedDocument == null) {
            showError("Please select a document to delete");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete document: " + selectedDocument.getTitle());
        alert.setContentText("This will permanently delete the document and all its versions. Continue?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                documentService.deleteDocument(selectedDocument.getId());
                statusLabel.setText("Document deleted successfully");
                handleCategorySelection(null);
            } catch (Exception e) {
                showError("Error deleting document: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadCategories();
        handleCategorySelection(null);
        statusLabel.setText("Refreshed");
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

            handleCategorySelection(null);
        } catch (Exception e) {
            showError("Error opening document viewer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #d32f2f;");
    }
}
