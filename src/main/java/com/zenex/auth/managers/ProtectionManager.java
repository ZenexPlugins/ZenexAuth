package com.zenex.auth.managers;

import com.zenex.auth.ZenexAuth;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProtectionManager {
    
    private final ZenexAuth plugin;
    private final Map<UUID, Boolean> frozenPlayers = new HashMap<>();
    private boolean blindnessEnabled;
    private boolean invulnerabilityEnabled;
    private boolean freezeEnabled;
    private boolean blockCommandsEnabled;
    private boolean blockInteractionsEnabled;
    
    public ProtectionManager(ZenexAuth plugin) {
        this.plugin = plugin;
        loadConfig();
    }
    
    private void loadConfig() {
        blindnessEnabled = plugin.getConfig().getBoolean("protection.blindness", true);
        invulnerabilityEnabled = plugin.getConfig().getBoolean("protection.invulnerability", true);
        freezeEnabled = plugin.getConfig().getBoolean("protection.freeze", true);
        blockCommandsEnabled = plugin.getConfig().getBoolean("protection.block-commands", true);
        blockInteractionsEnabled = plugin.getConfig().getBoolean("protection.block-interactions", true);
    }
    
    public void applyProtection(Player player) {
        // Слепота
        if (blindnessEnabled) {
            player.addPotionEffect(new PotionEffect(
                PotionEffectType.BLINDNESS,
                Integer.MAX_VALUE,
                1,
                false,
                false
            ));
        }
        
        // Неуязвимость
        if (invulnerabilityEnabled) {
            player.setInvulnerable(true);
        }
        
        // Заморозка
        if (freezeEnabled) {
            frozenPlayers.put(player.getUniqueId(), true);
        }
    }
    
    public void removeProtection(Player player) {
        // Убираем слепоту
        if (blindnessEnabled) {
            player.removePotionEffect(PotionEffectType.BLINDNESS);
        }
        
        // Убираем неуязвимость
        if (invulnerabilityEnabled) {
            player.setInvulnerable(false);
        }
        
        // Размораживаем
        if (freezeEnabled) {
            frozenPlayers.remove(player.getUniqueId());
        }
    }
    
    public boolean isFrozen(Player player) {
        return frozenPlayers.containsKey(player.getUniqueId());
    }
    
    public boolean isBlockCommands() {
        return blockCommandsEnabled;
    }
    
    public boolean isBlockInteractions() {
        return blockInteractionsEnabled;
    }
    
    public void reload() {
        loadConfig();
    }
}
