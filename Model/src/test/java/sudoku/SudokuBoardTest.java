package sudoku;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sudoku.exception.SudokuValidationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Unit tests for the {@link SudokuBoard} class, focusing on the solving process.
 */
class SudokuBoardTest {

    private SudokuBoard sudokuBoard;

    @BeforeEach
    void setUp() {
        sudokuBoard = new SudokuBoard(new BacktrackingSudokuSolver());
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that the solveGame method produces a valid, non-empty board.
     */
    @Test
    void testSolveGame_Correctness() {
        assertTrue(sudokuBoard.solveGame());

        // Verify that all rows, columns, and boxes are valid
        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            assertTrue(sudokuBoard.getRow(i).verify(), "Duplicate found in row " + i);
            assertTrue(sudokuBoard.getColumn(i).verify(), "Duplicate found in column " + i);
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertTrue(sudokuBoard.getBox(i, j).verify(),
                        "Duplicate found in box at (" + i + "," + j + ")");
            }
        }
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that two separate calls to solveGame produce different Sudoku boards.
     */
    @Test
    void testSolveGame_GeneratesDifferentBoards() {
        SudokuBoard board1 = new SudokuBoard(new BacktrackingSudokuSolver());
        assertTrue(board1.solveGame());

        SudokuBoard board2 = new SudokuBoard(new BacktrackingSudokuSolver());
        assertTrue(board2.solveGame());

        // Check that the two boards are not identical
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

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the set and get methods.
     */
    @Test
    void testSetAndGet() {
        sudokuBoard.set(0, 0, 5);
        assertEquals(5, sudokuBoard.get(0, 0));
        sudokuBoard.set(8, 8, 9);
        assertEquals(9, sudokuBoard.get(8, 8));
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the clear method.
     */
    @Test
    void testClear() {
        sudokuBoard.set(0, 0, 5);
        sudokuBoard.set(4, 4, 1);
        sudokuBoard.set(8, 8, 9);
        sudokuBoard.clear();
        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            for (int j = 0; j < SudokuBoard.SIZE; j++) {
                assertEquals(SudokuBoard.EMPTY, sudokuBoard.get(i, j));
            }
        }
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that getters throw exceptions for invalid indices.
     */
    @Test
    void testGettersWithInvalidIndex() {
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.get(-1, 0));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.get(0, -1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.get(SudokuBoard.SIZE, 0));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.get(0, SudokuBoard.SIZE));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.getRow(-1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.getRow(SudokuBoard.SIZE));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.getColumn(-1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.getColumn(SudokuBoard.SIZE));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.getBox(-1, 0));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.getBox(0, -1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.getBox(3, 0));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.getBox(0, 3));
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that the set method throws exceptions for invalid parameters.
     */
    @Test
    void testSetWithInvalidParameters() {
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.set(-1, 0, 1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.set(0, -1, 1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.set(SudokuBoard.SIZE, 0, 1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.set(0, SudokuBoard.SIZE, 1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.set(0, 0, -1));
        assertThrows(SudokuValidationException.class, () -> sudokuBoard.set(0, 0, SudokuBoard.SIZE + 1));
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the isValidPlacement method.
     */
    @Test
    void testIsValidPlacement() {
        // Row check
        sudokuBoard.set(0, 0, 5);
        assertFalse(sudokuBoard.isValidPlacement(0, 1, 5));

        // Column check
        sudokuBoard.set(1, 0, 6);
        assertFalse(sudokuBoard.isValidPlacement(2, 0, 6));

        // Box check
        sudokuBoard.set(1, 1, 7);
        assertFalse(sudokuBoard.isValidPlacement(2, 2, 7));

        // Valid placement
        assertTrue(sudokuBoard.isValidPlacement(0, 1, 1));
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the isBoardValid method.
     */
    @Test
    void testIsBoardValid() {
        assertTrue(sudokuBoard.isBoardValid()); // Empty board is valid
        // Invalid row
        sudokuBoard.set(0, 0, 5);
        sudokuBoard.set(0, 8, 5);
        assertFalse(sudokuBoard.isBoardValid());
        sudokuBoard.clear();

        // Invalid column
        sudokuBoard.set(0, 0, 5);
        sudokuBoard.set(8, 0, 5);
        assertFalse(sudokuBoard.isBoardValid());
        sudokuBoard.clear();

        // Invalid box
        sudokuBoard.set(0, 0, 5);
        sudokuBoard.set(1, 1, 5);
        assertFalse(sudokuBoard.isBoardValid());
        sudokuBoard.clear();

        // Valid board
        sudokuBoard.solveGame();
        assertTrue(sudokuBoard.isBoardValid());
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that the solver returns false for an unsolvable board.
     */
    @Test
    void testUnsolvableBoard() {
        // Create an unsolvable board
        sudokuBoard.set(0, 0, 1);
        sudokuBoard.set(0, 1, 2);
        sudokuBoard.set(0, 2, 3);
        sudokuBoard.set(1, 0, 4);
        sudokuBoard.set(1, 1, 5);
        sudokuBoard.set(1, 2, 6);
        sudokuBoard.set(2, 0, 7);
        sudokuBoard.set(2, 1, 8);
        sudokuBoard.set(2, 2, 1);

        SudokuSolver solver = new BacktrackingSudokuSolver();
        assertFalse(solver.solve(sudokuBoard));
    }

    @Test
    void testEqualsAndHashCodeConsistency() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board1 = new SudokuBoard(solver);
        SudokuBoard board2 = new SudokuBoard(solver);

        assertEquals(board1, board2);
        assertEquals(board1.hashCode(), board2.hashCode());

        board1.set(0, 0, 5);
        assertNotEquals(board1, board2);
        assertNotEquals(board1.hashCode(), board2.hashCode());

        board2.set(0, 0, 5);
        assertEquals(board1, board2);
        assertEquals(board1.hashCode(), board2.hashCode());

        assertEquals(board1, board1);
        assertNotEquals(null, board1);
        assertNotEquals(new Object(), board1);
    }

    @Test
    void testToString() {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.set(1, 1, 9);

        String str = board.toString();
        assertNotNull(str);
        assertTrue(str.contains("SudokuBoard"));
        assertTrue(str.contains("value=9"));
    }

    @Test
    void testClone() {
        sudokuBoard.set(0, 0, 5);
        sudokuBoard.set(3, 4, 8);

        SudokuBoard clonedBoard = sudokuBoard.clone();

        // different objects
        assertNotSame(sudokuBoard, clonedBoard);

        // equality
        assertEquals(sudokuBoard, clonedBoard);

        // deep copy
        clonedBoard.set(0, 0, 9);
        assertNotEquals(sudokuBoard.get(0, 0), clonedBoard.get(0, 0));
        assertEquals(5, sudokuBoard.get(0, 0));

        sudokuBoard.set(3, 4, 1);
        assertNotEquals(sudokuBoard.get(3, 4), clonedBoard.get(3, 4));
        assertEquals(8, clonedBoard.get(3, 4));
    }
}