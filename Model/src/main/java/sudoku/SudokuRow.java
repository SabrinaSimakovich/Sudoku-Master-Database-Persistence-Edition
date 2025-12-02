package sudoku;

import java.util.List;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Represents a row of 9 Sudoku fields.
 */
public class SudokuRow extends SudokuElement implements Cloneable {

    public SudokuRow(List<SudokuField> fields) {
        super(fields);
    }

    /**
     * Copy constructor.
     * @param source The SudokuRow to copy.
     */
    private SudokuRow(SudokuRow source) {
        super(source);
    }

    @Override
    public SudokuRow clone() {
        return new SudokuRow(this);
    }
}