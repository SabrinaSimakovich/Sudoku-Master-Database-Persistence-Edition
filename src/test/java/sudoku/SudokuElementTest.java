package sudoku;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
        assertThrows(IllegalArgumentException.class, () -> new SudokuRow(null));
        assertThrows(IllegalArgumentException.class, () -> new SudokuRow(new ArrayList<>()));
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
        assertThrows(IllegalArgumentException.class, () -> createFields(1, 2, 3, 4, 5, 6, 7, 8, 10));
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the equals and hashCode methods.
     */
    @Test
    void testEqualsAndHashCode() {
        List<SudokuField> fields1 = createFields(1, 2, 3, 4, 5, 6, 7, 8, 9);
        List<SudokuField> fields2 = createFields(1, 2, 3, 4, 5, 6, 7, 8, 9);
        List<SudokuField> fields3 = createFields(9, 8, 7, 6, 5, 4, 3, 2, 1);

        SudokuRow row1 = new SudokuRow(fields1);
        SudokuRow row2 = new SudokuRow(fields2);
        SudokuRow row3 = new SudokuRow(fields3);

        // Test equals
        assertTrue(row1.equals(row1)); // this == o
        assertTrue(row1.equals(row2) && row2.equals(row1));
        assertFalse(row1.equals(row3));
        assertFalse(row1.equals(null));
        assertFalse(row1.equals(new Object()));

        // Test hashCode
        assertEquals(row1.hashCode(), row2.hashCode());
        assertNotEquals(row1.hashCode(), row3.hashCode());
    }
}
