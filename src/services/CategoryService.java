package services;

import models.Category;
import models.Document;
import persistence.CategoryRepository;
import persistence.DocumentRepository;
import persistence.FollowRepository;

import java.util.List;
import java.util.UUID;

public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final DocumentRepository documentRepository;
    private final FollowRepository followRepository;
    private final AuthenticationService authService;

    public CategoryService() {
        this.categoryRepository = CategoryRepository.getInstance();
        this.documentRepository = DocumentRepository.getInstance();
        this.followRepository = FollowRepository.getInstance();
        this.authService = AuthenticationService.getInstance();
    }

    public Category createCategory(String name) throws Exception {
        if (!authService.isAdmin()) {
            throw new Exception("Only administrators can create categories");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new Exception("Category name cannot be empty");
        }

        if (categoryRepository.getByName(name) != null) {
            throw new Exception("Category with this name already exists");
        }

        Category category = new Category(UUID.randomUUID().toString(), name);
        categoryRepository.add(category);
        return category;
    }

    public void renameCategory(String categoryId, String newName) throws Exception {
        if (!authService.isAdmin()) {
            throw new Exception("Only administrators can rename categories");
        }

        if (newName == null || newName.trim().isEmpty()) {
            throw new Exception("Category name cannot be empty");
        }

        Category category = categoryRepository.getById(categoryId);
        if (category == null) {
            throw new Exception("Category not found");
        }

        Category existing = categoryRepository.getByName(newName);
        if (existing != null && !existing.getId().equals(categoryId)) {
            throw new Exception("Another category with this name already exists");
        }

        category.setName(newName);
        categoryRepository.update(category);
    }

    public void deleteCategory(String categoryId) throws Exception {
        if (!authService.isAdmin()) {
            throw new Exception("Only administrators can delete categories");
        }

        Category category = categoryRepository.getById(categoryId);
        if (category == null) {
            throw new Exception("Category not found");
        }

        List<Document> documentsInCategory = documentRepository.getByCategory(categoryId);
        for (Document document : documentsInCategory) {
            followRepository.removeFollowsForDocument(document.getId());
            documentRepository.delete(document.getId());
        }

        categoryRepository.delete(categoryId);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.getAll();
    }

    public Category getCategoryById(String id) {
        return categoryRepository.getById(id);
    }
}
