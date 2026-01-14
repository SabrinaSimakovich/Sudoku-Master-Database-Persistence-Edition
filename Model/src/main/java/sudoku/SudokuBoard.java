package sudoku;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sudoku.exception.SudokuValidationException;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Represents the 9x9 Sudoku game board.
 */
public class SudokuBoard implements Serializable, Cloneable {
    private static final Logger log = LoggerFactory.getLogger(SudokuBoard.class);
    public static final int SIZE = 9;
    public static final int EMPTY = 0;
    private static final int BOX_SIZE = 3;

    private final SudokuField[][] board;
    private final transient SudokuSolver solver;

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Creates an empty 9x9 board with the provided solver.
     *
     * @param solver the Sudoku solver to use for solving this board
     */
    public SudokuBoard(SudokuSolver solver) {
        this.solver = solver;
        this.board = new SudokuField[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c] = new SudokuField();
            }
        }
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Private copy constructor for deep cloning.
     * @param source The SudokuBoard to copy.
     */
    private SudokuBoard(SudokuBoard source) {
        this.solver = source.solver;
        this.board = new SudokuField[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                this.board[i][j] = source.board[i][j].clone();
            }
        }
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Delegates solving to the injected SudokuSolver implementation.
     *
     * @return true if the board has been solved, false otherwise
     */
    public boolean solveGame() {
        return solver.solve(this);
    }

    /**
     * Clears the board (sets all cells to EMPTY).
     */
    public void clear() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c].setValue(EMPTY);
            }
        }
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Sets a value at the given cell.
     *
     * @param row   zero-based row index
     * @param col   zero-based column index
     * @param value value to set
     * @throws SudokuValidationException if indexes or value are out of range
     */
    public void set(int row, int col, int value) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            log.error("Invalid board coordinates: row={}, col={}", row, col);
            throw new SudokuValidationException("board.invalid.index", row, col);
        }
        if (value < 0 || value > SIZE) {
            log.error("Invalid cell value: {}", value);
            throw new SudokuValidationException("board.invalid.value", value);
        }
        board[row][col].setValue(value);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Returns the value stored at the given coordinates.
     *
     * @param row zero-based row index
     * @param col zero-based column index
     * @return value at (row, col)
     * @throws SudokuValidationException if row or col is out of bounds
     */
    public int get(int row, int col) {
        if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
            return board[row][col].getValue();
        }
        log.error("Invalid board coordinates: row={}, col={}", row, col);
        throw new SudokuValidationException("board.invalid.index", row, col);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Checks whether placing the given number at (row, col) is valid.
     *
     * @param row    zero-based row index
     * @param col    zero-based column index
     * @param number number to place (1..9)
     * @return true if placement is valid, false otherwise
     */
    public boolean isValidPlacement(int row, int col, int number) {
        return !isInRow(row, number) && !isInCol(col, number) && !isInBox(row, col, number);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Checks whether the entire board state is valid.
     *
     * @return true if the current board configuration is valid
     */
    public boolean isBoardValid() {
        for (int i = 0; i < SIZE; i++) {
            if (!getRow(i).verify() || !getColumn(i).verify()) {
                return false;
            }
        }
        for (int i = 0; i < BOX_SIZE; i++) {
            for (int j = 0; j < BOX_SIZE; j++) {
                if (!getBox(i, j).verify()) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isInRow(int row, int number) {
        for (int i = 0; i < SIZE; i++) {
            if (board[row][i].getValue() == number) {
                return true;
            }
        }
        return false;
    }

    private boolean isInCol(int col, int number) {
        for (int i = 0; i < SIZE; i++) {
            if (board[i][col].getValue() == number) {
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
                if (board[boxStartRow + i][boxStartCol + j].getValue() == number) {
                    return true;
                }
            }
        }
        return false;
    }

    public SudokuRow getRow(int row) {
        if (row < 0 || row >= SIZE) {
            log.error("Invalid row requested: {}", row);
            throw new SudokuValidationException("board.invalid.row", row);
        }
        return new SudokuRow(Arrays.asList(board[row]));
    }

    public SudokuColumn getColumn(int col) {
        if (col < 0 || col >= SIZE) {
            log.error("Invalid column requested: {}", col);
            throw new SudokuValidationException("board.invalid.col", col);
        }
        SudokuField[] columnFields = new SudokuField[SIZE];
        for (int r = 0; r < SIZE; r++) {
            columnFields[r] = board[r][col];
        }
        return new SudokuColumn(Arrays.asList(columnFields));
    }

    public SudokuBox getBox(int boxRow, int boxCol) {
        if (boxRow < 0 || boxRow >= BOX_SIZE || boxCol < 0 || boxCol >= BOX_SIZE) {
            log.error("Invalid box indices requested: boxRow={}, boxCol={}", boxRow, boxCol);
            throw new SudokuValidationException("board.invalid.box", boxRow, boxCol);
        }
        int startRow = boxRow * BOX_SIZE;
        int startCol = boxCol * BOX_SIZE;
        SudokuField[] boxFields = new SudokuField[SIZE];
        int k = 0;
        for (int i = 0; i < BOX_SIZE; i++) {
            for (int j = 0; j < BOX_SIZE; j++) {
                boxFields[k++] = board[startRow + i][startCol + j];
            }
        }
        return new SudokuBox(Arrays.asList(boxFields));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SudokuBoard that)) {
            return false;
        }
        return new EqualsBuilder()
                .append(board, that.board)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(board)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("board", board)
                .toString();
    }

    @Override
    public SudokuBoard clone() {
        return new SudokuBoard(this);
    }
}