package com.robi.app;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private Connection connection;

    // Define Student record using Java 17 record features
    public record Mahasiswa(int id, String nrp, String nama, String jurusan, String email) {}

    /**
     * Establishes connection to the PostgreSQL database and initializes the table.
     */
    public void connect(String host, int port, String database, String user, String password) throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
        
        String url = String.format("jdbc:postgresql://%s:%d/%s", host, port, database);
        
        // Dynamically load class driver for compatibility
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver not found. Add it to the classpath.", e);
        }
        
        connection = DriverManager.getConnection(url, user, password);
        createTableIfNotExists();
    }

    /**
     * Closes the active connection.
     */
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            // Ignore/Log disconnection error
        }
    }

    /**
     * Checks connection status.
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Creates the default 'mahasiswa' table if it does not exist.
     */
    private void createTableIfNotExists() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS mahasiswa (
                id SERIAL PRIMARY KEY,
                nrp VARCHAR(50) UNIQUE NOT NULL,
                nama VARCHAR(100) NOT NULL,
                jurusan VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL
            );
            """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    /**
     * Retrieves records based on optional search pattern.
     */
    public List<Mahasiswa> getAll(String query) throws SQLException {
        List<Mahasiswa> list = new ArrayList<>();
        String sql;
        boolean hasQuery = (query != null && !query.trim().isEmpty());

        if (!hasQuery) {
            sql = "SELECT id, nrp, nama, jurusan, email FROM mahasiswa ORDER BY id ASC";
        } else {
            sql = "SELECT id, nrp, nama, jurusan, email FROM mahasiswa WHERE nrp ILIKE ? OR nama ILIKE ? OR jurusan ILIKE ? ORDER BY id ASC";
        }

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            if (hasQuery) {
                String searchPattern = "%" + query.trim() + "%";
                pstmt.setString(1, searchPattern);
                pstmt.setString(2, searchPattern);
                pstmt.setString(3, searchPattern);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Mahasiswa(
                        rs.getInt("id"),
                        rs.getString("nrp"),
                        rs.getString("nama"),
                        rs.getString("jurusan"),
                        rs.getString("email")
                    ));
                }
            }
        }
        return list;
    }

    /**
     * Creates a new mahasiswa entry.
     */
    public void insert(String nrp, String nama, String jurusan, String email) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nrp, nama, jurusan, email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nrp);
            pstmt.setString(2, nama);
            pstmt.setString(3, jurusan);
            pstmt.setString(4, email);
            pstmt.executeUpdate();
        }
    }

    /**
     * Updates an existing mahasiswa entry.
     */
    public void update(int id, String nrp, String nama, String jurusan, String email) throws SQLException {
        String sql = "UPDATE mahasiswa SET nrp = ?, nama = ?, jurusan = ?, email = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nrp);
            pstmt.setString(2, nama);
            pstmt.setString(3, jurusan);
            pstmt.setString(4, email);
            pstmt.setInt(5, id);
            pstmt.executeUpdate();
        }
    }

    /**
     * Deletes a mahasiswa entry.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}
