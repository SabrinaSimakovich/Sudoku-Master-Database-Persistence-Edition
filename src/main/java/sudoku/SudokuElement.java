package sudoku;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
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
        if (this.getClass() != o.getClass()) {
            return false;
        }

        return new EqualsBuilder()
                .append(fields, that.fields)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(getClass())
                .append(fields)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("fields", fields)
                .toString();
    }
}