package sudoku.dao;

import java.util.List;

/**
 * Data Access Object (DAO) generic interface.
 * @param <T> type of object to handle
 */
public interface Dao<T> extends AutoCloseable {

    /**
     * Reads an object from a data store.
     * @param name identifier of the object
     * @return the object of type T
     */
    T read(String name);

    /**
     * Writes an object to a data store.
     * @param name identifier of the object
     * @param obj the object to write
     */
    void write(String name, T obj);

    /**
     * Returns a list of names of available objects.
     * @return list of names
     */
    List<String> names();

    /**
     * Closes the DAO and releases any resources.
     * Overridden to avoid declaring 'throws Exception'.
     */
    @Override
    void close();
}