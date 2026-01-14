package sudoku;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sudoku.exception.SudokuValidationException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Abstract base class for a unit of 9 Sudoku fields (row, column, or box).
 * Provides a generic verification method to check for duplicates.
 */
public abstract class SudokuElement {
    private static final Logger log = LoggerFactory.getLogger(SudokuElement.class);
    protected final List<SudokuField> fields;

    protected SudokuElement(List<SudokuField> fields) {
        if (fields == null || fields.size() != 9) {
            log.error("SudokuElement initialization failed: fields list is null or size is not 9");
            throw new SudokuValidationException("element.invalid.fields");
        }
        this.fields = List.copyOf(fields);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Copy constructor for deep cloning.
     * @param source The SudokuElement to copy.
     */
    protected SudokuElement(SudokuElement source) {
        List<SudokuField> deepCopiedFields = new ArrayList<>();
        for (SudokuField field : source.fields) {
            deepCopiedFields.add(field.clone());
        }
        this.fields = List.copyOf(deepCopiedFields);
    }

    /**
     * Verifies that this unit has no duplicates among non-empty values.
     *
     * @return true if the unit is valid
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