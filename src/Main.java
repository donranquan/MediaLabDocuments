import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import persistence.*;
import services.*;

/**
 * Main entry point for the MediaLab Documents System.
 *
 * This JavaFX application provides a desktop document management system
 * with role-based access control for the NTUA "Τεχνολογία Πολυμέσων" course.
 *
 * @author MediaLab Team
 * @version 1.0
 */
public class Main extends Application {

    private static final String APP_TITLE = "MediaLab Documents";
    private static final int WINDOW_WIDTH = 1000;
    private static final int WINDOW_HEIGHT = 700;

    /**
     * Starts the JavaFX application and loads the login screen.
     *
     * @param primaryStage The primary stage for this application
     * @throws Exception If FXML loading fails
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load all data from JSON files on startup
        loadApplicationData();

        // Load login screen FXML
        Parent root = FXMLLoader.load(getClass().getResource("ui/fxml/login.fxml"));

        // Configure primary stage
        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        primaryStage.setResizable(false);

        // Save all data on application close
        primaryStage.setOnCloseRequest(event -> {
            saveApplicationData();
        });

        primaryStage.show();
    }

    /**
     * Loads all application data from JSON files in the medialab directory.
     * This method is called once during application startup.
     */
    private void loadApplicationData() {
        System.out.println("Loading application data from JSON files...");

        UserRepository.getInstance().loadFromFile();
        CategoryRepository.getInstance().loadFromFile();
        DocumentRepository.getInstance().loadFromFile();
        FollowRepository.getInstance().loadFromFile();

        System.out.println("Data loading complete.");
    }

    /**
     * Saves all application data to JSON files in the medialab directory.
     * This method is called once when the application exits.
     */
    private void saveApplicationData() {
        System.out.println("Saving application data to JSON files...");

        UserRepository.getInstance().saveToFile();
        CategoryRepository.getInstance().saveToFile();
        DocumentRepository.getInstance().saveToFile();
        FollowRepository.getInstance().saveToFile();

        System.out.println("Data saved successfully.");
    }

    /**
     * Main method - launches the JavaFX application.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
