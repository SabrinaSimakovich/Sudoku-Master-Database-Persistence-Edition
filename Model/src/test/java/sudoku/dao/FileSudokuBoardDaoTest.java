package sudoku.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import sudoku.BacktrackingSudokuSolver;
import sudoku.SudokuBoard;
import sudoku.SudokuSolver;
import sudoku.exception.SudokuDaoException;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileSudokuBoardDaoTest {

    private static final String TEST_BOARDS_DIR = "test_boards";
    private static final String TEST_BOARD_NAME = "test_board.sudoku";

    @BeforeEach
    @AfterEach
    void cleanup() {
        // Clean up the test directory before and after each test
        File dir = new File(TEST_BOARDS_DIR);
        if (dir.exists()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    file.delete();
                }
            }
            dir.delete();
        }
    }

    @TempDir
    Path tempDir;

    @Test
    void testWriteAndRead() {
        SudokuBoard originalBoard = new SudokuBoard(new BacktrackingSudokuSolver());
        originalBoard.solveGame();

        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(TEST_BOARDS_DIR)) {
            // Write the board
            dao.write(TEST_BOARD_NAME, originalBoard);

            // Check if the file name is listed
            assertTrue(dao.names().contains(TEST_BOARD_NAME));

            // Read the board
            SudokuBoard loadedBoard = dao.read(TEST_BOARD_NAME);

            // Verify that the loaded board is equal to the original
            assertEquals(originalBoard, loadedBoard);
        }

        String fileName = "test_board.sdk";
        SudokuBoard board = new SudokuBoard(new sudoku.BacktrackingSudokuSolver());
        board.solveGame();

        board.set(0, 0, 1);

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            dao.write(fileName, board);
        }

        SudokuBoard readBoard;
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            readBoard = dao.read(fileName);
        }

        assertNotSame(board, readBoard);
        assertEquals(board, readBoard);
    }

    @Test
    void testReadNonExistent() {
        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(TEST_BOARDS_DIR)) {
            assertThrows(SudokuDaoException.class, () -> {
                dao.read("non_existent_board.sudoku");
            });
        }
    }

    @Test
    void testAutoCloseable() {
        Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(TEST_BOARDS_DIR);
        assertDoesNotThrow(dao::close);
    }

    @Test
    void testInvalidDirectory() {
        assertThrows(SudokuDaoException.class, () -> new FileSudokuBoardDao(null));
        assertThrows(SudokuDaoException.class, () -> new FileSudokuBoardDao(""));
    }

    @Test
    void testNamesOnEmptyDirectory() {
        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(TEST_BOARDS_DIR)) {
            assertTrue(dao.names().isEmpty());
        }
    }


}