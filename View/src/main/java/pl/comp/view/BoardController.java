package pl.comp.view;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import sudoku.SudokuBoard;

public class BoardController {

    @FXML
    private GridPane boardGrid;

    private SudokuBoard board;

    public void setBoard(SudokuBoard board) {
        this.board = board;
        populateGrid();
    }

    private void populateGrid() {
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                TextField textField = new TextField();
                textField.setFont(Font.font(20));
                textField.setPrefSize(50, 50);
                textField.setStyle("-fx-alignment: center;");

                int value = board.get(row, col);
                if (value != SudokuBoard.EMPTY) {
                    textField.setText(String.valueOf(value));
                    textField.setEditable(false);
                }

                boardGrid.add(textField, col, row);
            }
        }
    }
}