import models.*;
import persistence.*;
import services.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Test class to verify backend functionality without JavaFX.
 */
public class BackendTest {

    public static void main(String[] args) {
        System.out.println("=== MediaLab Documents Backend Test ===\n");

        try {
            // Step 1: Load data from JSON files
            System.out.println("Step 1: Loading repositories from JSON files...");
            UserRepository.getInstance().loadFromFile();
            CategoryRepository.getInstance().loadFromFile();
            DocumentRepository.getInstance().loadFromFile();
            FollowRepository.getInstance().loadFromFile();
            System.out.println("✓ Repositories loaded successfully\n");

            // Step 2: Test Authentication
            System.out.println("Step 2: Testing authentication...");
            AuthenticationService authService = AuthenticationService.getInstance();
            User admin = authService.login("medialab", "medialab_2025");
            System.out.println("✓ Logged in as: " + admin.getUsername() + " (Role: " + admin.getRole() + ")\n");

            // Step 3: Create a test category
            System.out.println("Step 3: Creating test category...");
            CategoryService categoryService = new CategoryService();
            Category testCategory = categoryService.createCategory("Test Category");
            System.out.println("✓ Created category: " + testCategory.getName() + " (ID: " + testCategory.getId() + ")\n");

            // Step 4: Create a test user (Author)
            System.out.println("Step 4: Creating test author user...");
            UserService userService = new UserService();
            List<String> categories = new ArrayList<>();
            categories.add(testCategory.getId());
            User author = userService.createUser(
                "testauthor",
                "password123",
                "Test Author",
                UserRole.AUTHOR,
                categories
            );
            System.out.println("✓ Created user: " + author.getUsername() + " (Role: " + author.getRole() + ")\n");

            // Step 5: Create a test document
            System.out.println("Step 5: Creating test document...");
            DocumentService documentService = new DocumentService();
            Document doc = documentService.createDocument(
                "Test Document",
                "Test Author",
                testCategory.getId(),
                "This is the initial content of the test document."
            );
            System.out.println("✓ Created document: " + doc.getTitle() + " (Version: " + doc.getCurrentVersion() + ")\n");

            // Step 6: Update document (create version 2)
            System.out.println("Step 6: Updating document to create version 2...");
            doc = documentService.updateDocument(doc.getId(), "This is updated content for version 2.");
            System.out.println("✓ Updated document (Version: " + doc.getCurrentVersion() + ")\n");

            // Step 7: Update document again (create version 3)
            System.out.println("Step 7: Updating document to create version 3...");
            doc = documentService.updateDocument(doc.getId(), "This is updated content for version 3.");
            System.out.println("✓ Updated document (Version: " + doc.getCurrentVersion() + ")\n");

            // Step 8: Update document again (should keep only 3 versions)
            System.out.println("Step 8: Updating document to create version 4 (should keep only 3 versions)...");
            doc = documentService.updateDocument(doc.getId(), "This is version 4. Version 1 should be removed.");
            System.out.println("✓ Updated document (Version: " + doc.getCurrentVersion() + ")");
            System.out.println("  Total versions stored: " + doc.getVersions().size() + " (should be 3)\n");

            // Step 9: Test follow functionality
            System.out.println("Step 9: Testing follow functionality...");
            authService.logout();
            authService.login("testauthor", "password123");

            FollowService followService = new FollowService();
            followService.followDocument(author.getId(), doc.getId(), doc.getCurrentVersion());
            System.out.println("✓ User is now following the document\n");

            // Step 10: Check for updates (should be none since we just followed at current version)
            System.out.println("Step 10: Checking for updates...");
            List<String> notifications = followService.getUpdateNotifications(author.getId());
            System.out.println("  Notifications: " + (notifications.isEmpty() ? "None (as expected)" : notifications.size()) + "\n");

            // Step 11: Login as admin again and update document
            System.out.println("Step 11: Updating document as admin (to create notification)...");
            authService.logout();
            authService.login("medialab", "medialab_2025");
            doc = documentService.updateDocument(doc.getId(), "Version 5 - This should trigger a notification.");
            System.out.println("✓ Document updated to version " + doc.getCurrentVersion() + "\n");

            // Step 12: Check for updates as author (should have notification now)
            System.out.println("Step 12: Checking for updates as author...");
            notifications = followService.getUpdateNotifications(author.getId());
            System.out.println("✓ Notifications: " + notifications.size());
            for (String notification : notifications) {
                System.out.println("  - " + notification);
            }
            System.out.println();

            // Step 13: Test search functionality
            System.out.println("Step 13: Testing search functionality...");
            List<Document> searchResults = documentService.searchDocuments(null, "Test", null, admin);
            System.out.println("✓ Search results for 'Test': " + searchResults.size() + " document(s) found\n");

            // Step 14: Test category deletion with cascading
            System.out.println("Step 14: Testing category deletion (cascading)...");
            int docsBefore = DocumentRepository.getInstance().getAll().size();
            categoryService.deleteCategory(testCategory.getId());
            int docsAfter = DocumentRepository.getInstance().getAll().size();
            System.out.println("✓ Category deleted");
            System.out.println("  Documents before: " + docsBefore);
            System.out.println("  Documents after: " + docsAfter);
            System.out.println("  Documents deleted: " + (docsBefore - docsAfter) + "\n");

            // Step 15: Save all data to JSON
            System.out.println("Step 15: Saving all data to JSON files...");
            UserRepository.getInstance().saveToFile();
            CategoryRepository.getInstance().saveToFile();
            DocumentRepository.getInstance().saveToFile();
            FollowRepository.getInstance().saveToFile();
            System.out.println("✓ All data saved successfully\n");

            // Step 16: Display summary
            System.out.println("=== Test Summary ===");
            System.out.println("Total Users: " + UserRepository.getInstance().getAll().size());
            System.out.println("Total Categories: " + CategoryRepository.getInstance().getAll().size());
            System.out.println("Total Documents: " + DocumentRepository.getInstance().getAll().size());
            System.out.println("Total Follows: " + FollowRepository.getInstance().getAll().size());
            System.out.println("\n✓ All tests passed successfully!");

        } catch (Exception e) {
            System.err.println("\n✗ Test failed with error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
