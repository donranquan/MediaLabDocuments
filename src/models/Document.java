package models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Document {
    private String id;
    private String title;
    private String authorName;
    private String categoryId;
    private LocalDateTime createdAt;
    private int currentVersion;
    private List<DocumentVersion> versions;

    public Document() {
        this.versions = new ArrayList<>();
        this.currentVersion = 0;
    }

    public Document(String id, String title, String authorName, String categoryId, LocalDateTime createdAt, String initialContent) {
        this.id = id;
        this.title = title;
        this.authorName = authorName;
        this.categoryId = categoryId;
        this.createdAt = createdAt;
        this.versions = new ArrayList<>();
        this.currentVersion = 1;
        this.versions.add(new DocumentVersion(1, initialContent, createdAt));
    }

    public void addVersion(String content) {
        DocumentVersion newVersion = new DocumentVersion(
                this.currentVersion + 1,
                content,
                LocalDateTime.now()
        );
        this.versions.add(newVersion);
        this.currentVersion++;

        if (this.versions.size() > 3) {
            this.versions.remove(0);
        }
    }

    public List<DocumentVersion> getVisibleVersions(UserRole role) {
        if (role == UserRole.SIMPLE_USER) {
            return List.of(getLatestVersion());
        } else {
            return new ArrayList<>(versions);
        }
    }

    public DocumentVersion getLatestVersion() {
        if (versions.isEmpty()) {
            return null;
        }
        return versions.get(versions.size() - 1);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getCurrentVersion() {
        return currentVersion;
    }

    public void setCurrentVersion(int currentVersion) {
        this.currentVersion = currentVersion;
    }

    public List<DocumentVersion> getVersions() {
        return versions;
    }

    public void setVersions(List<DocumentVersion> versions) {
        this.versions = versions != null ? new ArrayList<>(versions) : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Document document = (Document) o;
        return Objects.equals(id, document.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Document{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", authorName='" + authorName + '\'' +
                ", currentVersion=" + currentVersion +
                '}';
    }
}
