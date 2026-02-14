package services;

import models.Document;
import models.DocumentVersion;
import models.User;
import models.UserRole;
import persistence.DocumentRepository;
import persistence.FollowRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class responsible for managing document operations in the MediaLab Documents System.
 *
 * This service handles all document-related business logic including creation, modification,
 * deletion, and versioning. It enforces role-based access control and implements the
 * versioning system that maintains up to 3 versions of each document.
 *
 * @author MediaLab Team
 * @version 1.0
 */
public class DocumentService {
    private final DocumentRepository documentRepository;
    private final FollowRepository followRepository;
    private final AuthenticationService authService;

    /**
     * Constructs a new DocumentService with required repository dependencies.
     *
     * Initializes the service with singleton instances of the document repository,
     * follow repository, and authentication service.
     */
    public DocumentService() {
        this.documentRepository = DocumentRepository.getInstance();
        this.followRepository = FollowRepository.getInstance();
        this.authService = AuthenticationService.getInstance();
    }

    /**
     * Creates a new document with the specified attributes.
     *
     * This method creates a new document with version 1 and stores it in the repository.
     * Only users with Author or Admin roles can create documents, and they can only
     * create documents in categories they have access to.
     *
     * @param title The title of the document
     * @param authorName The name of the document author
     * @param categoryId The UUID of the category this document belongs to
     * @param content The initial text content of the document
     * @return The newly created Document object with version 1
     * @throws Exception If user lacks permission, if any parameter is null or empty,
     *                   or if user doesn't have access to the specified category
     */
    public Document createDocument(String title, String authorName, String categoryId, String content) throws Exception {
        User currentUser = authService.getCurrentUser();

        if (currentUser == null) {
            throw new Exception("No user is logged in");
        }

        if (!currentUser.getRole().canCreateDocuments()) {
            throw new Exception("Only Authors and Administrators can create documents");
        }

        if (!currentUser.hasAccessToCategory(categoryId)) {
            throw new Exception("You don't have access to this category");
        }

        if (title == null || title.trim().isEmpty()) {
            throw new Exception("Document title cannot be empty");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new Exception("Document content cannot be empty");
        }

        Document document = new Document(
                UUID.randomUUID().toString(),
                title,
                authorName,
                categoryId,
                LocalDateTime.now(),
                content
        );

        documentRepository.add(document);
        return document;
    }

    /**
     * Updates the content of an existing document and creates a new version.
     *
     * Only the document content can be modified; title and category remain unchanged.
     * A new version is created with an incremented version number. The system maintains
     * a maximum of 3 versions (current + 2 previous). Older versions are automatically
     * removed when the limit is exceeded. Only users with Author or Admin roles can
     * update documents, and only in categories they have access to.
     *
     * @param documentId The UUID of the document to update
     * @param newContent The updated text content for the document
     * @return The updated Document object with the new version
     * @throws Exception If no document exists with the given ID, if the current user
     *                   lacks Author/Admin role, if user doesn't have access to the
     *                   document's category, or if newContent is null or empty
     */
    public Document updateDocument(String documentId, String newContent) throws Exception {
        User currentUser = authService.getCurrentUser();

        if (currentUser == null) {
            throw new Exception("No user is logged in");
        }

        if (!currentUser.getRole().canEditDocuments()) {
            throw new Exception("Only Authors and Administrators can edit documents");
        }

        Document document = documentRepository.getById(documentId);
        if (document == null) {
            throw new Exception("Document not found");
        }

        if (!currentUser.hasAccessToCategory(document.getCategoryId())) {
            throw new Exception("You don't have access to this document's category");
        }

        if (newContent == null || newContent.trim().isEmpty()) {
            throw new Exception("Document content cannot be empty");
        }

        document.addVersion(newContent);
        documentRepository.update(document);
        return document;
    }

    /**
     * Deletes a document and all associated data.
     *
     * This method performs a cascading delete that removes the document and all
     * follow records associated with it. Only users with Author or Admin roles
     * can delete documents, and only in categories they have access to.
     *
     * @param documentId The UUID of the document to delete
     * @throws Exception If no document exists with the given ID, if the current user
     *                   lacks Author/Admin role, or if user doesn't have access to
     *                   the document's category
     */
    public void deleteDocument(String documentId) throws Exception {
        User currentUser = authService.getCurrentUser();

        if (currentUser == null) {
            throw new Exception("No user is logged in");
        }

        if (!currentUser.getRole().canDeleteDocuments()) {
            throw new Exception("Only Authors and Administrators can delete documents");
        }

        Document document = documentRepository.getById(documentId);
        if (document == null) {
            throw new Exception("Document not found");
        }

        if (!currentUser.hasAccessToCategory(document.getCategoryId())) {
            throw new Exception("You don't have access to this document's category");
        }

        followRepository.removeFollowsForDocument(documentId);
        documentRepository.delete(documentId);
    }

    /**
     * Retrieves a document by its ID with role-appropriate version visibility.
     *
     * The document is returned with only the versions that the user is permitted to see.
     * Simple Users can only see the latest version, while Authors and Admins can see
     * up to 3 versions (current + 2 previous).
     *
     * @param documentId The UUID of the document to retrieve
     * @param user The user requesting the document
     * @return The Document object with visible versions filtered by role
     * @throws Exception If no document exists with the given ID or if user doesn't
     *                   have access to the document's category
     */
    public Document getDocument(String documentId, User user) throws Exception {
        Document document = documentRepository.getById(documentId);

        if (document == null) {
            throw new Exception("Document not found");
        }

        if (!user.hasAccessToCategory(document.getCategoryId())) {
            throw new Exception("You don't have access to this document");
        }

        return document;
    }

    /**
     * Retrieves all documents in a specific category that the user has access to.
     *
     * This method filters documents based on the user's assigned categories. Admins
     * have access to all categories, while other users only see documents in their
     * assigned categories.
     *
     * @param categoryId The UUID of the category
     * @param user The user requesting the documents
     * @return A list of Document objects in the specified category
     * @throws Exception If user doesn't have access to the specified category
     */
    public List<Document> getDocumentsByCategory(String categoryId, User user) throws Exception {
        if (!user.hasAccessToCategory(categoryId)) {
            throw new Exception("You don't have access to this category");
        }

        return documentRepository.getByCategory(categoryId);
    }

    /**
     * Searches for documents based on category, title, and author filters.
     *
     * This method performs a filtered search across all documents, applying the
     * provided search criteria. Only documents in categories the user has access
     * to are returned. Any parameter can be null to skip that filter.
     *
     * @param categoryId The UUID of the category to filter by (null to skip)
     * @param title The title substring to search for (case-insensitive, null to skip)
     * @param author The author name substring to search for (case-insensitive, null to skip)
     * @param user The user performing the search
     * @return A list of Document objects matching the search criteria and user permissions
     */
    public List<Document> searchDocuments(String categoryId, String title, String author, User user) {
        List<Document> results = documentRepository.search(categoryId, title, author);

        return results.stream()
                .filter(doc -> user.hasAccessToCategory(doc.getCategoryId()))
                .collect(Collectors.toList());
    }

    /**
     * Returns the versions of a document visible to the given user based on their role.
     *
     * Simple Users can only view the latest version of a document. Authors and Admins
     * can view up to 3 versions (the current version plus up to 2 previous versions).
     *
     * @param document The document whose versions to retrieve
     * @param user The user requesting the versions
     * @return A list of DocumentVersion objects visible to the user
     */
    public List<DocumentVersion> getVisibleVersions(Document document, User user) {
        return document.getVisibleVersions(user.getRole());
    }

    /**
     * Retrieves all documents accessible to the current logged-in user.
     *
     * This method returns all documents that belong to categories the user has access to.
     * For Admins, this includes all documents in the system. For Authors and Simple Users,
     * only documents in their assigned categories are returned.
     *
     * @return A list of all Document objects accessible to the current user
     * @throws Exception If no user is currently logged in
     */
    public List<Document> getAllAccessibleDocuments() throws Exception {
        User currentUser = authService.getCurrentUser();

        if (currentUser == null) {
            throw new Exception("No user is logged in");
        }

        List<Document> allDocuments = documentRepository.getAll();

        return allDocuments.stream()
                .filter(doc -> currentUser.hasAccessToCategory(doc.getCategoryId()))
                .collect(Collectors.toList());
    }

    /**
     * Checks if the current user has permission to edit a specific document.
     *
     * A user can edit a document if they have Author or Admin role and have access
     * to the document's category.
     *
     * @param documentId The UUID of the document to check
     * @return true if the current user can edit the document, false otherwise
     */
    public boolean canEditDocument(String documentId) {
        User currentUser = authService.getCurrentUser();

        if (currentUser == null || !currentUser.getRole().canEditDocuments()) {
            return false;
        }

        Document document = documentRepository.getById(documentId);
        if (document == null) {
            return false;
        }

        return currentUser.hasAccessToCategory(document.getCategoryId());
    }
}
