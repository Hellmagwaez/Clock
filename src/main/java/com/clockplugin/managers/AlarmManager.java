package com.clockplugin.managers;

import com.clockplugin.ClockPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class AlarmManager {

    private final ClockPlugin plugin;
    private final Set<Location> alarmLocations;
    private final File alarmsFile;
    private FileConfiguration alarmsConfig;

    public AlarmManager(ClockPlugin plugin) {
        this.plugin = plugin;
        this.alarmLocations = new HashSet<>();
        this.alarmsFile = new File(plugin.getDataFolder(), "alarms.yml");
        loadAlarms();
    }

    public void addAlarm(Location location) {
        alarmLocations.add(location);
        saveAlarms();
    }

    public void removeAlarm(Location location) {
        alarmLocations.remove(location);
        saveAlarms();
    }

    public boolean hasAlarmNearby(Location location, double radius) {
        for (Location alarmLoc : alarmLocations) {
            if (alarmLoc.getWorld().equals(location.getWorld())) {
                if (alarmLoc.distance(location) <= radius) {
                    return true;
                }
            }
        }
        return false;
    }

    public ItemStack createAlarmClock() {
        ItemStack alarm = new ItemStack(Material.CLOCK);
        var meta = alarm.getItemMeta();
        if (meta != null) {
            String name = plugin.getConfig().getString("alarm.name", "§6Будильник");
            List<String> lore = plugin.getConfig().getStringList("alarm.lore");
            meta.setDisplayName(name);
            meta.setLore(lore);
            meta.setCustomModelData(plugin.getConfig().getInt("alarm.custom-model-data", 1));
            alarm.setItemMeta(meta);
        }
        return alarm;
    }

    public boolean isAlarmClock(ItemStack item) {
        if (item == null || item.getType() != Material.CLOCK) {
            return false;
        }
        var meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        return meta.hasCustomModelData() &&
               meta.getCustomModelData() == plugin.getConfig().getInt("alarm.custom-model-data", 1);
    }

    public void loadAlarms() {
        if (!alarmsFile.exists()) {
            try {
                alarmsFile.getParentFile().mkdirs();
                alarmsFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        alarmsConfig = YamlConfiguration.loadConfiguration(alarmsFile);
        alarmLocations.clear();

        List<?> locations = alarmsConfig.getList("alarms");
        if (locations != null) {
            for (Object obj : locations) {
                if (obj instanceof String) {
                    Location loc = parseLocation((String) obj);
                    if (loc != null) {
                        alarmLocations.add(loc);
                    }
                }
            }
        }
    }

    public void saveAlarms() {
        List<String> locations = new ArrayList<>();
        for (Location loc : alarmLocations) {
            locations.add(serializeLocation(loc));
        }
        alarmsConfig.set("alarms", locations);

        try {
            alarmsConfig.save(alarmsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String serializeLocation(Location loc) {
        return loc.getWorld().getName() + "," +
               loc.getBlockX() + "," +
               loc.getBlockY() + "," +
               loc.getBlockZ();
    }

    private Location parseLocation(String str) {
        try {
            String[] parts = str.split(",");
            return new Location(
                plugin.getServer().getWorld(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3])
            );
        } catch (Exception e) {
            return null;
        }
    }

    public Set<Location> getAlarmLocations() {
        return new HashSet<>(alarmLocations);
    }
}
