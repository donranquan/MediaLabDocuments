package ui.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import models.Category;
import models.Document;
import models.Follow;
import models.User;
import persistence.CategoryRepository;
import persistence.FollowRepository;
import services.AuthenticationService;
import services.DocumentService;
import services.FollowService;

import java.util.List;

public class DocumentTrackingController {

    @FXML
    private TableView<FollowData> followedTable;

    @FXML
    private TableColumn<FollowData, String> titleColumn;

    @FXML
    private TableColumn<FollowData, String> authorColumn;

    @FXML
    private TableColumn<FollowData, String> categoryColumn;

    @FXML
    private TableColumn<FollowData, Integer> currentVersionColumn;

    @FXML
    private TableColumn<FollowData, Integer> lastSeenVersionColumn;

    @FXML
    private ComboBox<Document> availableDocsComboBox;

    @FXML
    private Label statusLabel;

    private final FollowService followService;
    private final DocumentService documentService;
    private final AuthenticationService authService;
    private final CategoryRepository categoryRepository;
    private final FollowRepository followRepository;

    public DocumentTrackingController() {
        this.followService = new FollowService();
        this.documentService = new DocumentService();
        this.authService = AuthenticationService.getInstance();
        this.categoryRepository = CategoryRepository.getInstance();
        this.followRepository = FollowRepository.getInstance();
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadFollowedDocuments();
        loadAvailableDocuments();
        statusLabel.setText("");
    }

    private void setupTableColumns() {
        titleColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().document.getTitle()));
        authorColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().document.getAuthorName()));
        categoryColumn.setCellValueFactory(cellData -> {
            String categoryId = cellData.getValue().document.getCategoryId();
            Category category = categoryRepository.getById(categoryId);
            return new SimpleStringProperty(category != null ? category.getName() : "Unknown");
        });
        currentVersionColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().document.getCurrentVersion()).asObject());
        lastSeenVersionColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().lastSeenVersion).asObject());
    }

    private void loadFollowedDocuments() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) return;

        try {
            List<Document> followedDocs = followService.getFollowedDocuments(currentUser.getId());
            List<FollowData> followDataList = followedDocs.stream()
                    .map(doc -> {
                        Follow follow = followRepository.getFollow(currentUser.getId(), doc.getId());
                        return new FollowData(doc, follow != null ? follow.getLastSeenVersion() : 0);
                    })
                    .toList();

            followedTable.setItems(FXCollections.observableArrayList(followDataList));
            statusLabel.setText("Following " + followedDocs.size() + " document(s)");
        } catch (Exception e) {
            statusLabel.setText("Error loading followed documents: " + e.getMessage());
        }
    }

    private void loadAvailableDocuments() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) return;

        try {
            List<Document> allAccessibleDocs = documentService.getAllAccessibleDocuments();

            List<Document> unfollowedDocs = allAccessibleDocs.stream()
                    .filter(doc -> !followService.isFollowing(currentUser.getId(), doc.getId()))
                    .toList();

            availableDocsComboBox.setItems(FXCollections.observableArrayList(unfollowedDocs));

            availableDocsComboBox.setConverter(new StringConverter<>() {
                @Override
                public String toString(Document doc) {
                    if (doc == null) return "";
                    Category category = categoryRepository.getById(doc.getCategoryId());
                    String categoryName = category != null ? category.getName() : "Unknown";
                    return doc.getTitle() + " (" + categoryName + ")";
                }

                @Override
                public Document fromString(String string) {
                    return null;
                }
            });
        } catch (Exception e) {
            statusLabel.setText("Error loading available documents: " + e.getMessage());
        }
    }

    @FXML
    private void handleView(ActionEvent event) {
        FollowData selected = followedTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a document to view");
            return;
        }

        openDocumentViewer(selected.document);
    }

    @FXML
    private void handleFollow(ActionEvent event) {
        Document selectedDoc = availableDocsComboBox.getSelectionModel().getSelectedItem();
        if (selectedDoc == null) {
            statusLabel.setText("Please select a document to follow");
            return;
        }

        User currentUser = authService.getCurrentUser();
        try {
            followService.followDocument(currentUser.getId(), selectedDoc.getId(), selectedDoc.getCurrentVersion());
            statusLabel.setText("Now following: " + selectedDoc.getTitle());
            loadFollowedDocuments();
            loadAvailableDocuments();
        } catch (Exception e) {
            statusLabel.setText("Error following document: " + e.getMessage());
        }
    }

    @FXML
    private void handleUnfollow(ActionEvent event) {
        FollowData selected = followedTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a document to unfollow");
            return;
        }

        User currentUser = authService.getCurrentUser();
        try {
            followService.unfollowDocument(currentUser.getId(), selected.document.getId());
            statusLabel.setText("Unfollowed: " + selected.document.getTitle());
            loadFollowedDocuments();
            loadAvailableDocuments();
        } catch (Exception e) {
            statusLabel.setText("Error unfollowing document: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadFollowedDocuments();
        loadAvailableDocuments();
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

            loadFollowedDocuments();
        } catch (Exception e) {
            statusLabel.setText("Error opening document viewer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static class FollowData {
        public final Document document;
        public final int lastSeenVersion;

        public FollowData(Document document, int lastSeenVersion) {
            this.document = document;
            this.lastSeenVersion = lastSeenVersion;
        }
    }
}
