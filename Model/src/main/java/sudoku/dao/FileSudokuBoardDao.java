package sudoku.dao;

import sudoku.SudokuBoard;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class FileSudokuBoardDao implements Dao<SudokuBoard> {

    private final File directory;

    public FileSudokuBoardDao(String directoryPath) {
        Objects.requireNonNull(directoryPath);
        this.directory = new File(directoryPath);
        if (!this.directory.exists()) {
            this.directory.mkdirs();
        }
    }

    @Override
    public SudokuBoard read(String name) {
        Objects.requireNonNull(name);
        File file = new File(directory, name);
        try (FileInputStream fis = new FileInputStream(file);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (SudokuBoard) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to read SudokuBoard from file: " + name, e);
        }
    }

    @Override
    public void write(String name, SudokuBoard obj) {
        Objects.requireNonNull(name);
        Objects.requireNonNull(obj);
        File file = new File(directory, name);
        try (FileOutputStream fos = new FileOutputStream(file);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(obj);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write SudokuBoard to file: " + name, e);
        }
    }

    @Override
    public List<String> names() {
        String[] fileList = directory.list();
        if (fileList == null) {
            return Collections.emptyList();
        }
        return Arrays.asList(fileList);
    }

    @Override
    public void close() {
    }
}