package sudoku;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * SudokuBoard is a data model for a 9x9 Sudoku grid.
 * It allows setting and getting values and validating placements/board state.
 * Solving is delegated to a SudokuSolver injected via the constructor
 * (Dependency Injection), and exposed through solveGame().
 */
public class SudokuBoard {
    public static final int SIZE = 9;
    public static final int EMPTY = 0;
    private static final int BOX_SIZE = 3;

    private final int[][] board;
    private final SudokuSolver solver;

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Creates an empty 9x9 board with the provided solver.
     *
     * @param solver the Sudoku solver to use for solving this board
     */
    public SudokuBoard(SudokuSolver solver) {
        this.solver = solver;
        this.board = new int[SIZE][SIZE];
    }



    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Delegates solving to the injected SudokuSolver implementation.
     * Board is modified in-place.
     *
     * @return true if the board has been solved, false otherwise
     */
    public boolean solveGame() {
        return solver.solve(this);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Clears the board (sets all cells to EMPTY).
     */
    public void clear() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c] = EMPTY;
            }
        }
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Sets a value at the given cell.
     *
     * @param row zero-based row index in range [0, SIZE)
     * @param col zero-based column index in range [0, SIZE)
     * @param value value to set in range [0, SIZE]; 0 denotes EMPTY
     * @throws IllegalArgumentException if indexes or value are out of range
     */
    public void set(int row, int col, int value) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IllegalArgumentException("Invalid row or column");
        }
        if (value < 0 || value > SIZE) {
            throw new IllegalArgumentException("Invalid cell value");
        }
        board[row][col] = value;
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

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Checks whether placing the given number at (row, col) is valid,
     * according to Sudoku rules (no duplicates in the same row, column, or box).
     *
     * @param row zero-based row index
     * @param col zero-based column index
     * @param number number to place (1..9)
     * @return true if placement is valid, false otherwise
     */
    public boolean isValidPlacement(int row, int col, int number) {
        return !isInRow(row, number) && !isInCol(col, number) && !isInBox(row, col, number);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Checks whether the entire board state is valid (no conflicts for filled cells).
     *
     * @return true if the current board configuration is valid
     */
    public boolean isBoardValid() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int val = board[r][c];
                if (val != EMPTY) {
                    board[r][c] = EMPTY;
                    boolean ok = isValidPlacement(r, c, val);
                    board[r][c] = val;
                    if (!ok) {
                        return false;
                    }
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
}
