package com.plagiarism.db;

import java.sql.*;

public class DatabaseManager {

    // ─── Change these 3 values to match your MySQL setup ───
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/plagiarism_db"
                                        + "?useSSL=false&allowPublicKeyRetrieval=true"
                                        + "&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";
    // ────────────────────────────────────────────────────────

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() throws SQLException {
        connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        initTables();
    }

    public static DatabaseManager getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void initTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // MySQL uses TEXT instead of CLOB, and AUTO_INCREMENT syntax is the same
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS submissions (
                id          INT AUTO_INCREMENT PRIMARY KEY,
                filename    VARCHAR(255),
                language    VARCHAR(10),
                content     MEDIUMTEXT,
                submitted_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS comparisons (
                id                  INT AUTO_INCREMENT PRIMARY KEY,
                file1_name          VARCHAR(255),
                file2_name          VARCHAR(255),
                jaccard_score       DOUBLE,
                cosine_score        DOUBLE,
                levenshtein_score   DOUBLE,
                overall_score       DOUBLE,
                verdict             VARCHAR(50),
                compared_at         DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """);

        stmt.close();
    }

    public Connection getConnection() { return connection; }

    public void saveSubmission(String filename, String language, String content)
            throws SQLException {
        PreparedStatement ps = connection.prepareStatement(
            "INSERT INTO submissions (filename, language, content) VALUES (?, ?, ?)");
        ps.setString(1, filename);
        ps.setString(2, language);
        ps.setString(3, content);
        ps.executeUpdate();
        ps.close();
    }

    public void saveComparison(String f1, String f2, double jaccard,
                               double cosine, double lev,
                               double overall, String verdict) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(
            "INSERT INTO comparisons " +
            "(file1_name, file2_name, jaccard_score, cosine_score, " +
            " levenshtein_score, overall_score, verdict) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)");
        ps.setString(1, f1);   ps.setString(2, f2);
        ps.setDouble(3, jaccard); ps.setDouble(4, cosine);
        ps.setDouble(5, lev);     ps.setDouble(6, overall);
        ps.setString(7, verdict);
        ps.executeUpdate();
        ps.close();
    }

    public ResultSet getAllComparisons() throws SQLException {
        Statement stmt = connection.createStatement();
        return stmt.executeQuery(
            "SELECT * FROM comparisons ORDER BY compared_at DESC");
    }
}