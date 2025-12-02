package sudoku;

import java.util.List;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Represents a column of 9 Sudoku fields.
 */
public class SudokuColumn extends SudokuElement implements Cloneable {

    public SudokuColumn(List<SudokuField> fields) {
        super(fields);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Copy constructor.
     * @param source The SudokuColumn to copy.
     */
    private SudokuColumn(SudokuColumn source) {
        super(source);
    }

    @Override
    public SudokuColumn clone() {
        return new SudokuColumn(this);
    }
}