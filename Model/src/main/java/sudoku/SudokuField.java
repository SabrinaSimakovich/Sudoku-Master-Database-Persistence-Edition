package sudoku;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;
import java.util.Objects;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Represents a single field on the Sudoku board.
 * It holds a value from 0 to 9, where 0 means the field is empty.
 * The class ensures that the value is always within the valid range.
 */
public class SudokuField implements Comparable<SudokuField>, Cloneable, Serializable {
    public static final int MIN_VALUE = 0;
    public static final int MAX_VALUE = 9;

    private int value;

    public SudokuField() {
        this(0);
    }

    public SudokuField(int initial) {
        setValue(initial);
    }

    public int getValue() {
        return value;
    }

    public void setValue(int newValue) {
        if (newValue < MIN_VALUE || newValue > MAX_VALUE) {
            throw new IllegalArgumentException("SudokuField value must be in range 0..9");
        }
        this.value = newValue;
    }

    @Override
    public int compareTo(SudokuField other) {
        Objects.requireNonNull(other);
        return Integer.compare(this.value, other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SudokuField that)) {
            return false;
        }
        return new EqualsBuilder()
                .append(value, that.value)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(value)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("value", value)
                .toString();
    }

    @Override
    public SudokuField clone() {
        try {
            return (SudokuField) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}