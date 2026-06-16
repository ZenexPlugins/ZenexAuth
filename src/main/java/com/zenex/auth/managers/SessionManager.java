package com.zenex.auth.managers;

import com.zenex.auth.ZenexAuth;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SessionManager {
    
    private final ZenexAuth plugin;
    private final Map<UUID, SessionData> sessions = new HashMap<>();
    private long sessionDuration;
    private boolean sessionsEnabled;
    private boolean ipBased;
    
    public SessionManager(ZenexAuth plugin) {
        this.plugin = plugin;
        loadConfig();
        loadSessions();
        startCleanupTask();
    }
    
    private void loadConfig() {
        sessionsEnabled = plugin.getConfig().getBoolean("sessions.enabled", true);
        sessionDuration = plugin.getConfig().getInt("sessions.duration-hours", 6) * 3600L * 1000L;
        ipBased = plugin.getConfig().getBoolean("sessions.ip-based", true);
    }
    
    public void createSession(Player player) {
        if (!sessionsEnabled) return;
        
        UUID uuid = player.getUniqueId();
        String ip = player.getAddress().getAddress().getHostAddress();
        long expiry = System.currentTimeMillis() + sessionDuration;
        
        SessionData session = new SessionData(uuid, player.getName(), ip, expiry);
        sessions.put(uuid, session);
        plugin.getDatabaseManager().saveSession(uuid, player.getName(), ip, expiry);
    }
    
    public boolean hasValidSession(Player player) {
        if (!sessionsEnabled) return false;
        
        SessionData session = sessions.get(player.getUniqueId());
        if (session == null) {
            // Пробуем загрузить из БД
            DatabaseManager.SessionData dbSession = plugin.getDatabaseManager().getSession(player.getUniqueId());
            if (dbSession != null) {
                session = new SessionData(dbSession.uuid, dbSession.name, dbSession.ip, dbSession.expiry);
                sessions.put(player.getUniqueId(), session);
            }
        }
        
        if (session == null) return false;
        
        // Проверка по IP
        if (ipBased) {
            String currentIp = player.getAddress().getAddress().getHostAddress();
            if (!session.ip.equals(currentIp)) {
                sessions.remove(player.getUniqueId());
                plugin.getDatabaseManager().deleteSession(player.getUniqueId());
                return false;
            }
        }
        
        // Проверка истечения
        if (System.currentTimeMillis() > session.expiry) {
            sessions.remove(player.getUniqueId());
            plugin.getDatabaseManager().deleteSession(player.getUniqueId());
            return false;
        }
        
        return true;
    }
    
    public void removeSession(Player player) {
        sessions.remove(player.getUniqueId());
        plugin.getDatabaseManager().deleteSession(player.getUniqueId());
    }
    
    public void extendSession(Player player) {
        if (!sessionsEnabled) return;
        
        UUID uuid = player.getUniqueId();
        String ip = player.getAddress().getAddress().getHostAddress();
        long expiry = System.currentTimeMillis() + sessionDuration;
        
        SessionData session = new SessionData(uuid, player.getName(), ip, expiry);
        sessions.put(uuid, session);
        plugin.getDatabaseManager().saveSession(uuid, player.getName(), ip, expiry);
    }
    
    private void loadSessions() {
        if (!plugin.getConfig().getBoolean("sessions.save-between-restarts", true)) return;
        
        // Очищаем старые сессии
        plugin.getDatabaseManager().deleteOldSessions();
        
        // Загружаем активные сессии
        // TODO: Загрузить все активные сессии из БД
    }
    
    private void startCleanupTask() {
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            sessions.entrySet().removeIf(entry -> now > entry.getValue().expiry);
        }, 6000L, 6000L); // Каждые 5 минут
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
