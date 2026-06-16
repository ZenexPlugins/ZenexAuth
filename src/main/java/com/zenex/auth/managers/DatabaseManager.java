package com.zenex.auth.managers;

import com.zenex.auth.ZenexAuth;
import java.sql.*;
import java.util.UUID;

public class DatabaseManager {
    
    private final ZenexAuth plugin;
    private Connection connection;
    
    public DatabaseManager(ZenexAuth plugin) {
        this.plugin = plugin;
    }
    
    public void initialize() {
        try {
            Class.forName("org.sqlite.JDBC");
            String url = "jdbc:sqlite:" + plugin.getDataFolder().getAbsolutePath() + 
                         "/" + plugin.getConfig().getString("database.sqlite.file", "ZenexAuth.db");
            connection = DriverManager.getConnection(url);
            createTables();
            plugin.getLogger().info("✅ Database connected!");
        } catch (Exception e) {
            plugin.getLogger().severe("❌ Database error: " + e.getMessage());
        }
    }
    
    private void createTables() throws SQLException {
        String players = """
            CREATE TABLE IF NOT EXISTS players (
                uuid TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                password_hash TEXT NOT NULL,
                registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                last_login TIMESTAMP,
                ip TEXT,
                is_logged_in BOOLEAN DEFAULT 0
            )
        """;
        
        String sessions = """
            CREATE TABLE IF NOT EXISTS sessions (
                uuid TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                ip TEXT NOT NULL,
                expiry TIMESTAMP NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (uuid) REFERENCES players(uuid)
            )
        """;
        
        String logs = """
            CREATE TABLE IF NOT EXISTS logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                uuid TEXT,
                action TEXT NOT NULL,
                details TEXT,
                timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(players);
            stmt.execute(sessions);
            stmt.execute(logs);
        }
    }
    
    public boolean playerExists(UUID uuid) {
        String sql = "SELECT 1 FROM players WHERE uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            return stmt.executeQuery().next();
        } catch (SQLException e) { return false; }
    }
    
    public boolean playerExists(String name) {
        String sql = "SELECT 1 FROM players WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            return stmt.executeQuery().next();
        } catch (SQLException e) { return false; }
    }
    
    public void createPlayer(UUID uuid, String name, String passwordHash) {
        String sql = "INSERT INTO players (uuid, name, password_hash) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, name);
            stmt.setString(3, passwordHash);
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create player: " + e.getMessage());
        }
    }
    
    public String getPasswordHash(UUID uuid) {
        String sql = "SELECT password_hash FROM players WHERE uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("password_hash");
        } catch (SQLException e) {}
        return null;
    }
    
    public void updateLastLogin(UUID uuid, String ip) {
        String sql = "UPDATE players SET last_login = CURRENT_TIMESTAMP, ip = ?, is_logged_in = 1 WHERE uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, ip);
            stmt.setString(2, uuid.toString());
            stmt.executeUpdate();
        } catch (SQLException e) {}
    }
    
    public void setLoggedIn(UUID uuid, boolean loggedIn) {
        String sql = "UPDATE players SET is_logged_in = ? WHERE uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, loggedIn ? 1 : 0);
            stmt.setString(2, uuid.toString());
            stmt.executeUpdate();
        } catch (SQLException e) {}
    }
    
    public boolean isLoggedIn(UUID uuid) {
        String sql = "SELECT is_logged_in FROM players WHERE uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getBoolean("is_logged_in");
        } catch (SQLException e) {}
        return false;
    }
    
    // === СЕССИИ ===
    
    public void saveSession(UUID uuid, String name, String ip, long expiry) {
        String sql = "INSERT OR REPLACE INTO sessions (uuid, name, ip, expiry) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, name);
            stmt.setString(3, ip);
            stmt.setTimestamp(4, new Timestamp(expiry));
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to save session: " + e.getMessage());
        }
    }
    
    public SessionData getSession(UUID uuid) {
        String sql = "SELECT * FROM sessions WHERE uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new SessionData(
                    UUID.fromString(rs.getString("uuid")),
                    rs.getString("name"),
                    rs.getString("ip"),
                    rs.getTimestamp("expiry").getTime()
                );
            }
        } catch (SQLException e) {}
        return null;
    }
    
    public void deleteSession(UUID uuid) {
        String sql = "DELETE FROM sessions WHERE uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.executeUpdate();
        } catch (SQLException e) {}
    }
    
    public void deleteOldSessions() {
        String sql = "DELETE FROM sessions WHERE expiry < CURRENT_TIMESTAMP";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {}
    }
    
    // === ЛОГИ ===
    
    public void logAction(UUID uuid, String action, String details) {
        String sql = "INSERT INTO logs (uuid, action, details) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid != null ? uuid.toString() : null);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
        } catch (SQLException e) {}
    }
    
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to close database: " + e.getMessage());
        }
    }
    
    public Connection getConnection() {
        return connection;
    }
    
    public static class SessionData {
        public final UUID uuid;
        public final String name;
        public final String ip;
        public final long expiry;
        
        public SessionData(UUID uuid, String name, String ip, long expiry) {
            this.uuid = uuid;
            this.name = name;
            this.ip = ip;
            this.expiry = expiry;
        }
    }
}
