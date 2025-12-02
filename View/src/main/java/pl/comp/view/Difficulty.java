package pl.comp.view;

import sudoku.SudokuBoard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public enum Difficulty {
    EASY(45),
    MEDIUM(35),
    HARD(25);

    private final int fieldsToLeave;

    Difficulty(int fieldsToLeave) {
        this.fieldsToLeave = fieldsToLeave;
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Prepares the board by solving it and then removing a number of fields
     * according to the selected difficulty level.
     *
     * @param board The Sudoku board to prepare.
     */
    public void prepare(SudokuBoard board) {
        board.solveGame(); // First, get a fully solved board

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < SudokuBoard.SIZE * SudokuBoard.SIZE; i++) {
            indices.add(i);
        }
        Collections.shuffle(indices);

        int fieldsToRemove = (SudokuBoard.SIZE * SudokuBoard.SIZE) - this.fieldsToLeave;
        for (int i = 0; i < fieldsToRemove; i++) {
            int index = indices.get(i);
            int row = index / SudokuBoard.SIZE;
            int col = index % SudokuBoard.SIZE;
            board.set(row, col, SudokuBoard.EMPTY);
        }
    }
}