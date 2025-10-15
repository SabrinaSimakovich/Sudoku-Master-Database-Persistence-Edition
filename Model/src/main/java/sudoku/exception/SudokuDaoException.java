package sudoku.exception;

/**
 * Exception thrown when a data access error occurs.
 */
public class SudokuDaoException extends SudokuException {
    public SudokuDaoException(String messageKey, Object... params) {
        super(messageKey, params);
    }

    public SudokuDaoException(Throwable cause, String messageKey, Object... params) {
        super(cause, messageKey, params);
    }
}