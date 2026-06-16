package com.zenex.auth.commands;

import com.zenex.auth.ZenexAuth;
import com.zenex.auth.managers.RegistrationManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LoginCommand implements CommandExecutor {
    
    private final ZenexAuth plugin;
    
    public LoginCommand(ZenexAuth plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageManager().getMessage("error-player-only"));
            return true;
        }
        
        Player player = (Player) sender;
        
        // Проверка на регистрацию
        if (!plugin.getRegistrationManager().isRegistered(player.getUniqueId())) {
            player.sendMessage(plugin.getMessageManager().getMessage("error-not-registered"));
            return true;
        }
        
        if (args.length < 1) {
            player.sendMessage(plugin.getMessageManager().getMessage("login-usage"));
            return true;
        }
        
        String password = args[0];
        String ip = player.getAddress().getAddress().getHostAddress();
        
        RegistrationManager.LoginResult result = plugin.getRegistrationManager().loginPlayer(
            player.getUniqueId(),
            password,
            ip
        );
        
        if (result.isSuccess()) {
            String message = plugin.getMessageManager().getMessage("login-success")
                .replace("{player}", player.getName());
            player.sendMessage(message);
            
            // Снимаем защиту
            plugin.getProtectionManager().removeProtection(player);
            
            // Создаём сессию
            plugin.getSessionManager().createSession(player);
            
            // Убираем боссбар
            plugin.getBossBarManager().removeBossBar(player);
            
            // Останавливаем напоминания
            plugin.getReminderManager().stopReminders(player);
            
            // Устанавливаем статус
            plugin.getDatabaseManager().setLoggedIn(player.getUniqueId(), true);
            
        } else {
            String message = plugin.getMessageManager().getMessage(result.getMessageKey());
            if (result.getValue() != null) {
                message = message.replace("{value}", result.getValue());
            }
            player.sendMessage(message);
        }
        
        return true;
    }
}
