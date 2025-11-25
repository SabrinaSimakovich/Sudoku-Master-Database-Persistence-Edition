package sudoku.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sudoku.BacktrackingSudokuSolver;
import sudoku.SudokuBoard;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    }

    @Test
    void testReadNonExistent() {
        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(TEST_BOARDS_DIR)) {
            assertThrows(RuntimeException.class, () -> {
                dao.read("non_existent_board.sudoku");
            });
        }
    }

    @Test
    void testNamesOnEmptyDirectory() {
        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(TEST_BOARDS_DIR)) {
            assertTrue(dao.names().isEmpty());
        }
    }
}