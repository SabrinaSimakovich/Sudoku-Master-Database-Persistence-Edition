package pl.comp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.view.i18n.ResourceManager;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;

/**
 * Main application class for the Sudoku game.
 */
public class App extends Application {
    private static final Logger log = LoggerFactory.getLogger(App.class);

    @Override
    public void start(Stage primaryStage) throws IOException {
        if (Locale.getDefault().getLanguage().equals("ru")) {
            ResourceManager.get().setLocale(new Locale("pl", "PL"));
        } else {
            ResourceManager.get().setLocale(Locale.getDefault());
        }

        var bundle = ResourceManager.get().ui();
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(getClass().getResource("/pl/comp/view/Main.fxml")),
                bundle
        );
        Parent root = loader.load();
        primaryStage.setTitle(bundle.getString("title.app"));
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
        log.info("Application started with locale {}", ResourceManager.get().getLocale());
    }

    /**
     * Main method to launch the application.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}