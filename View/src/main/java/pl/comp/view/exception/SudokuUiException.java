package pl.comp.view.exception;

import sudoku.exception.SudokuException;

/**
 *  Komentarz wygenerowany za pomocą Junie.
 * Exception for UI layer errors with i18n support.
 */
public class SudokuUiException extends SudokuException {
    public SudokuUiException(String messageKey, Object... params) {
        super(messageKey, params);
    }

    public SudokuUiException(Throwable cause, String messageKey, Object... params) {
        super(cause, messageKey, params);
    }
}
