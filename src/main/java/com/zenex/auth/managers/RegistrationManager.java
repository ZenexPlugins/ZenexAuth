package com.zenex.auth.managers;

import com.zenex.auth.ZenexAuth;
import com.zenex.auth.utils.PasswordValidator;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.mindrot.jbcrypt.BCrypt;
import java.util.UUID;

public class RegistrationManager {
    
    private final ZenexAuth plugin;
    private final PasswordValidator validator;
    
    public RegistrationManager(ZenexAuth plugin) {
        this.plugin = plugin;
        this.validator = new PasswordValidator(plugin);
    }
    
    public RegisterResult registerPlayer(UUID uuid, String name, String password, String confirm, String ip) {
        DatabaseManager db = plugin.getDatabaseManager();
        
        // Проверка на существование
        if (db.playerExists(uuid)) {
            return new RegisterResult(false, "register-already", null);
        }
        
        // Проверка паролей
        if (!password.equals(confirm)) {
            return new RegisterResult(false, "register-password-mismatch", null);
        }
        
        // Валидация пароля
        PasswordValidator.ValidationResult validation = validator.validate(password);
        if (!validation.isValid()) {
            return new RegisterResult(false, validation.getKey(), validation.getValue());
        }
        
        // Хеширование пароля
        String hashed = BCrypt.hashpw(password, BCrypt.gensalt());
        db.createPlayer(uuid, name, hashed);
        
        plugin.getDatabaseManager().logAction(uuid, "REGISTER", "Игрок зарегистрировался");
        
        return new RegisterResult(true, "register-success", null);
    }
    
    public LoginResult loginPlayer(UUID uuid, String password, String ip) {
        DatabaseManager db = plugin.getDatabaseManager();
        String hashed = db.getPasswordHash(uuid);
        
        if (hashed == null) {
            return new LoginResult(false, "error-not-registered", null, 0);
        }
        
        if (BCrypt.checkpw(password, hashed)) {
            db.updateLastLogin(uuid, ip);
            db.setLoggedIn(uuid, true);
            plugin.getDatabaseManager().logAction(uuid, "LOGIN", "Игрок вошёл в аккаунт");
            return new LoginResult(true, "login-success", null, 0);
        }
        
        return new LoginResult(false, "login-failed", null, 0);
    }
    
    public boolean isRegistered(UUID uuid) {
        return plugin.getDatabaseManager().playerExists(uuid);
    }
    
    public boolean changePassword(UUID uuid, String oldPassword, String newPassword) {
        DatabaseManager db = plugin.getDatabaseManager();
        String hashed = db.getPasswordHash(uuid);
        
        if (hashed == null || !BCrypt.checkpw(oldPassword, hashed)) {
            return false;
        }
        
        String newHashed = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        // TODO: Обновить пароль в БД
        return true;
    }
    
    public void resetPlayer(UUID uuid) {
        DatabaseManager db = plugin.getDatabaseManager();
        
        // Сбрасываем сессию
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            plugin.getSessionManager().removeSession(player);
        }
        
        // Сбрасываем статус входа
        db.setLoggedIn(uuid, false);
        
        // Удаляем сессию из БД
        db.deleteSession(uuid);
        
        // Логируем действие
        db.logAction(uuid, "RESET", "Аккаунт сброшен администратором");
        
        // Если игрок онлайн, применяем защиту
        if (player != null && player.isOnline()) {
            plugin.getProtectionManager().applyProtection(player);
            plugin.getBossBarManager().startTimer(player);
            plugin.getReminderManager().startReminders(player);
            player.sendMessage(plugin.getMessageManager().getMessage("admin-reset")
                .replace("{player}", player.getName()));
        }
    }
    
    public void unregisterPlayer(UUID uuid) {
        DatabaseManager db = plugin.getDatabaseManager();
        
        // Удаляем сессию
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            plugin.getSessionManager().removeSession(player);
            plugin.getProtectionManager().removeProtection(player);
            plugin.getBossBarManager().removeBossBar(player);
            plugin.getReminderManager().stopReminders(player);
        }
        
        // Удаляем из БД
        db.deleteSession(uuid);
        // TODO: Удалить игрока из таблицы players
        
        // Логируем
        db.logAction(uuid, "UNREGISTER", "Аккаунт удалён администратором");
        
        if (player != null && player.isOnline()) {
            player.kickPlayer("§cВаш аккаунт был удалён администратором!");
        }
    }
    
    public static class RegisterResult {
        private final boolean success;
        private final String messageKey;
        private final String value;
        
        public RegisterResult(boolean success, String messageKey, String value) {
            this.success = success;
            this.messageKey = messageKey;
            this.value = value;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessageKey() { return messageKey; }
        public String getValue() { return value; }
    }
    
    public static class LoginResult {
        private final boolean success;
        private final String messageKey;
        private final String value;
        private final int attempts;
        
        public LoginResult(boolean success, String messageKey, String value, int attempts) {
            this.success = success;
            this.messageKey = messageKey;
            this.value = value;
            this.attempts = attempts;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessageKey() { return messageKey; }
        public String getValue() { return value; }
        public int getAttempts() { return attempts; }
    }
}
