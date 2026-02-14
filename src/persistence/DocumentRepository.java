package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import models.Document;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DocumentRepository {
    private static DocumentRepository instance;
    private static final String FILE_PATH = "medialab/documents.json";
    private List<Document> documents;
    private final Gson gson;

    private DocumentRepository() {
        this.documents = new ArrayList<>();
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    public static DocumentRepository getInstance() {
        if (instance == null) {
            instance = new DocumentRepository();
        }
        return instance;
    }

    public void loadFromFile() {
        try {
            Path path = Paths.get(FILE_PATH);
            if (!Files.exists(path)) {
                this.documents = new ArrayList<>();
                return;
            }

            String json = new String(Files.readAllBytes(path));
            if (json.trim().isEmpty()) {
                this.documents = new ArrayList<>();
                return;
            }

            Map<String, List<Document>> data = gson.fromJson(json, new TypeToken<Map<String, List<Document>>>() {}.getType());
            if (data != null && data.containsKey("documents")) {
                this.documents = data.get("documents");
            }
        } catch (IOException e) {
            System.err.println("Error loading documents: " + e.getMessage());
            this.documents = new ArrayList<>();
        }
    }

    public void saveToFile() {
        try {
            Path path = Paths.get(FILE_PATH);
            Files.createDirectories(path.getParent());

            Map<String, List<Document>> data = new HashMap<>();
            data.put("documents", documents);

            String json = gson.toJson(data);
            Files.write(path, json.getBytes());
        } catch (IOException e) {
            System.err.println("Error saving documents: " + e.getMessage());
        }
    }

    public List<Document> getAll() {
        return new ArrayList<>(documents);
    }

    public Document getById(String id) {
        return documents.stream()
                .filter(document -> document.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Document> getByCategory(String categoryId) {
        return documents.stream()
                .filter(document -> document.getCategoryId().equals(categoryId))
                .collect(Collectors.toList());
    }

    public List<Document> search(String categoryId, String title, String author) {
        return documents.stream()
                .filter(doc -> {
                    if (categoryId != null && !categoryId.isEmpty() && !doc.getCategoryId().equals(categoryId)) {
                        return false;
                    }
                    if (title != null && !title.isEmpty() && !doc.getTitle().toLowerCase().contains(title.toLowerCase())) {
                        return false;
                    }
                    if (author != null && !author.isEmpty() && !doc.getAuthorName().toLowerCase().contains(author.toLowerCase())) {
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public void add(Document document) {
        documents.add(document);
    }

    public void delete(String id) {
        documents.removeIf(document -> document.getId().equals(id));
    }

    public void update(Document updatedDocument) {
        for (int i = 0; i < documents.size(); i++) {
            if (documents.get(i).getId().equals(updatedDocument.getId())) {
                documents.set(i, updatedDocument);
                return;
            }
        }
    }
}
