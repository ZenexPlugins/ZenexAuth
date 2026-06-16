package com.zenex.auth;

import com.zenex.auth.commands.*;
import com.zenex.auth.listeners.AuthListener;
import com.zenex.auth.managers.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class ZenexAuth extends JavaPlugin {
    
    private static ZenexAuth instance;
    private DatabaseManager databaseManager;
    private RegistrationManager registrationManager;
    private SessionManager sessionManager;
    private BossBarManager bossBarManager;
    private ReminderManager reminderManager;
    private ProtectionManager protectionManager;
    private MessageManager messageManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Сохранение конфигов
        saveDefaultConfig();
        saveResource("messages.yml", false);
        
        // Инициализация менеджеров
        messageManager = new MessageManager(this);
        databaseManager = new DatabaseManager(this);
        databaseManager.initialize();
        
        registrationManager = new RegistrationManager(this);
        sessionManager = new SessionManager(this);
        bossBarManager = new BossBarManager(this);
        reminderManager = new ReminderManager(this);
        protectionManager = new ProtectionManager(this);
        
        // Регистрация команд
        getCommand("register").setExecutor(new RegisterCommand(this));
        getCommand("login").setExecutor(new LoginCommand(this));
        getCommand("changepassword").setExecutor(new ChangePasswordCommand(this));
        getCommand("za").setExecutor(new AdminCommand(this));
        
        // Регистрация слушателей
        Bukkit.getPluginManager().registerEvents(new AuthListener(this), this);
        
        getLogger().info("✅ ZenexAuth v" + getDescription().getVersion() + " enabled!");
        getLogger().info("❤️ ZenexPlugins - Premium Quality Plugins");
    }
    
    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        if (bossBarManager != null) {
            bossBarManager.removeAll();
        }
        getLogger().info("ZenexAuth disabled!");
    }
    
    public static ZenexAuth getInstance() {
        return instance;
    }
    
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    
    public RegistrationManager getRegistrationManager() {
        return registrationManager;
    }
    
    public SessionManager getSessionManager() {
        return sessionManager;
    }
    
    public BossBarManager getBossBarManager() {
        return bossBarManager;
    }
    
    public ReminderManager getReminderManager() {
        return reminderManager;
    }
    
    public ProtectionManager getProtectionManager() {
        return protectionManager;
    }
    
    public MessageManager getMessageManager() {
        return messageManager;
    }
}
