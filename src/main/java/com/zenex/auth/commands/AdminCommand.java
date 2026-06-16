package com.zenex.auth.commands;

import com.zenex.auth.ZenexAuth;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AdminCommand implements CommandExecutor {
    
    private final ZenexAuth plugin;
    
    public AdminCommand(ZenexAuth plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("zenexauth.admin")) {
            sender.sendMessage(plugin.getMessageManager().getMessage("error-no-permission"));
            return true;
        }
        
        if (args.length == 0) {
            sender.sendMessage(plugin.getMessageManager().getMessage("admin-usage"));
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "reload":
                plugin.reloadConfig();
                plugin.getMessageManager().reload();
                plugin.getBossBarManager().reload();
                plugin.getReminderManager().reload();
                plugin.getProtectionManager().reload();
                sender.sendMessage(plugin.getMessageManager().getMessage("admin-reload"));
                break;
                
            case "reset":
                if (args.length < 2) {
                    sender.sendMessage(plugin.getMessageManager().getMessage("admin-reset-usage"));
                    return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(plugin.getMessageManager().getMessage("admin-player-not-found"));
                    return true;
                }
                plugin.getRegistrationManager().resetPlayer(target.getUniqueId());
                sender.sendMessage(plugin.getMessageManager().getMessage("admin-reset")
                    .replace("{player}", target.getName()));
                break;
                
            case "info":
                if (args.length < 2) {
                    sender.sendMessage("§c/za info <игрок>");
                    return true;
                }
                target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(plugin.getMessageManager().getMessage("admin-player-not-found"));
                    return true;
                }
                // TODO: Показать информацию
                sender.sendMessage(plugin.getMessageManager().getMessage("admin-info")
                    .replace("{player}", target.getName()));
                break;
                
            default:
                sender.sendMessage(plugin.getMessageManager().getMessage("admin-usage"));
        }
        return true;
    }
}
