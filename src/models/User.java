package models;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class User {
    private String id;
    private String username;
    private String password;
    private String fullName;
    private UserRole role;
    private List<String> assignedCategories;

    public User() {
        this.assignedCategories = new ArrayList<>();
    }

    public User(String id, String username, String password, String fullName, UserRole role, List<String> assignedCategories) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.assignedCategories = assignedCategories != null ? new ArrayList<>(assignedCategories) : new ArrayList<>();
    }

    public boolean hasAccessToCategory(String categoryId) {
        if (role == UserRole.ADMIN) {
            return true;
        }
        return assignedCategories.contains(categoryId);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public List<String> getAssignedCategories() {
        return assignedCategories;
    }

    public void setAssignedCategories(List<String> assignedCategories) {
        this.assignedCategories = assignedCategories != null ? new ArrayList<>(assignedCategories) : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                '}';
    }
}
