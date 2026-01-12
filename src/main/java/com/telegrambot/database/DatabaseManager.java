package com.telegrambot.database;

import java.sql.*;
import java.time.LocalDateTime;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:synonym_bot.db";
    private Connection connection;

    public DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createTables() {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY,
                username TEXT,
                first_name TEXT,
                last_name TEXT,
                first_interaction TEXT,
                total_queries INTEGER DEFAULT 0
            )
        """;

        String createQueriesTable = """
            CREATE TABLE IF NOT EXISTS queries (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                word TEXT NOT NULL,
                synonym TEXT,
                timestamp TEXT,
                FOREIGN KEY (user_id) REFERENCES users(user_id)
            )
        """;

        String createStatisticsTable = """
            CREATE TABLE IF NOT EXISTS statistics (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT,
                total_queries INTEGER,
                unique_users INTEGER,
                most_searched_word TEXT
            )
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createQueriesTable);
            stmt.execute(createStatisticsTable);
            System.out.println("Database inizializzato correttamente!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addOrUpdateUser(long userId, String username, String firstName, String lastName) {
        String sql = """
            INSERT INTO users (user_id, username, first_name, last_name, first_interaction, total_queries)
            VALUES (?, ?, ?, ?, ?, 1)
            ON CONFLICT(user_id) DO UPDATE SET
                username = excluded.username,
                first_name = excluded.first_name,
                last_name = excluded.last_name,
                total_queries = total_queries + 1
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setString(2, username);
            pstmt.setString(3, firstName);
            pstmt.setString(4, lastName);
            pstmt.setString(5, LocalDateTime.now().toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveQuery(long userId, String word, String synonym) {
        String sql = "INSERT INTO queries (user_id, word, synonym, timestamp) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setString(2, word);
            pstmt.setString(3, synonym);
            pstmt.setString(4, LocalDateTime.now().toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getStatistics() {
        StringBuilder stats = new StringBuilder();
        stats.append("📊 Statistiche Bot:\n\n");

        try (Statement stmt = connection.createStatement()) {
            // Totale utenti
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
            if (rs.next()) {
                stats.append("👥 Utenti totali: ").append(rs.getInt("count")).append("\n");
            }

            // Totale query
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM queries");
            if (rs.next()) {
                stats.append("🔍 Query totali: ").append(rs.getInt("count")).append("\n");
            }

            // Parola più cercata
            rs = stmt.executeQuery(
                    "SELECT word, COUNT(*) as count FROM queries GROUP BY word ORDER BY count DESC LIMIT 1"
            );
            if (rs.next()) {
                stats.append("🏆 Parola più cercata: ").append(rs.getString("word"))
                        .append(" (").append(rs.getInt("count")).append(" volte)\n");
            }

            // Utente più attivo
            rs = stmt.executeQuery(
                    "SELECT username, total_queries FROM users ORDER BY total_queries DESC LIMIT 1"
            );
            if (rs.next()) {
                stats.append("⭐ Utente più attivo: @").append(rs.getString("username"))
                        .append(" (").append(rs.getInt("total_queries")).append(" query)");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Errore nel recuperare le statistiche";
        }

        return stats.toString();
    }

    public void close() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}