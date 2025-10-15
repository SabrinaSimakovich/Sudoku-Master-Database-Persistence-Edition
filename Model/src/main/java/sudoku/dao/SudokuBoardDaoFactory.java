package sudoku.dao;

import sudoku.SudokuBoard;

public class SudokuBoardDaoFactory {

    /**
     * Private constructor to prevent instantiation.
     */
    private SudokuBoardDaoFactory() {
    }

    /**
     * Returns a DAO for SudokuBoard that uses the file system for storage.
     *
     * @param directoryPath the path to the directory where Sudoku boards will be stored.
     * @return a Dao instance for SudokuBoard.
     */
    public static Dao<SudokuBoard> getFileDao(String directoryPath) {
        return new FileSudokuBoardDao(directoryPath);
    }

    /**
     * Returns a DAO for SudokuBoard that uses JDBC/H2 database for storage.
     *
     * @return a Dao instance for SudokuBoard backed by H2 database.
     */
    public static Dao<SudokuBoard> getJdbcDao() {
        return new JdbcSudokuBoardDao();
    }
}
