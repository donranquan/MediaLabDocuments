package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DocumentVersion {
    private int versionNumber;
    private String content;
    private LocalDateTime modifiedAt;

    public DocumentVersion() {
    }

    public DocumentVersion(int versionNumber, String content, LocalDateTime modifiedAt) {
        this.versionNumber = versionNumber;
        this.content = content;
        this.modifiedAt = modifiedAt;
    }

    public String toFormattedString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "Version " + versionNumber + " (Modified: " + modifiedAt.format(formatter) + ")";
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(int versionNumber) {
        this.versionNumber = versionNumber;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    public void setModifiedAt(LocalDateTime modifiedAt) {
        this.modifiedAt = modifiedAt;
    }

    @Override
    public String toString() {
        return toFormattedString();
    }
}
