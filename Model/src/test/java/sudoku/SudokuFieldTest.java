package sudoku;

import org.junit.jupiter.api.Test;
import sudoku.exception.SudokuValidationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Komentarz wygenerowany za pomocą Junie.
 * Unit tests for the {@link SudokuField} class.
 */
class SudokuFieldTest {

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the constructors.
     */
    @Test
    void testConstructor() {
        SudokuField field = new SudokuField();
        assertEquals(0, field.getValue());

        SudokuField field2 = new SudokuField(5);
        assertEquals(5, field2.getValue());
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the setValue method.
     */
    @Test
    void testSetValue() {
        SudokuField field = new SudokuField();
        field.setValue(7);
        assertEquals(7, field.getValue());
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that setValue throws an exception for invalid values.
     */
    @Test
    void testSetValueInvalid() {
        SudokuField field = new SudokuField();
        assertThrows(SudokuValidationException.class, () -> field.setValue(-1));
        assertThrows(SudokuValidationException.class, () -> field.setValue(10));
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the equals and hashCode methods.
     */
    @Test
    void testEqualsAndHashCode() {
        final SudokuField field1 = new SudokuField(5);
        final SudokuField field2 = new SudokuField(5);
        final SudokuField field3 = new SudokuField(7);
        final SudokuField field4 = new SudokuField(5);


        //reflexive
        assertEquals(field1, field1);

        //symmetric
        assertEquals(field1, field2);
        assertEquals(field2, field1);

        //transitive
        assertEquals(field1, field2);
        assertEquals(field2, field4);
        assertEquals(field1, field4);

        //not equals
        assertNotEquals(field1, field3);
        assertNotEquals(field3, field1);
        assertNotEquals(null, field1);
        assertNotEquals(new Object(), field1);

        //spojnosc HashCode
        assertEquals(field1.hashCode(), field2.hashCode());
        assertEquals(field1.hashCode(), field4.hashCode());
        assertNotEquals(field1.hashCode(), field3.hashCode());
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests the compareTo method.
     */
    @Test
    void testCompareTo() {
        final SudokuField field1 = new SudokuField(5);
        final SudokuField field2 = new SudokuField(5);
        final SudokuField field3 = new SudokuField(7);

        assertEquals(0, field1.compareTo(field2));
        assertTrue(field1.compareTo(field3) < 0);
        assertTrue(field3.compareTo(field1) > 0);
    }

    /**
     * Komentarz wygenerowany za pomocą Junie.
     * Tests that compareTo throws an exception for a null argument.
     */
    @Test
    void testCompareToNull() {
        final SudokuField field = new SudokuField(5);
        assertThrows(NullPointerException.class, () -> field.compareTo(null));
    }

    /**
     * Tests the clone method.
     */
    @Test
    void testClone() {
        final SudokuField field1 = new SudokuField(5);
        final SudokuField field2 = field1.clone();

        assertEquals(field1, field2);
        assertNotSame(field1, field2);
    }

    @Test
    void testToString() {
        final SudokuField field = new SudokuField(9);
        final String str = field.toString();

        assertTrue(str.contains("SudokuField"));
        assertTrue(str.contains("value=9"));
    }
}