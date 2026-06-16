package com.zenex.auth.managers;

import com.zenex.auth.ZenexAuth;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BossBarManager {
    
    private final ZenexAuth plugin;
    private final Map<UUID, BossBarData> activeBossBars = new HashMap<>();
    private boolean enabled;
    private BarColor color;
    private BarStyle style;
    private String message;
    private int timeout;
    
    public BossBarManager(ZenexAuth plugin) {
        this.plugin = plugin;
        loadConfig();
    }
    
    private void loadConfig() {
        enabled = plugin.getConfig().getBoolean("bossbar.enabled", true);
        String colorStr = plugin.getConfig().getString("bossbar.color", "RED");
        String styleStr = plugin.getConfig().getString("bossbar.style", "SOLID");
        message = plugin.getConfig().getString("bossbar.message", "&c&l⏳ &eОсталось: &f{time} &c&l⏳");
        timeout = plugin.getConfig().getInt("bossbar.timeout", 60);
        
        try {
            color = BarColor.valueOf(colorStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            color = BarColor.RED;
        }
        
        try {
            style = BarStyle.valueOf(styleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            style = BarStyle.SOLID;
        }
    }
    
    public void startTimer(Player player) {
        if (!enabled) return;
        
        UUID uuid = player.getUniqueId();
        BossBar bossBar = Bukkit.createBossBar(
            getFormattedMessage(timeout),
            color,
            style
        );
        bossBar.addPlayer(player);
        bossBar.setProgress(1.0);
        
        BossBarData data = new BossBarData(bossBar, timeout);
        activeBossBars.put(uuid, data);
        
        // Запускаем обновление
        data.task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) {
                removeBossBar(player);
                return;
            }
            
            data.timeLeft--;
            if (data.timeLeft <= 0) {
                removeBossBar(player);
                player.kickPlayer(plugin.getMessageManager().getMessage("bossbar-timeout"));
                return;
            }
            
            double progress = (double) data.timeLeft / timeout;
            bossBar.setProgress(Math.max(0, progress));
            bossBar.setTitle(getFormattedMessage(data.timeLeft));
        }, 0L, 20L);
    }
    
    public void removeBossBar(Player player) {
        UUID uuid = player.getUniqueId();
        BossBarData data = activeBossBars.remove(uuid);
        if (data != null) {
            if (data.task != null) {
                data.task.cancel();
            }
            if (data.bossBar != null) {
                data.bossBar.removeAll();
                data.bossBar.setVisible(false);
            }
        }
    }
    
    public void removeAll() {
        for (BossBarData data : activeBossBars.values()) {
            if (data.task != null) {
                data.task.cancel();
            }
            if (data.bossBar != null) {
                data.bossBar.removeAll();
                data.bossBar.setVisible(false);
            }
        }
        activeBossBars.clear();
    }
    
    private String getFormattedMessage(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        String time = String.format("%d:%02d", minutes, secs);
        return message.replace("{time}", time).replace("&", "§");
    }
    
    public void reload() {
        removeAll();
        loadConfig();
    }
    
    private static class BossBarData {
        BossBar bossBar;
        int timeLeft;
        BukkitTask task;
        
        BossBarData(BossBar bossBar, int timeLeft) {
            this.bossBar = bossBar;
            this.timeLeft = timeLeft;
        }
    }
}
