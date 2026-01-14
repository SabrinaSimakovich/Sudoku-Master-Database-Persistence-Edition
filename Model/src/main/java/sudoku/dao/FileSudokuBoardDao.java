package sudoku.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sudoku.SudokuBoard;
import sudoku.exception.SudokuDaoException;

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

    private static final Logger log = LoggerFactory.getLogger(FileSudokuBoardDao.class);

    private final File directory;

    public FileSudokuBoardDao(String directoryPath) {
        if (directoryPath == null || directoryPath.isBlank()) {
            throw new SudokuDaoException("dao.invalid.directory");
        }
        this.directory = new File(directoryPath);
        if (!this.directory.exists()) {
            boolean created = this.directory.mkdirs();
            log.info("Creating DAO directory {} result: {}", this.directory.getAbsolutePath(), created);
        }
    }

    @Override
    public SudokuBoard read(String name) {
        if (name == null || name.isBlank()) {
            throw new SudokuDaoException("dao.invalid.name");
        }
        File file = new File(directory, name);
        log.info("Reading board from {}", file.getAbsolutePath());
        try (FileInputStream fis = new FileInputStream(file);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (SudokuBoard) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            log.error("Error reading board from {}", file.getAbsolutePath(), e);
            throw new SudokuDaoException(e, "dao.read.error", name);
        }
    }

    @Override
    public void write(String name, SudokuBoard obj) {
        if (name == null || name.isBlank()) {
            throw new SudokuDaoException("dao.invalid.name");
        }
        Objects.requireNonNull(obj, "SudokuBoard must not be null");
        File file = new File(directory, name);
        log.info("Writing board to {}", file.getAbsolutePath());
        try (FileOutputStream fos = new FileOutputStream(file);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(obj);
        } catch (IOException e) {
            log.error("Error writing board to {}", file.getAbsolutePath(), e);
            throw new SudokuDaoException(e, "dao.write.error", name);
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