package sudoku.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sudoku.BacktrackingSudokuSolver;
import sudoku.SudokuBoard;
import sudoku.exception.SudokuDaoException;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for JdbcSudokuBoardDao.
 * Tests ACID properties, transaction handling, and resource management.
 */
class JdbcSudokuBoardDaoTest {

    private static final String TEST_BOARD_NAME = "test_board";
    private JdbcSudokuBoardDao dao;

    @BeforeEach
    void setUp() {
        cleanupDatabase();
        dao = new JdbcSudokuBoardDao();
    }

    @AfterEach
    void tearDown() {
        if (dao != null) {
            dao.close();
        }
        cleanupDatabase();
    }

    private void cleanupDatabase() {
        try {
            Files.deleteIfExists(Paths.get("sudoku_db.mv.db"));
            Files.deleteIfExists(Paths.get("sudoku_db.trace.db"));
        } catch (Exception e) {
            // Ignore exceptions during cleanup, database may not exist yet
        }
    }

    /**
     * Test writing and reading a board.
     * Verifies that the loaded board is a different object but equal to the original.
     */
    @Test
    void testWriteAndRead() {
        SudokuBoard originalBoard = new SudokuBoard(new BacktrackingSudokuSolver());
        originalBoard.solveGame();

        dao.write(TEST_BOARD_NAME, originalBoard);

        assertTrue(dao.names().contains(TEST_BOARD_NAME));

        SudokuBoard loadedBoard = dao.read(TEST_BOARD_NAME);

        assertNotSame(originalBoard, loadedBoard);

        assertEquals(originalBoard, loadedBoard);
    }

    /**
     * Test reading a non-existent board.
     * Verifies that SudokuDaoException is thrown.
     */
    @Test
    void testReadNonExistent() {
        assertThrows(SudokuDaoException.class, () -> {
            dao.read("non_existent_board");
        });
    }

    /**
     * Test that DAO implements AutoCloseable.
     */
    @Test
    void testAutoCloseable() {
        assertDoesNotThrow(() -> dao.close());
    }

    /**
     * Test that invalid names are handled correctly.
     */
    @Test
    void testInvalidName() {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        assertThrows(SudokuDaoException.class, () -> dao.write(null, board));
        assertThrows(SudokuDaoException.class, () -> dao.write("", board));
        assertThrows(SudokuDaoException.class, () -> dao.read(null));
        assertThrows(SudokuDaoException.class, () -> dao.read(""));
    }

    /**
     * Test that null board is handled correctly.
     */
    @Test
    void testNullBoard() {
        assertThrows(NullPointerException.class, () -> dao.write(TEST_BOARD_NAME, null));
    }

    /**
     * Test listing empty database.
     */
    @Test
    void testNamesEmptyDatabase() {
        assertTrue(dao.names().isEmpty());
    }

    /**
     * Test listing multiple boards.
     */
    @Test
    void testNamesMultipleBoards() {
        SudokuBoard board1 = new SudokuBoard(new BacktrackingSudokuSolver());
        board1.solveGame();
        SudokuBoard board2 = new SudokuBoard(new BacktrackingSudokuSolver());
        board2.solveGame();

        dao.write("board1", board1);
        dao.write("board2", board2);

        var names = dao.names();
        assertEquals(2, names.size());
        assertTrue(names.contains("board1"));
        assertTrue(names.contains("board2"));
    }

    /**
     * Test overwriting an existing board.
     */
    @Test
    void testOverwriteBoard() {
        SudokuBoard board1 = new SudokuBoard(new BacktrackingSudokuSolver());
        board1.solveGame();
        board1.set(0, 0, 1);

        dao.write(TEST_BOARD_NAME, board1);
        SudokuBoard loaded1 = dao.read(TEST_BOARD_NAME);
        assertEquals(1, loaded1.get(0, 0));

        SudokuBoard board2 = new SudokuBoard(new BacktrackingSudokuSolver());
        board2.solveGame();
        board2.set(0, 0, 5);

        dao.write(TEST_BOARD_NAME, board2);
        SudokuBoard loaded2 = dao.read(TEST_BOARD_NAME);
        assertEquals(5, loaded2.get(0, 0));
    }

    /**
     * Test resource management with try-with-resources.
     * Verifies that connection is closed properly.
     */
    @Test
    void testTryWithResources() {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.solveGame();

        try (Dao<SudokuBoard> daoResource = new JdbcSudokuBoardDao()) {
            daoResource.write(TEST_BOARD_NAME, board);
            SudokuBoard loaded = daoResource.read(TEST_BOARD_NAME);
            assertNotSame(board, loaded);
            assertEquals(board, loaded);
        }

        assertDoesNotThrow(() -> dao.names());
    }

    /**
     * Test transaction rollback on error.
     * Tests ACID properties - if an error occurs, changes should not be persisted.
     */
    @Test
    void testTransactionRollback() {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.solveGame();

        dao.write("valid_board", board);
        assertTrue(dao.names().contains("valid_board"));

        assertThrows(NullPointerException.class, () -> dao.write("failing_board", null));

        var names = dao.names();
        assertEquals(1, names.size());
        assertTrue(names.contains("valid_board"));
        assertFalse(names.contains("failing_board"));
    }

    /**
     * Test that multiple independent DAO instances can work with the same database.
     */
    @Test
    void testMultipleDaoInstances() {
        SudokuBoard board1 = new SudokuBoard(new BacktrackingSudokuSolver());
        board1.solveGame();

        try (JdbcSudokuBoardDao dao1 = new JdbcSudokuBoardDao()) {
            dao1.write("shared_board", board1);
        }

        try (JdbcSudokuBoardDao dao2 = new JdbcSudokuBoardDao()) {
            SudokuBoard loaded = dao2.read("shared_board");
            assertEquals(board1, loaded);
        }
    }
}

