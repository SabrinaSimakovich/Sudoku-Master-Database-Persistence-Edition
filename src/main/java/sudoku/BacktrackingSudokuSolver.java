package sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Backtracking-based Sudoku solver implementation.
 * Fills the board with a complete valid Sudoku solution using randomized order of numbers
 * to produce different solutions on later runs.
 */
public class BacktrackingSudokuSolver implements SudokuSolver {

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean solve(SudokuBoard board) {

        board.clear();
        return backtrack(board);
    }

    private boolean backtrack(SudokuBoard board) {
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                if (board.get(row, col) == SudokuBoard.EMPTY) {
                    List<Integer> numbers = randomNumbers();
                    for (int number : numbers) {
                        if (board.isValidPlacement(row, col, number)) {
                            board.set(row, col, number);
                            if (backtrack(board)) {
                                return true;
                            }
                            board.set(row, col, SudokuBoard.EMPTY);
                        }
                    }
                    return false;
                }
            }
        }
        return true; // solved
    }

    private List<Integer> randomNumbers() {
        List<Integer> numbers = new ArrayList<>(SudokuBoard.SIZE);
        for (int i = 1; i <= SudokuBoard.SIZE; i++) {
            numbers.add(i);
        }
        Collections.shuffle(numbers);
        return numbers;
    }
}
