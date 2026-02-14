package services;

import models.Document;
import models.Follow;
import models.User;
import persistence.DocumentRepository;
import persistence.FollowRepository;

import java.util.ArrayList;
import java.util.List;

public class FollowService {
    private final FollowRepository followRepository;
    private final DocumentRepository documentRepository;
    private final AuthenticationService authService;

    public FollowService() {
        this.followRepository = FollowRepository.getInstance();
        this.documentRepository = DocumentRepository.getInstance();
        this.authService = AuthenticationService.getInstance();
    }

    public void followDocument(String userId, String documentId, int currentVersion) throws Exception {
        Document document = documentRepository.getById(documentId);
        if (document == null) {
            throw new Exception("Document not found");
        }

        User currentUser = authService.getCurrentUser();
        if (currentUser == null || !currentUser.getId().equals(userId)) {
            throw new Exception("Invalid user");
        }

        if (!currentUser.hasAccessToCategory(document.getCategoryId())) {
            throw new Exception("You don't have access to this document");
        }

        Follow follow = new Follow(userId, documentId, currentVersion);
        followRepository.addFollow(follow);
    }

    public void unfollowDocument(String userId, String documentId) throws Exception {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null || !currentUser.getId().equals(userId)) {
            throw new Exception("Invalid user");
        }

        followRepository.removeFollow(userId, documentId);
    }

    public List<Document> getFollowedDocuments(String userId) {
        List<Follow> follows = followRepository.getFollowsByUser(userId);
        List<Document> documents = new ArrayList<>();

        for (Follow follow : follows) {
            Document doc = documentRepository.getById(follow.getDocumentId());
            if (doc != null) {
                documents.add(doc);
            }
        }

        return documents;
    }

    public List<Document> checkForUpdates(String userId) {
        List<Follow> follows = followRepository.getFollowsByUser(userId);
        List<Document> updatedDocuments = new ArrayList<>();

        for (Follow follow : follows) {
            Document doc = documentRepository.getById(follow.getDocumentId());
            if (doc != null && doc.getCurrentVersion() > follow.getLastSeenVersion()) {
                updatedDocuments.add(doc);
            }
        }

        return updatedDocuments;
    }

    public List<String> getUpdateNotifications(String userId) {
        List<Document> updatedDocuments = checkForUpdates(userId);
        List<String> notifications = new ArrayList<>();

        for (Document doc : updatedDocuments) {
            notifications.add("Document '" + doc.getTitle() + "' has been updated to version " + doc.getCurrentVersion());
        }

        return notifications;
    }

    public void updateLastSeenVersion(String userId, String documentId, int version) {
        followRepository.updateLastSeenVersion(userId, documentId, version);
    }

    public boolean isFollowing(String userId, String documentId) {
        return followRepository.getFollow(userId, documentId) != null;
    }
}
