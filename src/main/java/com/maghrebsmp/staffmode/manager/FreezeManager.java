package com.maghrebsmp.staffmode.manager;

import com.maghrebsmp.staffmode.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class FreezeManager {

    private final Plugin plugin;
    private final ConfigManager configManager;
    private final Set<UUID> frozenPlayers = new HashSet<>();
    private BukkitTask reminderTask;

    public FreezeManager(Plugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        startReminderTask();
    }

    public boolean isFrozen(Player player) {
        return frozenPlayers.contains(player.getUniqueId());
    }

    public boolean toggleFreeze(Player target, CommandSender staff) {
        if (isFrozen(target)) {
            unfreeze(target, staff);
            return false;
        } else {
            freeze(target, staff);
            return true;
        }
    }

    public void freeze(Player target, CommandSender staff) {
        frozenPlayers.add(target.getUniqueId());
        configManager.send(staff, "freeze.staff-froze", "%player%", target.getName());
        configManager.send(target, "freeze.target-frozen");

        if (configManager.getBoolean("freeze.show-title", true)) {
            target.sendTitle(
                    configManager.getMessage("freeze.title"),
                    configManager.getMessage("freeze.subtitle"),
                    5, 60, 10
            );
        }
    }

    public void unfreeze(Player target, CommandSender staff) {
        frozenPlayers.remove(target.getUniqueId());
        configManager.send(staff, "freeze.staff-unfroze", "%player%", target.getName());
        configManager.send(target, "freeze.target-unfrozen");
        target.resetTitle();
    }

    public void handleQuit(Player player) {
        if (!frozenPlayers.remove(player.getUniqueId())) {
            return;
        }
        String alert = configManager.getMessage("freeze.quit-while-frozen", "%player%", player.getName());
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission("staffmode.freeze")) {
                online.sendMessage(alert);
            }
        }
        plugin.getLogger().warning(player.getName() + " disconnected while frozen!");
    }

    public void clearAll() {
        for (UUID uuid : new HashSet<>(frozenPlayers)) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                player.resetTitle();
            }
        }
        frozenPlayers.clear();
        if (reminderTask != null) {
            reminderTask.cancel();
            reminderTask = null;
        }
    }

    public void reload() {
        if (reminderTask != null) {
            reminderTask.cancel();
            reminderTask = null;
        }
        startReminderTask();
    }

    public Set<UUID> getFrozenPlayers() {
        return Collections.unmodifiableSet(frozenPlayers);
    }

    private void startReminderTask() {
        int intervalSeconds = configManager.getInt("freeze.reminder-interval-seconds", 5);
        if (intervalSeconds <= 0) {
            return;
        }
        long ticks = intervalSeconds * 20L;
        reminderTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (frozenPlayers.isEmpty()) {
                return;
            }
            for (UUID uuid : frozenPlayers) {
                Player target = Bukkit.getPlayer(uuid);
                if (target != null && target.isOnline()) {
                    configManager.send(target, "freeze.target-frozen");
                }
            }
        }, ticks, ticks);
    }
}
