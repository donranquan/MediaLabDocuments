package services;

import models.User;
import models.UserRole;
import persistence.UserRepository;

import java.util.List;
import java.util.UUID;

public class UserService {
    private final UserRepository userRepository;
    private final AuthenticationService authService;

    public UserService() {
        this.userRepository = UserRepository.getInstance();
        this.authService = AuthenticationService.getInstance();
    }

    public User createUser(String username, String password, String fullName, UserRole role, List<String> assignedCategories) throws Exception {
        if (!authService.isAdmin()) {
            throw new Exception("Only administrators can create users");
        }

        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Username cannot be empty");
        }

        if (userRepository.findByUsername(username) != null) {
            throw new Exception("Username already exists");
        }

        User user = new User(
                UUID.randomUUID().toString(),
                username,
                password,
                fullName,
                role,
                assignedCategories
        );

        userRepository.add(user);
        return user;
    }

    public void deleteUser(String userId) throws Exception {
        if (!authService.isAdmin()) {
            throw new Exception("Only administrators can delete users");
        }

        User user = userRepository.getById(userId);
        if (user == null) {
            throw new Exception("User not found");
        }

        if (user.getRole() == UserRole.ADMIN && getAllAdmins().size() <= 1) {
            throw new Exception("Cannot delete the last administrator");
        }

        userRepository.delete(userId);
    }

    public void updateUser(User user) throws Exception {
        if (!authService.isAdmin()) {
            throw new Exception("Only administrators can update users");
        }

        if (user == null || user.getId() == null) {
            throw new Exception("Invalid user");
        }

        userRepository.update(user);
    }

    public List<User> getAllUsers() throws Exception {
        if (!authService.isAdmin()) {
            throw new Exception("Only administrators can view all users");
        }

        return userRepository.getAll();
    }

    private List<User> getAllAdmins() {
        return userRepository.getAll().stream()
                .filter(user -> user.getRole() == UserRole.ADMIN)
                .toList();
    }
}
