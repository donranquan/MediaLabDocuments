package models;

import java.util.Objects;

public class Follow {
    private String userId;
    private String documentId;
    private int lastSeenVersion;

    public Follow() {
    }

    public Follow(String userId, String documentId, int lastSeenVersion) {
        this.userId = userId;
        this.documentId = documentId;
        this.lastSeenVersion = lastSeenVersion;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public int getLastSeenVersion() {
        return lastSeenVersion;
    }

    public void setLastSeenVersion(int lastSeenVersion) {
        this.lastSeenVersion = lastSeenVersion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Follow follow = (Follow) o;
        return Objects.equals(userId, follow.userId) && Objects.equals(documentId, follow.documentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, documentId);
    }

    @Override
    public String toString() {
        return "Follow{" +
                "userId='" + userId + '\'' +
                ", documentId='" + documentId + '\'' +
                ", lastSeenVersion=" + lastSeenVersion +
                '}';
    }
}
