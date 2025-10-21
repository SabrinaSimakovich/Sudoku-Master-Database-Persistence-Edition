package sudoku;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SudokuBoardTest {

    @Test
    void testSolveGame_Correctness() {
        SudokuBoard sudokuBoard = new SudokuBoard(new BacktrackingSudokuSolver());
        assertTrue(sudokuBoard.solveGame());



        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            assertTrue(isSetValid(getRow(sudokuBoard, i)), "Duplicate found in row " + i);
        }


        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            assertTrue(isSetValid(getColumn(sudokuBoard, i)), "Duplicate found in column " + i);
        }


        for (int row = 0; row < SudokuBoard.SIZE; row += 3) {
            for (int col = 0; col < SudokuBoard.SIZE; col += 3) {
                assertTrue(isSetValid(getBox(sudokuBoard, row, col)),
                        "Duplicate found in box starting at (" + row + "," + col + ")");
            }
        }
    }

    @Test
    void testSolveGame_GeneratesDifferentBoards() {
        SudokuBoard board1 = new SudokuBoard(new BacktrackingSudokuSolver());
        assertTrue(board1.solveGame());

        SudokuBoard board2 = new SudokuBoard(new BacktrackingSudokuSolver());
        assertTrue(board2.solveGame());


        boolean areDifferent = false;
        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            for (int j = 0; j < SudokuBoard.SIZE; j++) {
                if (board1.get(i, j) != board2.get(i, j)) {
                    areDifferent = true;
                    break;
                }
            }
            if (areDifferent) {
                break;
            }
        }
        assertTrue(areDifferent, "Two calls to fillBoard produced the same board.");
    }

    private int[] getRow(SudokuBoard board, int rowIndex) {
        int[] row = new int[SudokuBoard.SIZE];
        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            row[i] = board.get(rowIndex, i);
        }
        return row;
    }

    private int[] getColumn(SudokuBoard board, int colIndex) {
        int[] column = new int[SudokuBoard.SIZE];
        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            column[i] = board.get(i, colIndex);
        }
        return column;
    }

    private int[] getBox(SudokuBoard board, int startRow, int startCol) {
        int[] box = new int[SudokuBoard.SIZE];
        int index = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                box[index++] = board.get(startRow + row, startCol + col);
            }
        }
        return box;
    }

    private boolean isSetValid(int[] set) {
        Set<Integer> seenNumbers = new HashSet<>();
        for (int number : set) {
            if (number == 0 || !seenNumbers.add(number)) {
                return false;
            }
        }
        return true;
    }
}
