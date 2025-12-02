package sudoku;

import java.util.List;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Represents a 3x3 box of 9 Sudoku fields.
 */
public class SudokuBox extends SudokuElement implements Cloneable {

    public SudokuBox(List<SudokuField> fields) {
        super(fields);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Copy constructor.
     * @param source The SudokuBox to copy.
     */
    private SudokuBox(SudokuBox source) {
        super(source);
    }

    @Override
    public SudokuBox clone() {
        return new SudokuBox(this);
    }
}