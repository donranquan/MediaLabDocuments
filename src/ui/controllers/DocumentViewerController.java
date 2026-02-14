package ui.controllers;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import models.Category;
import models.Document;
import models.DocumentVersion;
import models.User;
import persistence.CategoryRepository;
import services.AuthenticationService;
import services.DocumentService;
import services.FollowService;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class DocumentViewerController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label authorLabel;

    @FXML
    private Label categoryLabel;

    @FXML
    private Label createdAtLabel;

    @FXML
    private Label currentVersionLabel;

    @FXML
    private ComboBox<DocumentVersion> versionSelector;

    @FXML
    private TextArea contentArea;

    private Document document;
    private User user;

    private final DocumentService documentService;
    private final FollowService followService;
    private final CategoryRepository categoryRepository;
    private final AuthenticationService authService;

    public DocumentViewerController() {
        this.documentService = new DocumentService();
        this.followService = new FollowService();
        this.categoryRepository = CategoryRepository.getInstance();
        this.authService = AuthenticationService.getInstance();
    }

    public void setDocument(Document document, User user) {
        this.document = document;
        this.user = user;
        loadDocumentDetails();
    }

    private void loadDocumentDetails() {
        if (document == null) return;

        titleLabel.setText(document.getTitle());
        authorLabel.setText(document.getAuthorName());

        Category category = categoryRepository.getById(document.getCategoryId());
        categoryLabel.setText(category != null ? category.getName() : "Unknown");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        createdAtLabel.setText(document.getCreatedAt().format(formatter));
        currentVersionLabel.setText(String.valueOf(document.getCurrentVersion()));

        loadVisibleVersions();

        if (user != null && followService.isFollowing(user.getId(), document.getId())) {
            followService.updateLastSeenVersion(user.getId(), document.getId(), document.getCurrentVersion());
        }
    }

    private void loadVisibleVersions() {
        if (document == null || user == null) return;

        List<DocumentVersion> visibleVersions = documentService.getVisibleVersions(document, user);

        versionSelector.setItems(FXCollections.observableArrayList(visibleVersions));

        versionSelector.setConverter(new StringConverter<>() {
            @Override
            public String toString(DocumentVersion version) {
                if (version == null) return "";
                return version.toFormattedString();
            }

            @Override
            public DocumentVersion fromString(String string) {
                return null;
            }
        });

        if (!visibleVersions.isEmpty()) {
            versionSelector.getSelectionModel().selectLast();
            handleVersionChange(null);
        }
    }

    @FXML
    private void handleVersionChange(ActionEvent event) {
        DocumentVersion selectedVersion = versionSelector.getSelectionModel().getSelectedItem();
        if (selectedVersion != null) {
            contentArea.setText(selectedVersion.getContent());
        }
    }

    @FXML
    private void handleClose(ActionEvent event) {
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }
}
