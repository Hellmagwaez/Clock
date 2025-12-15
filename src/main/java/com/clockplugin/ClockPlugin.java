package com.clockplugin;

import com.clockplugin.commands.ClockCommand;
import com.clockplugin.listeners.ClockListener;
import com.clockplugin.listeners.SleepListener;
import com.clockplugin.managers.AlarmManager;
import org.bukkit.plugin.java.JavaPlugin;

public class ClockPlugin extends JavaPlugin {

    private static ClockPlugin instance;
    private AlarmManager alarmManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        alarmManager = new AlarmManager(this);

        getServer().getPluginManager().registerEvents(new ClockListener(this), this);
        getServer().getPluginManager().registerEvents(new SleepListener(this), this);

        getCommand("clockadmin").setExecutor(new ClockCommand(this));

        getLogger().info("ClockPlugin успешно загружен!");
    }

    @Override
    public void onDisable() {
        if (alarmManager != null) {
            alarmManager.saveAlarms();
        }
        getLogger().info("ClockPlugin выключен!");
    }

    public static ClockPlugin getInstance() {
        return instance;
    }

    public AlarmManager getAlarmManager() {
        return alarmManager;
    }
}
