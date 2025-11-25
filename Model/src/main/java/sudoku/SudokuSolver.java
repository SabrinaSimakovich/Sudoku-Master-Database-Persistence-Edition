package sudoku;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Interface for Sudoku solving algorithms.
 * Implementations should fill the provided SudokuBoard with a valid solution.
 */
public interface SudokuSolver {
    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Solves the given Sudoku board in-place.
     * Implementations may clear the board before solving to generate a full solution.
     *
     * @param board the Sudoku board to solve (modified in-place)
     * @return true if a solution was found, false otherwise
     */
    boolean solve(SudokuBoard board);
}
