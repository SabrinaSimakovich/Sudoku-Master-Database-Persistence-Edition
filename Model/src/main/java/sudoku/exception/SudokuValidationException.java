package sudoku.exception;

/**
 * Exception for validation errors with i18n support.
 */
public class SudokuValidationException extends SudokuException {
    public SudokuValidationException(String messageKey, Object... params) {
        super(messageKey, params);
    }

    public SudokuValidationException(Throwable cause, String messageKey, Object... params) {
        super(cause, messageKey, params);
    }
}
