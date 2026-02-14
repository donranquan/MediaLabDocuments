package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import models.Follow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FollowRepository {
    private static FollowRepository instance;
    private static final String FILE_PATH = "medialab/follows.json";
    private List<Follow> follows;
    private final Gson gson;

    private FollowRepository() {
        this.follows = new ArrayList<>();
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    public static FollowRepository getInstance() {
        if (instance == null) {
            instance = new FollowRepository();
        }
        return instance;
    }

    public void loadFromFile() {
        try {
            Path path = Paths.get(FILE_PATH);
            if (!Files.exists(path)) {
                this.follows = new ArrayList<>();
                return;
            }

            String json = new String(Files.readAllBytes(path));
            if (json.trim().isEmpty()) {
                this.follows = new ArrayList<>();
                return;
            }

            Map<String, List<Follow>> data = gson.fromJson(json, new TypeToken<Map<String, List<Follow>>>() {}.getType());
            if (data != null && data.containsKey("follows")) {
                this.follows = data.get("follows");
            }
        } catch (IOException e) {
            System.err.println("Error loading follows: " + e.getMessage());
            this.follows = new ArrayList<>();
        }
    }

    public void saveToFile() {
        try {
            Path path = Paths.get(FILE_PATH);
            Files.createDirectories(path.getParent());

            Map<String, List<Follow>> data = new HashMap<>();
            data.put("follows", follows);

            String json = gson.toJson(data);
            Files.write(path, json.getBytes());
        } catch (IOException e) {
            System.err.println("Error saving follows: " + e.getMessage());
        }
    }

    public List<Follow> getFollowsByUser(String userId) {
        return follows.stream()
                .filter(follow -> follow.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public Follow getFollow(String userId, String documentId) {
        return follows.stream()
                .filter(follow -> follow.getUserId().equals(userId) && follow.getDocumentId().equals(documentId))
                .findFirst()
                .orElse(null);
    }

    public void addFollow(Follow follow) {
        Follow existing = getFollow(follow.getUserId(), follow.getDocumentId());
        if (existing == null) {
            follows.add(follow);
        }
    }

    public void removeFollow(String userId, String documentId) {
        follows.removeIf(follow -> follow.getUserId().equals(userId) && follow.getDocumentId().equals(documentId));
    }

    public void removeFollowsForDocument(String documentId) {
        follows.removeIf(follow -> follow.getDocumentId().equals(documentId));
    }

    public void updateLastSeenVersion(String userId, String documentId, int version) {
        Follow follow = getFollow(userId, documentId);
        if (follow != null) {
            follow.setLastSeenVersion(version);
        }
    }

    public List<Follow> getAll() {
        return new ArrayList<>(follows);
    }
}
