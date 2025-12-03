package pl.comp.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import sudoku.BacktrackingSudokuSolver;
import sudoku.SudokuBoard;

import java.io.IOException;

public class MainController {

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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Board.fxml"));
            Parent root = loader.load();

            BoardController boardController = loader.getController();
            boardController.setBoard(board);

            Stage stage = new Stage();
            stage.setTitle("Sudoku Game");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();



        }
    }
}