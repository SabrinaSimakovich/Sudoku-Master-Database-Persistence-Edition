package pl.comp.view.i18n;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;


public final class ResourceManager {
    private static final ResourceManager INSTANCE = new ResourceManager();

    private Locale locale = Locale.getDefault();
    private ResourceBundle uiBundle = loadBundle("pl.comp.view.messages", locale);

    private ResourceManager() {
    }

    public static ResourceManager get() {
        return INSTANCE;
    }

    public Locale getLocale() {
        return locale;
    }

    public void setLocale(Locale locale) {
        if (locale == null) {
            return;
        }
        this.locale = locale;
        this.uiBundle = loadBundle("pl.comp.view.messages", locale);
    }

    public ResourceBundle ui() {
        return uiBundle;
    }

    public ResourceBundle authors() {
        return loadBundle("pl.comp.view.resources.Authors", locale);
    }

    private ResourceBundle loadBundle(String baseName, Locale loc) {
        try {
            return ResourceBundle.getBundle(baseName, loc);
        } catch (MissingResourceException ex) {
            return ResourceBundle.getBundle(baseName, Locale.ENGLISH);
        }
    }

    /**
     *  Komentarz wygenerowany za pomocą Junie.
     * Reloads an FXML view into a Stage using the current bundle.
     *
     * @param stage                 the stage to reload
     * @param fxmlUrl               the URL of the FXML file
     * @param controllerInitializer a consumer to initialize the controller
     * @throws IOException if the FXML file cannot be loaded
     */
    public void reload(Stage stage, URL fxmlUrl, Object controllerInitializer) throws IOException {
        FXMLLoader loader = new FXMLLoader(fxmlUrl, ui());
        Parent root = loader.load();
        if (controllerInitializer instanceof ControllerConsumer consumer) {
            consumer.accept(loader.getController());
        }
        stage.setScene(new Scene(root));
    }

    @FunctionalInterface
    public interface ControllerConsumer {
        void accept(Object controller);
    }
}
