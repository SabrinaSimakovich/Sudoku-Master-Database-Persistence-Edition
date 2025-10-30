package sudoku;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Abstract base class for a unit of 9 Sudoku fields (row, column, or box).
 * Provides a generic verification method to check for duplicates.
 */
public abstract class SudokuElement {
    protected final List<SudokuField> fields; // dokładnie 9

    protected SudokuElement(List<SudokuField> fields) {
        if (fields == null || fields.size() != 9) {
            throw new IllegalArgumentException("SudokuElement requires exactly 9 fields");
        }
        this.fields = List.copyOf(fields);
    }

    /**
     * Verifies that this unit has no duplicates among non-empty values (1..9).
     * Empty fields (0) are allowed and do not invalidate the unit.
     *
     * @return true if the unit is valid (no duplicates among non-empty values)
     */
    public boolean verify() {
        Set<Integer> seen = new HashSet<>();
        for (SudokuField f : fields) {
            int v = f.getValue();
            if (v == 0) {
                continue; // пустой
            }
            if (v < 1 || v > 9) {
                return false; // за возможным окресом
            }
            if (!seen.add(v)) {
                return false; // дубликат
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SudokuElement that)) {
            return false;
        }
        return Objects.equals(fields, that.fields);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fields);
    }
}