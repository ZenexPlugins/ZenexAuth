package com.zenex.auth.commands;

import com.zenex.auth.ZenexAuth;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ChangePasswordCommand implements CommandExecutor {
    
    private final ZenexAuth plugin;
    
    public ChangePasswordCommand(ZenexAuth plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageManager().getMessage("error-player-only"));
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length < 2) {
            player.sendMessage(plugin.getMessageManager().getMessage("changepassword-usage"));
            return true;
        }
        
        String oldPassword = args[0];
        String newPassword = args[1];
        
        boolean success = plugin.getRegistrationManager().changePassword(
            player.getUniqueId(),
            oldPassword,
            newPassword
        );
        
        if (success) {
            player.sendMessage(plugin.getMessageManager().getMessage("changepassword-success"));
        } else {
            player.sendMessage(plugin.getMessageManager().getMessage("changepassword-wrong"));
        }
        
        return true;
    }
}
