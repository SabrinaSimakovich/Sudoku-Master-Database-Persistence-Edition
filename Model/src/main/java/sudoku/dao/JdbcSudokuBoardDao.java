package sudoku.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sudoku.SudokuBoard;
import sudoku.exception.SudokuDaoException;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * JDBC-based Data Access Object for SudokuBoard persistence.
 * Implements Dao<SudokuBoard> using H2 database.
 * Manages transactions manually (autocommit disabled) and properly closes all resources.
 */
public class JdbcSudokuBoardDao implements Dao<SudokuBoard>, AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(JdbcSudokuBoardDao.class);

    private static final String DB_URL = "jdbc:h2:./sudoku_db";
    private static final String DB_DRIVER = "org.h2.Driver";

    private static final String TABLE_BOARDS = "sudoku_boards";
    private static final String TABLE_FIELDS = "sudoku_fields";

    private static final String CREATE_BOARDS_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_BOARDS + " ("
                    + "board_id BIGINT PRIMARY KEY AUTO_INCREMENT, "
                    + "board_name VARCHAR(255) NOT NULL UNIQUE, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ")";

    private static final String CREATE_FIELDS_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_FIELDS + " ("
                    + "field_id BIGINT PRIMARY KEY AUTO_INCREMENT, "
                    + "board_id BIGINT NOT NULL, "
                    + "row_index INT NOT NULL, "
                    + "col_index INT NOT NULL, "
                    + "cell_value INT NOT NULL, "
                    + "FOREIGN KEY (board_id) REFERENCES " + TABLE_BOARDS + "(board_id) ON DELETE CASCADE, "
                    + "UNIQUE(board_id, row_index, col_index)"
                    + ")";

    private Connection connection;

    /**
     * Initializes the JDBC DAO and creates database tables if they don't exist.
     *
     * @throws SudokuDaoException if database initialization fails
     */
    public JdbcSudokuBoardDao() {
        try {
            Class.forName(DB_DRIVER);
            this.connection = DriverManager.getConnection(DB_URL);
            this.connection.setAutoCommit(false);
            log.info("Connected to database: {}", DB_URL);
            initializeTables();
        } catch (ClassNotFoundException e) {
            log.error("H2 driver not found", e);
            throw new SudokuDaoException(e, "dao.driver.not.found");
        } catch (SQLException e) {
            log.error("Failed to connect to database", e);
            throw new SudokuDaoException(e, "dao.connection.failed");
        }
    }

    /**
     * Initializes database tables if they don't exist.
     */
    private void initializeTables() {
        try {
            DatabaseMetaData metadata = connection.getMetaData();
            ResultSet tables = metadata.getTables(null, null, TABLE_BOARDS, null);
            if (!tables.next()) {
                log.info("Creating database tables");
                try (PreparedStatement psBoardsTable = connection.prepareStatement(CREATE_BOARDS_TABLE);
                     PreparedStatement psFieldsTable = connection.prepareStatement(CREATE_FIELDS_TABLE)) {
                    psBoardsTable.execute();
                    psFieldsTable.execute();
                    connection.commit();
                    log.info("Database tables created successfully");
                }
            }
        } catch (SQLException e) {
            log.error("Failed to initialize database tables", e);
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                log.error("Rollback failed during table initialization", rollbackEx);
            }
            throw new SudokuDaoException(e, "dao.table.init.failed");
        }
    }

    @Override
    public SudokuBoard read(String name) {
        if (name == null || name.isBlank()) {
            throw new SudokuDaoException("dao.invalid.name");
        }

        try {
            long boardId = getBoardId(name);

            if (boardId == -1) {
                log.warn("Board not found: {}", name);
                throw new SudokuDaoException("dao.board.not.found", name);
            }

            SudokuBoard board = new SudokuBoard(new sudoku.BacktrackingSudokuSolver());

            String selectQuery = "SELECT row_index, col_index, cell_value FROM " + TABLE_FIELDS
                    + " WHERE board_id = ? ORDER BY row_index, col_index";
            try (PreparedStatement ps = connection.prepareStatement(selectQuery)) {
                ps.setLong(1, boardId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int row = rs.getInt("row_index");
                        int col = rs.getInt("col_index");
                        int value = rs.getInt("cell_value");
                        board.set(row, col, value);
                    }
                }
            }

            log.info("Board loaded from database: {}", name);
            return board;
        } catch (SQLException e) {
            log.error("Error reading board from database: {}", name, e);
            throw new SudokuDaoException(e, "dao.read.error", name);
        }
    }

    @Override
    public void write(String name, SudokuBoard obj) {
        if (name == null || name.isBlank()) {
            throw new SudokuDaoException("dao.invalid.name");
        }
        Objects.requireNonNull(obj, "SudokuBoard must not be null");

        try {
            long existingId = getBoardId(name);
            if (existingId != -1) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "DELETE FROM " + TABLE_BOARDS + " WHERE board_id = ?")) {
                    ps.setLong(1, existingId);
                    ps.executeUpdate();
                }
            }

            long boardId;
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO " + TABLE_BOARDS + "(board_name) VALUES (?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        boardId = generatedKeys.getLong(1);
                    } else {
                        throw new SQLException("Failed to obtain board ID");
                    }
                }
            }

            String insertQuery = "INSERT INTO " + TABLE_FIELDS
                    + "(board_id, row_index, col_index, cell_value) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(insertQuery)) {
                for (int row = 0; row < SudokuBoard.SIZE; row++) {
                    for (int col = 0; col < SudokuBoard.SIZE; col++) {
                        int value = obj.get(row, col);
                        ps.setLong(1, boardId);
                        ps.setInt(2, row);
                        ps.setInt(3, col);
                        ps.setInt(4, value);
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
            }

            connection.commit();
            log.info("Board saved to database: {}", name);
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                log.error("Rollback failed during write operation", rollbackEx);
            }
            log.error("Error writing board to database: {}", name, e);
            throw new SudokuDaoException(e, "dao.write.error", name);
        }
    }

    @Override
    public List<String> names() {
        List<String> boardNames = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT board_name FROM " + TABLE_BOARDS + " ORDER BY board_name")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    boardNames.add(rs.getString("board_name"));
                }
            }
        } catch (SQLException e) {
            log.error("Error retrieving board names", e);
            throw new SudokuDaoException(e, "dao.names.error");
        }
        return boardNames;
    }

    /**
     * Retrieves the board ID for a given board name.
     *
     * @param name the board name
     * @return the board ID, or -1 if not found
     * @throws SQLException if database operation fails
     */
    private long getBoardId(String name) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT board_id FROM " + TABLE_BOARDS + " WHERE board_name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("board_id");
                }
            }
        }
        return -1;
    }

    @Override
    public void close() {
        if (connection != null) {
            try {
                connection.close();
                log.info("Database connection closed");
            } catch (SQLException e) {
                log.error("Error closing database connection", e);
                throw new SudokuDaoException(e, "dao.connection.close.failed");
            }
        }
    }

}


