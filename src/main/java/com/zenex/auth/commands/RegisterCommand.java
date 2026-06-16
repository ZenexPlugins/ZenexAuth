package com.zenex.auth.commands;

import com.zenex.auth.ZenexAuth;
import com.zenex.auth.managers.RegistrationManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RegisterCommand implements CommandExecutor {
    
    private final ZenexAuth plugin;
    
    public RegisterCommand(ZenexAuth plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageManager().getMessage("error-player-only"));
            return true;
        }
        
        Player player = (Player) sender;
        
        // Проверка на уже зарегистрированного
        if (plugin.getRegistrationManager().isRegistered(player.getUniqueId())) {
            player.sendMessage(plugin.getMessageManager().getMessage("register-already"));
            return true;
        }
        
        if (args.length < 2) {
            player.sendMessage(plugin.getMessageManager().getMessage("register-usage"));
            return true;
        }
        
        String password = args[0];
        String confirmPassword = args[1];
        String ip = player.getAddress().getAddress().getHostAddress();
        
        RegistrationManager.RegisterResult result = plugin.getRegistrationManager().registerPlayer(
            player.getUniqueId(),
            player.getName(),
            password,
            confirmPassword,
            ip
        );
        
        if (result.isSuccess()) {
            player.sendMessage(plugin.getMessageManager().getMessage("register-success"));
            
            // Вход после регистрации
            plugin.getProtectionManager().removeProtection(player);
            plugin.getSessionManager().createSession(player);
            plugin.getBossBarManager().removeBossBar(player);
            plugin.getReminderManager().stopReminders(player);
            plugin.getDatabaseManager().setLoggedIn(player.getUniqueId(), true);
        } else {
            String message = plugin.getMessageManager().getMessage(result.getMessageKey());
            if (result.getValue() != null) {
                message = message.replace("{min}", result.getValue()).replace("{max}", result.getValue());
            }
            player.sendMessage(message);
        }
        
        return true;
    }
}
