package sudoku;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SudokuBoardValidationTest {

    @Test
    void testSetGetAndBounds() {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.set(0, 0, 9);
        assertEquals(9, board.get(0, 0));

        assertThrows(IllegalArgumentException.class, () -> board.set(-1, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> board.set(9, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, 9, 1));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, 0, 10));

        assertThrows(IllegalArgumentException.class, () -> board.get(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.get(0, -1));
        assertThrows(IllegalArgumentException.class, () -> board.get(9, 0));
        assertThrows(IllegalArgumentException.class, () -> board.get(0, 9));
    }

    @Test
    void testClear() {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.set(0, 0, 1);
        board.set(8, 8, 2);
        board.clear();
        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            for (int c = 0; c < SudokuBoard.SIZE; c++) {
                assertEquals(SudokuBoard.EMPTY, board.get(r, c));
            }
        }
    }

    @Test
    void testIsValidPlacementAndBoardValid() {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        // Place 5 at (0,0)
        board.set(0, 0, 5);
        assertTrue(board.isBoardValid());
        // Same row conflict
        assertFalse(board.isValidPlacement(0, 1, 5));
        // Same column conflict
        assertFalse(board.isValidPlacement(1, 0, 5));
        // Same 3x3 box conflict
        assertFalse(board.isValidPlacement(1, 1, 5));
        // Different number should be fine in a valid location
        assertTrue(board.isValidPlacement(0, 1, 6));
        // Create an actual conflict and validate the board
        board.set(0, 1, 5);
        assertFalse(board.isBoardValid());
    }

    @Test
    void testSolveGameDelegatesToInjectedSolver() {
        class StubSolver implements SudokuSolver {
            boolean called;

            @Override
            public boolean solve(SudokuBoard b) {
                called = true;
                b.set(0, 0, 7);
                return true;
            }
        }

        StubSolver stub = new StubSolver();
        SudokuBoard board = new SudokuBoard(stub);
        assertTrue(board.solveGame());
        assertTrue(stub.called, "SudokuBoard.solveGame should delegate to injected solver");
        assertEquals(7, board.get(0, 0));
    }
}
