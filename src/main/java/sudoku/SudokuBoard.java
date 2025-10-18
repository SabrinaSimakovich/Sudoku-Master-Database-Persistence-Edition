package sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SudokuBoard {
    private final int[][] board;
    public static final int SIZE = 9;
    private static final int BOX_SIZE = 3;
    private static final int EMPTY_CELL = 0;

    public SudokuBoard() {
        this.board = new int[SIZE][SIZE];
    }

    public void fillBoard() {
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

    public int get(int row, int col) {
        if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
            return board[row][col];
        }
        throw new IllegalArgumentException("Invalid row or column");
    }
}
