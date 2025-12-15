package com.clockplugin.listeners;

import com.clockplugin.ClockPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;

public class SleepListener implements Listener {

    private final ClockPlugin plugin;

    public SleepListener(ClockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerBedEnter(PlayerBedEnterEvent event) {
        if (event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();

        if (!plugin.getConfig().getBoolean("alarm.required", true)) {
            return;
        }

        double radius = plugin.getConfig().getDouble("alarm.radius", 5.0);
        boolean hasAlarm = plugin.getAlarmManager().hasAlarmNearby(
            event.getBed().getLocation(),
            radius
        );

        if (!hasAlarm) {
            event.setCancelled(true);
            String message = plugin.getConfig().getString("messages.no-alarm",
                "§cДля сна необходим будильник рядом с кроватью!");
            player.sendMessage(message);
            return;
        }

        int totalPlayers = 0;
        int sleepingPlayers = 0;

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getWorld().equals(player.getWorld())) {
                totalPlayers++;
                if (p.isSleeping() || p.equals(player)) {
                    sleepingPlayers++;
                }
            }
        }

        double requiredPercentage = plugin.getConfig().getDouble("sleep.required-percentage", 50.0) / 100.0;
        int requiredPlayers = (int) Math.ceil(totalPlayers * requiredPercentage);

        if (sleepingPlayers >= requiredPlayers) {
            String message = plugin.getConfig().getString("messages.sleep-success",
                "§aДостаточно игроков спит! Начинается смена времени...");
            Bukkit.broadcastMessage(message);
        } else {
            String message = plugin.getConfig().getString("messages.sleep-progress",
                "§e%sleeping%/%required% игроков спит. Нужно ещё %needed% для смены времени.")
                .replace("%sleeping%", String.valueOf(sleepingPlayers))
                .replace("%required%", String.valueOf(requiredPlayers))
                .replace("%needed%", String.valueOf(requiredPlayers - sleepingPlayers));
            player.sendMessage(message);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerBedLeave(PlayerBedLeaveEvent event) {
        Player player = event.getPlayer();
        player.clearActivePotionEffects();
    }
}
