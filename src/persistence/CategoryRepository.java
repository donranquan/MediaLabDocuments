package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import models.Category;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryRepository {
    private static CategoryRepository instance;
    private static final String FILE_PATH = "medialab/categories.json";
    private List<Category> categories;
    private final Gson gson;

    private CategoryRepository() {
        this.categories = new ArrayList<>();
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    public static CategoryRepository getInstance() {
        if (instance == null) {
            instance = new CategoryRepository();
        }
        return instance;
    }

    public void loadFromFile() {
        try {
            Path path = Paths.get(FILE_PATH);
            if (!Files.exists(path)) {
                this.categories = new ArrayList<>();
                return;
            }

            String json = new String(Files.readAllBytes(path));
            if (json.trim().isEmpty()) {
                this.categories = new ArrayList<>();
                return;
            }

            Map<String, List<Category>> data = gson.fromJson(json, new TypeToken<Map<String, List<Category>>>() {}.getType());
            if (data != null && data.containsKey("categories")) {
                this.categories = data.get("categories");
            }
        } catch (IOException e) {
            System.err.println("Error loading categories: " + e.getMessage());
            this.categories = new ArrayList<>();
        }
    }

    public void saveToFile() {
        try {
            Path path = Paths.get(FILE_PATH);
            Files.createDirectories(path.getParent());

            Map<String, List<Category>> data = new HashMap<>();
            data.put("categories", categories);

            String json = gson.toJson(data);
            Files.write(path, json.getBytes());
        } catch (IOException e) {
            System.err.println("Error saving categories: " + e.getMessage());
        }
    }

    public List<Category> getAll() {
        return new ArrayList<>(categories);
    }

    public Category getById(String id) {
        return categories.stream()
                .filter(category -> category.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Category getByName(String name) {
        return categories.stream()
                .filter(category -> category.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public void add(Category category) {
        categories.add(category);
    }

    public void delete(String id) {
        categories.removeIf(category -> category.getId().equals(id));
    }

    public void update(Category updatedCategory) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId().equals(updatedCategory.getId())) {
                categories.set(i, updatedCategory);
                return;
            }
        }
    }
}
