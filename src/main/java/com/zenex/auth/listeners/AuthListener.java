package com.zenex.auth.listeners;

import com.zenex.auth.ZenexAuth;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

public class AuthListener implements Listener {
    
    private final ZenexAuth plugin;
    
    public AuthListener(ZenexAuth plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        // Проверяем сессию
        if (plugin.getSessionManager().hasValidSession(player)) {
            // Восстанавливаем сессию
            player.sendMessage(plugin.getMessageManager().getMessage("session-restored")
                .replace("{player}", player.getName()));
            plugin.getDatabaseManager().setLoggedIn(player.getUniqueId(), true);
            return;
        }
        
        // Применяем защиту
        plugin.getProtectionManager().applyProtection(player);
        
        // Запускаем боссбар
        plugin.getBossBarManager().startTimer(player);
        
        // Запускаем напоминания
        plugin.getReminderManager().startReminders(player);
        
        // Сообщение о необходимости авторизации
        if (!plugin.getRegistrationManager().isRegistered(player.getUniqueId())) {
            player.sendMessage(plugin.getMessageManager().getMessage("reminder-register"));
        } else {
            player.sendMessage(plugin.getMessageManager().getMessage("reminder-login"));
        }
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        
        // Убираем защиту
        plugin.getProtectionManager().removeProtection(player);
        
        // Убираем боссбар
        plugin.getBossBarManager().removeBossBar(player);
        
        // Останавливаем напоминания
        plugin.getReminderManager().stopReminders(player);
    }
    
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getProtectionManager().isFrozen(player)) {
            // Отменяем движение
            event.setCancelled(true);
            
            // Отправляем сообщение
            if (event.getFrom().distance(event.getTo()) > 0.1) {
                player.sendMessage(plugin.getMessageManager().getMessage("error-frozen"));
            }
        }
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getProtectionManager().isBlockInteractions() && 
            plugin.getProtectionManager().isFrozen(player)) {
            event.setCancelled(true);
        }
    }
    
    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getProtectionManager().isBlockInteractions() && 
            plugin.getProtectionManager().isFrozen(player)) {
            event.setCancelled(true);
        }
    }
    
    @EventHandler
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getProtectionManager().isBlockCommands() && 
            plugin.getProtectionManager().isFrozen(player)) {
            
            String command = event.getMessage().toLowerCase();
            // Разрешаем только /login и /register
            if (!command.startsWith("/login") && 
                !command.startsWith("/l ") && 
                !command.startsWith("/register") && 
                !command.startsWith("/reg ")) {
                event.setCancelled(true);
                player.sendMessage(plugin.getMessageManager().getMessage("error-blocked-command"));
            }
        }
    }
    
    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        
        if (plugin.getProtectionManager().isFrozen(player)) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().getMessage("error-frozen"));
        }
    }
}
