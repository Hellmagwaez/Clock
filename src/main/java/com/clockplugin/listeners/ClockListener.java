package com.clockplugin.listeners;

import com.clockplugin.ClockPlugin;
import com.clockplugin.utils.TimeUtils;
import org.bukkit.Material;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class ClockListener implements Listener {

    private final ClockPlugin plugin;

    public ClockListener(ClockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item.getType() == Material.CLOCK && !plugin.getAlarmManager().isAlarmClock(item)) {
            event.setCancelled(true);

            long worldTime = player.getWorld().getTime();
            String currentTime = TimeUtils.getFormattedTime(worldTime);
            String timeUntilNight = TimeUtils.getTimeUntilNight(worldTime);

            String message = plugin.getConfig().getString("messages.clock-info",
                "§e⏰ Текущее время: %time%\n§6☾ До ночи: %until-night%")
                .replace("%time%", currentTime)
                .replace("%until-night%", timeUntilNight);

            player.sendMessage(message);
        }
    }

    @EventHandler
    public void onItemFramePlace(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame)) {
            return;
        }

        ItemFrame frame = (ItemFrame) event.getRightClicked();
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (plugin.getAlarmManager().isAlarmClock(item)) {
            plugin.getAlarmManager().addAlarm(frame.getLocation());

            String message = plugin.getConfig().getString("messages.alarm-placed",
                "§aБудильник успешно установлен!");
            player.sendMessage(message);
        }
    }

    @EventHandler
    public void onItemFrameBreak(HangingBreakEvent event) {
        if (!(event.getEntity() instanceof ItemFrame)) {
            return;
        }

        ItemFrame frame = (ItemFrame) event.getEntity();
        ItemStack item = frame.getItem();

        if (plugin.getAlarmManager().isAlarmClock(item)) {
            plugin.getAlarmManager().removeAlarm(frame.getLocation());
        }
    }
}
