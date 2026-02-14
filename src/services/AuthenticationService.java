package services;

import models.User;
import models.UserRole;
import persistence.UserRepository;

public class AuthenticationService {
    private static AuthenticationService instance;
    private User currentUser;

    private AuthenticationService() {
        this.currentUser = null;
    }

    public static AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }

    public User login(String username, String password) throws Exception {
        User user = UserRepository.getInstance().findByUsername(username);

        if (user == null) {
            throw new Exception("User not found");
        }

        if (!user.getPassword().equals(password)) {
            throw new Exception("Invalid password");
        }

        this.currentUser = user;
        return user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == UserRole.ADMIN;
    }

    public boolean isAuthor() {
        return currentUser != null && currentUser.getRole() == UserRole.AUTHOR;
    }

    public boolean isSimpleUser() {
        return currentUser != null && currentUser.getRole() == UserRole.SIMPLE_USER;
    }
}
