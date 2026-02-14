package models;

public enum UserRole {
    SIMPLE_USER,
    AUTHOR,
    ADMIN;

    public boolean canCreateDocuments() {
        return this == AUTHOR || this == ADMIN;
    }

    public boolean canEditDocuments() {
        return this == AUTHOR || this == ADMIN;
    }

    public boolean canDeleteDocuments() {
        return this == AUTHOR || this == ADMIN;
    }

    public boolean canManageUsers() {
        return this == ADMIN;
    }

    public boolean canManageCategories() {
        return this == ADMIN;
    }

    public boolean canViewAllVersions() {
        return this == AUTHOR || this == ADMIN;
    }
}
