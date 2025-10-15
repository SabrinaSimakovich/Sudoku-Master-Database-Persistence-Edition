package pl.comp.view;

import javafx.beans.property.adapter.JavaBeanIntegerProperty;
import javafx.beans.property.adapter.JavaBeanIntegerPropertyBuilder;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.view.i18n.ResourceManager;
import sudoku.SudokuBoard;
import sudoku.dao.Dao;
import sudoku.dao.FileSudokuBoardDao;
import sudoku.dao.SudokuBoardDaoFactory;
import sudoku.exception.SudokuDaoException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;

public class BoardController {
    private static final Logger log = LoggerFactory.getLogger(BoardController.class);

    @FXML
    private GridPane boardGrid;

    private SudokuBoard board;

    public void setBoard(SudokuBoard board) {
        this.board = board;
        populateGrid();
    }

    private void populateGrid() {
        boardGrid.getChildren().clear();

        StringConverter<Integer> zeroAsEmptyConverter = new StringConverter<>() {
            @Override
            public String toString(Integer value) {
                if (value == null || value == SudokuBoard.EMPTY) {
                    return "";
                }
                return Integer.toString(value);
            }

            @Override
            public Integer fromString(String string) {
                if (string == null || string.isBlank()) {
                    return SudokuBoard.EMPTY;
                }
                return Integer.parseInt(string.trim());
            }
        };

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty()) {
                return change;
            }
            if (newText.length() == 1
                    && (newText.charAt(0) == ' ' || (newText.charAt(0) >= '1' && newText.charAt(0) <= '9'))) {
                return change;
            }
            return null;
        };

        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                TextField textField = new TextField();
                textField.setFont(Font.font(20));
                textField.setPrefSize(50, 50);
                textField.setStyle("-fx-alignment: center;");

                int initialValue = board.get(row, col);

                CellBean cellBean = getCellBean(row, col);

                try {
                    JavaBeanIntegerProperty beanProp = JavaBeanIntegerPropertyBuilder
                            .create()
                            .bean(cellBean)
                            .name("value")
                            .build();

                    TextFormatter<Integer> formatter = new TextFormatter<>(
                            zeroAsEmptyConverter, beanProp.get(), filter);
                    formatter.valueProperty().bindBidirectional(beanProp.asObject());
                    textField.setTextFormatter(formatter);

                    if (initialValue != SudokuBoard.EMPTY) {
                        textField.setEditable(false);
                        textField.setFocusTraversable(false);
                        textField.setStyle("-fx-alignment: center; -fx-opacity: 0.85;");
                    }
                } catch (NoSuchMethodException e) {
                    textField.setText(initialValue == SudokuBoard.EMPTY ? "" : Integer.toString(initialValue));
                }

                boardGrid.add(textField, col, row);
            }
        }
    }

    private CellBean getCellBean(int row, int col) {
        return new CellBean(board, row, col);
    }

    public static class CellBean {
        private final SudokuBoard board;
        private final int row;
        private final int col;

        public CellBean(SudokuBoard board, int row, int col) {
            this.board = board;
            this.row = row;
            this.col = col;
        }

        public int getValue() {
            return board.get(row, col);
        }

        public void setValue(int newValue) {
            board.set(row, col, newValue);
        }
    }


    @FXML
    private void onOpen() {
        Optional<String> storageType = showStorageTypeDialog();
        if (storageType.isEmpty()) {
            return;
        }

        if ("file".equals(storageType.get())) {
            openFromFile();
        } else {
            openFromDatabase();
        }
    }

    private void openFromFile() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sudoku Files", "*.sdk", "*.ser", "*.*"));
        File file = chooser.showOpenDialog(getStage());
        if (file == null) {
            return;
        }
        try {
            FileSudokuBoardDao dao = new FileSudokuBoardDao(file.getParent());
            SudokuBoard loaded = dao.read(file.getName());
            this.board = loaded;
            populateGrid();
            log.info("Board opened from file: {}", file.getAbsolutePath());
        } catch (SudokuDaoException ex) {
            log.error("Open failed: {}", file.getAbsolutePath(), ex);
            var ui = ResourceManager.get().ui();
            showError(ui.getString("error.open").replace("{0}", file.getName()));
        } catch (Exception ex) {
            log.error("Unexpected error on open", ex);
            var ui = ResourceManager.get().ui();
            showError(ui.getString("error.unexpected"));
        }
    }

    private void openFromDatabase() {
        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getJdbcDao()) {
            List<String> boardNames = dao.names();
            if (boardNames.isEmpty()) {
                var ui = ResourceManager.get().ui();
                showError(ui.getString("error.no.boards"));
                return;
            }

            Optional<String> selectedBoard = showBoardSelectionDialog(boardNames);
            if (selectedBoard.isEmpty()) {
                return;
            }

            SudokuBoard loaded = dao.read(selectedBoard.get());
            this.board = loaded;
            populateGrid();
            log.info("Board opened from database: {}", selectedBoard.get());
        } catch (SudokuDaoException ex) {
            log.error("Open from database failed", ex);
            var ui = ResourceManager.get().ui();
            showError(ui.getString("error.open.database"));
        } catch (Exception ex) {
            log.error("Unexpected error on database open", ex);
            var ui = ResourceManager.get().ui();
            showError(ui.getString("error.unexpected"));
        }
    }

    @FXML
    private void onSave() {
        Optional<String> storageType = showStorageTypeDialog();
        if (storageType.isEmpty()) {
            return;
        }

        if ("file".equals(storageType.get())) {
            saveToFile();
        } else {
            saveToDatabase();
        }
    }

    private void saveToFile() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sudoku Files", "*.sdk", "*.ser", "*.*"));
        File file = chooser.showSaveDialog(getStage());
        if (file == null) {
            return;
        }
        try {
            FileSudokuBoardDao dao = new FileSudokuBoardDao(file.getParent());
            dao.write(file.getName(), board);
            log.info("Board saved to file: {}", file.getAbsolutePath());
        } catch (SudokuDaoException ex) {
            log.error("Save failed: {}", file.getAbsolutePath(), ex);
            var ui = ResourceManager.get().ui();
            showError(ui.getString("error.save").replace("{0}", file.getName()));
        } catch (Exception ex) {
            log.error("Unexpected error on save", ex);
            var ui = ResourceManager.get().ui();
            showError(ui.getString("error.unexpected"));
        }
    }

    private void saveToDatabase() {
        Optional<String> boardName = showBoardNameDialog();
        if (boardName.isEmpty()) {
            return;
        }

        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getJdbcDao()) {
            dao.write(boardName.get(), board);
            log.info("Board saved to database: {}", boardName.get());
            var ui = ResourceManager.get().ui();
            showInfo(ui.getString("success.save.database").replace("{0}", boardName.get()));
        } catch (SudokuDaoException ex) {
            log.error("Save to database failed", ex);
            var ui = ResourceManager.get().ui();
            showError(ui.getString("error.save.database"));
        } catch (Exception ex) {
            log.error("Unexpected error on database save", ex);
            var ui = ResourceManager.get().ui();
            showError(ui.getString("error.unexpected"));
        }
    }

    @FXML
    private void switchToPolish() {
        switchLocale(new Locale("pl", "PL"));
    }

    @FXML
    private void switchToEnglish() {
        switchLocale(Locale.ENGLISH);
    }

    private void switchLocale(Locale locale) {
        ResourceManager.get().setLocale(locale);
        reloadView();
    }

    private void reloadView() {
        try {
            ResourceBundle bundle = ResourceManager.get().ui();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pl/comp/view/Board.fxml"), bundle);
            Parent root = loader.load();
            BoardController controller = loader.getController();
            controller.setBoard(this.board);
            Stage stage = getStage();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            log.error("Reload view failed", e);
            showError(ResourceManager.get().ui().getString("error.unexpected"));
        }
    }

    private Stage getStage() {
        return (Stage) boardGrid.getScene().getWindow();
    }

    @FXML
    private void onAbout() {
        ResourceBundle uiBundle = ResourceManager.get().ui();
        ResourceBundle authorsBundle = ResourceManager.get().authors();
        Object authorsObj = authorsBundle.getObject("authors");
        String content;
        if (authorsObj instanceof String[]) {
            String[] arr = (String[]) authorsObj;
            content = String.join("\n", arr);
        } else {
            content = authorsObj.toString();
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION, content, ButtonType.OK);
        alert.setTitle(uiBundle.getString("about.title"));
        alert.setHeaderText(uiBundle.getString("about.header"));
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * Shows a dialog to choose between file and database storage.
     *
     * @return Optional containing "file" or "database", or empty if cancelled
     */
    private Optional<String> showStorageTypeDialog() {
        var ui = ResourceManager.get().ui();

        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        dialog.setTitle(ui.getString("storage.type.title"));
        dialog.setHeaderText(ui.getString("storage.type.header"));
        dialog.setContentText(ui.getString("storage.type.message"));

        ButtonType fileButton = new ButtonType(ui.getString("storage.file"));
        ButtonType databaseButton = new ButtonType(ui.getString("storage.database"));
        ButtonType cancelButton = ButtonType.CANCEL;

        dialog.getButtonTypes().setAll(fileButton, databaseButton, cancelButton);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent()) {
            if (result.get() == fileButton) {
                return Optional.of("file");
            } else if (result.get() == databaseButton) {
                return Optional.of("database");
            }
        }
        return Optional.empty();
    }

    /**
     * Shows a dialog to select a board from the database.
     *
     * @param boardNames list of available board names
     * @return Optional containing selected board name, or empty if cancelled
     */
    private Optional<String> showBoardSelectionDialog(List<String> boardNames) {
        var ui = ResourceManager.get().ui();

        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        dialog.setTitle(ui.getString("board.select.title"));
        dialog.setHeaderText(ui.getString("board.select.header"));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        Label label = new Label(ui.getString("board.select.label"));
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(boardNames);
        if (!boardNames.isEmpty()) {
            comboBox.getSelectionModel().selectFirst();
        }

        grid.add(label, 0, 0);
        grid.add(comboBox, 1, 0);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            return Optional.of(comboBox.getSelectionModel().getSelectedItem());
        }
        return Optional.empty();
    }

    /**
     * Shows a dialog to enter a board name for saving to database.
     *
     * @return Optional containing entered board name, or empty if cancelled
     */
    private Optional<String> showBoardNameDialog() {
        var ui = ResourceManager.get().ui();

        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        dialog.setTitle(ui.getString("board.name.title"));
        dialog.setHeaderText(ui.getString("board.name.header"));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        Label label = new Label(ui.getString("board.name.label"));
        TextField textField = new TextField();
        textField.setPromptText(ui.getString("board.name.prompt"));

        grid.add(label, 0, 0);
        grid.add(textField, 1, 0);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String name = textField.getText().trim();
            if (!name.isEmpty()) {
                return Optional.of(name);
            }
        }
        return Optional.empty();
    }
}
