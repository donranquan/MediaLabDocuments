package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import models.User;
import models.UserRole;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class UserRepository {
    private static UserRepository instance;
    private static final String FILE_PATH = "medialab/users.json";
    private List<User> users;
    private final Gson gson;

    private UserRepository() {
        this.users = new ArrayList<>();
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    public static UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    public void loadFromFile() {
        try {
            Path path = Paths.get(FILE_PATH);
            if (!Files.exists(path)) {
                createDefaultAdmin();
                return;
            }

            String json = new String(Files.readAllBytes(path));
            if (json.trim().isEmpty()) {
                createDefaultAdmin();
                return;
            }

            Map<String, List<User>> data = gson.fromJson(json, new TypeToken<Map<String, List<User>>>() {}.getType());
            if (data != null && data.containsKey("users")) {
                this.users = data.get("users");
            }

            if (this.users.isEmpty()) {
                createDefaultAdmin();
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
            createDefaultAdmin();
        }
    }

    public void saveToFile() {
        try {
            Path path = Paths.get(FILE_PATH);
            Files.createDirectories(path.getParent());

            Map<String, List<User>> data = new HashMap<>();
            data.put("users", users);

            String json = gson.toJson(data);
            Files.write(path, json.getBytes());
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    private void createDefaultAdmin() {
        User admin = new User(
                UUID.randomUUID().toString(),
                "medialab",
                "medialab_2025",
                "Administrator",
                UserRole.ADMIN,
                new ArrayList<>()
        );
        this.users.add(admin);
    }

    public User findByUsername(String username) {
        return users.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    public List<User> getAll() {
        return new ArrayList<>(users);
    }

    public User getById(String id) {
        return users.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void add(User user) {
        users.add(user);
    }

    public void delete(String id) {
        users.removeIf(user -> user.getId().equals(id));
    }

    public void update(User updatedUser) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(updatedUser.getId())) {
                users.set(i, updatedUser);
                return;
            }
        }
    }
}
