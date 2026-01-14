package sudoku.exception;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Base unchecked exception for the Sudoku application with i18n support.
 */
public class SudokuException extends RuntimeException {
    private final String messageKey;
    private final Object[] params;

    public SudokuException(String messageKey, Object... params) {
        super(messageKey);
        this.messageKey = messageKey;
        this.params = params;
    }

    public SudokuException(Throwable cause, String messageKey, Object... params) {
        super(messageKey, cause);
        this.messageKey = messageKey;
        this.params = params;
    }

    @Override
    public String getMessage() {
        ResourceBundle bundle = ResourceBundle.getBundle("sudoku.messages", Locale.getDefault());
        String pattern = bundle.containsKey(messageKey) ? bundle.getString(messageKey) : messageKey;
        return format(pattern, params);
    }

    private static String format(String pattern, Object... args) {
        if (args == null || args.length == 0) {
            return pattern;
        }
        String result = pattern;
        for (int i = 0; i < args.length; i++) {
            result = result.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return result;
    }
}
