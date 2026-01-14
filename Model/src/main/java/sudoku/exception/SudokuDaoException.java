package sudoku.exception;

/**
 * Exception for DAO layer errors with i18n support.
 */
public class SudokuDaoException extends SudokuException {
    public SudokuDaoException(String messageKey, Object... params) {
        super(messageKey, params);
    }

    public SudokuDaoException(Throwable cause, String messageKey, Object... params) {
        super(cause, messageKey, params);
    }
}
