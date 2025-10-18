package sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Komentarz wygenerowany za pomocą Junie.
 * Immutable-size 9x9 Sudoku board with a backtracking-based generator.
 * The board's internal array is never exposed; use get(row, col) to read values.
 */
public class SudokuBoard {
    private final int[][] board;
    public static final int SIZE = 9;
    private static final int BOX_SIZE = 3;
    private static final int EMPTY_CELL = 0;


    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Creates an empty 9x9 Sudoku board.
     */
    public SudokuBoard() {
        this.board = new int[SIZE][SIZE];
    }


    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Fills the board with a complete valid Sudoku solution.
     * If the board already contains values, they are cleared before solving
     * to ensure subsequent calls generate a fresh (randomized) solution.
     */
    public void fillBoard() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c] = EMPTY_CELL;
            }
        }
        solveSudoku();
    }


    private boolean solveSudoku() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == EMPTY_CELL) {
                    List<Integer> numbers = new ArrayList<>();
                    for (int i = 1; i <= SIZE; i++) {
                        numbers.add(i);
                    }
                    Collections.shuffle(numbers);

                    for (int number : numbers) {
                        if (isValid(row, col, number)) {
                            board[row][col] = number;
                            if (solveSudoku()) {
                                return true;
                            } else {
                                board[row][col] = EMPTY_CELL;
                            }
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }


    private boolean isInRow(int row, int number) {
        for (int i = 0; i < SIZE; i++) {
            if (board[row][i] == number) {
                return true;
            }
        }
        return false;
    }


    private boolean isInCol(int col, int number) {
        for (int i = 0; i < SIZE; i++) {
            if (board[i][col] == number) {
                return true;
            }
        }
        return false;
    }


    private boolean isInBox(int row, int col, int number) {
        int boxStartRow = row - row % BOX_SIZE;
        int boxStartCol = col - col % BOX_SIZE;

        for (int i = 0; i < BOX_SIZE; i++) {
            for (int j = 0; j < BOX_SIZE; j++) {
                if (board[boxStartRow + i][boxStartCol + j] == number) {
                    return true;
                }
            }
        }
        return false;
    }


    private boolean isValid(int row, int col, int number) {
        return !isInRow(row, number) && !isInCol(col, number) && !isInBox(row, col, number);
    }


    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Returns the value stored at the given coordinates.
     *
     * @param row zero-based row index in range [0, SIZE)
     * @param col zero-based column index in range [0, SIZE)
     * @return value at (row, col); 0 represents an empty cell
     * @throws IllegalArgumentException if row or col is out of bounds
     */
    public int get(int row, int col) {
        if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
            return board[row][col];
        }
        throw new IllegalArgumentException("Invalid row or column");
    }
}
