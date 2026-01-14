package pl.comp.view;

import javafx.beans.property.adapter.JavaBeanIntegerProperty;
import javafx.beans.property.adapter.JavaBeanIntegerPropertyBuilder;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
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
import sudoku.dao.FileSudokuBoardDao;
import sudoku.exception.SudokuDaoException;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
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
                return change; // allow empty -> 0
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

                try {
                    CellBean field = getCellBean(row, col);
                    JavaBeanIntegerProperty beanProp = JavaBeanIntegerPropertyBuilder
                            .create()
                            .bean(field)
                            .name("value")
                            .build();

                    TextFormatter<Integer> formatter = new TextFormatter<>(
                            zeroAsEmptyConverter, beanProp.get(), filter);
                    formatter.valueProperty().bindBidirectional(beanProp.asObject());
                    textField.setTextFormatter(formatter);

                    if (board.get(row, col) != SudokuBoard.EMPTY) {
                        textField.setEditable(false);
                        textField.setFocusTraversable(false);
                        textField.setStyle("-fx-alignment: center; -fx-opacity: 0.85;");
                    }
                } catch (NoSuchMethodException e) {
                    int value = board.get(row, col);
                    textField.setText(value == SudokuBoard.EMPTY ? "" : Integer.toString(value));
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
            log.info("Board opened from {}", file.getAbsolutePath());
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

    @FXML
    private void onSave() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sudoku Files", "*.sdk", "*.ser", "*.*"));
        File file = chooser.showSaveDialog(getStage());
        if (file == null) {
            return;
        }
        try {
            FileSudokuBoardDao dao = new FileSudokuBoardDao(file.getParent());
            dao.write(file.getName(), board);
            log.info("Board saved to {}", file.getAbsolutePath());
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
}