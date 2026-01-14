package pl.comp.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.view.exception.SudokuUiException;
import pl.comp.view.i18n.ResourceManager;
import sudoku.BacktrackingSudokuSolver;
import sudoku.SudokuBoard;

import java.io.IOException;
import java.util.ResourceBundle;

public class MainController {
    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    @FXML
    private ComboBox<Difficulty> difficultyComboBox;

    @FXML
    public void initialize() {
        difficultyComboBox.getItems().setAll(Difficulty.values());
        difficultyComboBox.setValue(Difficulty.MEDIUM);
    }

    @FXML
    private void startGame() {
        Difficulty selectedDifficulty = difficultyComboBox.getValue();
        if (selectedDifficulty == null) {
            return;
        }

        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        selectedDifficulty.prepare(board);

        try {
            ResourceBundle bundle = ResourceManager.get().ui();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pl/comp/view/Board.fxml"), bundle);
            Parent root = loader.load();

            BoardController boardController = loader.getController();
            boardController.setBoard(board);

            Stage stage = new Stage();
            stage.setTitle(bundle.getString("title.board"));
            stage.setScene(new Scene(root));
            stage.show();
            log.info("Game started with difficulty: {}", selectedDifficulty);

        } catch (IOException e) {
            log.error("Failed to start game", e);
            throw new SudokuUiException(e, "error.unexpected");
        }
    }
}