package sudoku;

import org.junit.jupiter.api.Test;
import sudoku.exception.SudokuValidationException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SudokuElementTest {

    private List<SudokuField> createFields(int... values) {
        List<SudokuField> fields = new ArrayList<>();
        for (int value : values) {
            fields.add(new SudokuField(value));
        }
        return fields;
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the constructor.
     */
    @Test
    void testConstructor() {
        List<SudokuField> fields = createFields(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SudokuRow row = new SudokuRow(fields);
        assertNotNull(row);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that the constructor throws an exception for invalid fields.
     */
    @Test
    void testConstructorWithInvalidFields() {
        assertThrows(SudokuValidationException.class, () -> new SudokuRow(null));
        assertThrows(SudokuValidationException.class, () -> new SudokuRow(new ArrayList<>()));
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the verify method.
     */
    @Test
    void testVerify() {
        // Valid
        List<SudokuField> fields = createFields(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SudokuRow row = new SudokuRow(fields);
        assertTrue(row.verify());

        // With empty fields
        fields = createFields(1, 0, 3, 0, 5, 0, 7, 0, 9);
        row = new SudokuRow(fields);
        assertTrue(row.verify());

        // With duplicates
        fields = createFields(1, 2, 3, 4, 5, 6, 7, 8, 1);
        row = new SudokuRow(fields);
        assertFalse(row.verify());
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that creating fields with invalid values throws an exception.
     */
    @Test
    void testVerifyWithInvalidFields() {
        assertThrows(SudokuValidationException.class, () -> createFields(1, 2, 3, 4, 5, 6, 7, 8, 10));
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the equals and hashCode methods.
     */
    @Test
    void testEqualsAndHashCode() {
        final List<SudokuField> fields1 = createFields(1, 2, 3, 4, 5, 6, 7, 8, 9);
        final List<SudokuField> fields2 = createFields(1, 2, 3, 4, 5, 6, 7, 8, 9);
        final List<SudokuField> fields3 = createFields(9, 8, 7, 6, 5, 4, 3, 2, 1);
        final SudokuRow row1 = new SudokuRow(fields1);
        final SudokuRow row2 = new SudokuRow(fields2);
        final SudokuRow row3 = new SudokuRow(fields3);
        final SudokuColumn col1 = new SudokuColumn(fields1);


        assertEquals(row1, row1);

        //symmetric
        assertEquals(row1, row2);
        assertEquals(row2, row1);

        //not equals
        assertNotEquals(row1, row3);
        assertNotEquals(null, row1);
        assertNotEquals(new Object(), row1);

        //rozne typy
        assertNotEquals(row1, col1);

        //spojnosc HashCode
        assertEquals(row1.hashCode(), row2.hashCode());
        assertNotEquals(row1.hashCode(), row3.hashCode());
        assertNotEquals(row1.hashCode(), col1.hashCode());
    }

    @Test
    void testToString() {
        final List<SudokuField> fields = createFields(1, 0, 0, 0, 0, 0, 0, 0, 2);
        final SudokuRow row = new SudokuRow(fields);
        final SudokuColumn col = new SudokuColumn(fields);
        final SudokuBox box = new SudokuBox(fields);

        final String rowStr = row.toString();
        assertTrue(rowStr.contains("SudokuRow"));
        assertTrue(rowStr.contains("value=1"));
        assertTrue(rowStr.contains("value=2"));

        final String colStr = col.toString();
        assertTrue(colStr.contains("SudokuColumn"));

        final String boxStr = box.toString();
        assertTrue(boxStr.contains("SudokuBox"));
    }

    @Test
    void testClone() {
        List<SudokuField> fields = createFields(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SudokuRow original = new SudokuRow(fields);
        SudokuRow clone = original.clone();

        assertNotSame(original, clone);
        assertEquals(original, clone);

        clone.fields.get(0).setValue(9);
        assertNotEquals(original, clone);
    }
}