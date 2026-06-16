package com.zenex.auth.managers;

import com.zenex.auth.ZenexAuth;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ReminderManager {
    
    private final ZenexAuth plugin;
    private final Map<UUID, BukkitTask> reminders = new HashMap<>();
    private int interval;
    private String message;
    private String registerMessage;
    private String loginMessage;
    
    public ReminderManager(ZenexAuth plugin) {
        this.plugin = plugin;
        loadConfig();
    }
    
    private void loadConfig() {
        interval = plugin.getConfig().getInt("reminders.interval", 5);
        message = plugin.getConfig().getString("reminders.message", "&e🔐 Пожалуйста, войдите или зарегистрируйтесь!");
        registerMessage = plugin.getConfig().getString("reminders.register-message", "&e🔐 Вы не зарегистрированы! Используйте &6/register <пароль> <повтор>");
        loginMessage = plugin.getConfig().getString("reminders.login-message", "&e🔐 Войдите в аккаунт! Используйте &6/login <пароль>");
    }
    
    public void startReminders(Player player) {
        UUID uuid = player.getUniqueId();
        stopReminders(player);
        
        boolean isRegistered = plugin.getRegistrationManager().isRegistered(uuid);
        String msg = isRegistered ? loginMessage : registerMessage;
        
        BukkitTask task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) {
                stopReminders(player);
                return;
            }
            player.sendMessage(msg.replace("&", "§"));
        }, 20L * interval, 20L * interval);
        
        reminders.put(uuid, task);
    }
    
    public void stopReminders(Player player) {
        UUID uuid = player.getUniqueId();
        BukkitTask task = reminders.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }
    
    public void stopAll() {
        for (BukkitTask task : reminders.values()) {
            task.cancel();
        }
        reminders.clear();
    }
    
    public void reload() {
        stopAll();
        loadConfig();
    }
}
