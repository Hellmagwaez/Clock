package com.clockplugin.commands;

import com.clockplugin.ClockPlugin;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClockCommand implements CommandExecutor, TabCompleter {

    private final ClockPlugin plugin;

    public ClockCommand(ClockPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("clockplugin.admin")) {
            sender.sendMessage(plugin.getConfig().getString("messages.no-permission",
                "§cУ вас нет прав для использования этой команды!"));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload":
                plugin.reloadConfig();
                plugin.getAlarmManager().loadAlarms();
                sender.sendMessage(plugin.getConfig().getString("messages.reload",
                    "§aКонфигурация плагина перезагружена!"));
                break;

            case "give":
                if (args.length < 2) {
                    sender.sendMessage("§cИспользование: /clockadmin give <игрок> [количество]");
                    return true;
                }

                Player target = plugin.getServer().getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(plugin.getConfig().getString("messages.player-not-found",
                        "§cИгрок не найден!"));
                    return true;
                }

                int amount = 1;
                if (args.length >= 3) {
                    try {
                        amount = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        sender.sendMessage("§cНекорректное количество!");
                        return true;
                    }
                }

                ItemStack alarm = plugin.getAlarmManager().createAlarmClock();
                alarm.setAmount(amount);
                target.getInventory().addItem(alarm);

                sender.sendMessage(plugin.getConfig().getString("messages.alarm-given",
                    "§aБудильник выдан игроку %player%!")
                    .replace("%player%", target.getName()));
                target.sendMessage(plugin.getConfig().getString("messages.alarm-received",
                    "§aВы получили будильник!"));
                break;

            case "list":
                int count = plugin.getAlarmManager().getAlarmLocations().size();
                sender.sendMessage("§eВсего установлено будильников: §6" + count);
                break;

            case "clear":
                if (args.length < 2) {
                    sender.sendMessage("§cИспользование: /clockadmin clear <world|all>");
                    return true;
                }

                if (args[1].equalsIgnoreCase("all")) {
                    int removed = plugin.getAlarmManager().getAlarmLocations().size();
                    plugin.getAlarmManager().getAlarmLocations().clear();
                    plugin.getAlarmManager().saveAlarms();
                    sender.sendMessage("§aУдалено будильников: §6" + removed);
                } else {
                    String worldName = args[1];
                    int removed = 0;
                    List<Location> toRemove = new ArrayList<>();

                    for (Location loc : plugin.getAlarmManager().getAlarmLocations()) {
                        if (loc.getWorld() != null && loc.getWorld().getName().equalsIgnoreCase(worldName)) {
                            toRemove.add(loc);
                            removed++;
                        }
                    }

                    for (Location loc : toRemove) {
                        plugin.getAlarmManager().removeAlarm(loc);
                    }

                    sender.sendMessage("§aУдалено будильников в мире §6" + worldName + "§a: §6" + removed);
                }
                break;

            case "info":
                sender.sendMessage("§e§l=== ClockPlugin Информация ===");
                sender.sendMessage("§7Версия: §f" + plugin.getDescription().getVersion());
                sender.sendMessage("§7Радиус будильника: §f" + plugin.getConfig().getDouble("alarm.radius"));
                sender.sendMessage("§7Требуется будильник: §f" + plugin.getConfig().getBoolean("alarm.required"));
                sender.sendMessage("§7Процент для сна: §f" + plugin.getConfig().getDouble("sleep.required-percentage") + "%");
                sender.sendMessage("§7Установлено будильников: §f" + plugin.getAlarmManager().getAlarmLocations().size());
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§e§l=== ClockPlugin Команды ===");
        sender.sendMessage("§6/clockadmin reload §7- Перезагрузить конфигурацию");
        sender.sendMessage("§6/clockadmin give <игрок> [количество] §7- Выдать будильник");
        sender.sendMessage("§6/clockadmin list §7- Список всех будильников");
        sender.sendMessage("§6/clockadmin clear <world|all> §7- Удалить будильники");
        sender.sendMessage("§6/clockadmin info §7- Информация о плагине");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("reload", "give", "list", "clear", "info"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("give")) {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    completions.add(player.getName());
                }
            } else if (args[0].equalsIgnoreCase("clear")) {
                completions.add("all");
                plugin.getServer().getWorlds().forEach(world -> completions.add(world.getName()));
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            completions.addAll(Arrays.asList("1", "5", "10", "64"));
        }

        return completions;
    }
}
