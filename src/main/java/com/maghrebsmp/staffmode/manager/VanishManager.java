package com.maghrebsmp.staffmode.manager;

import com.maghrebsmp.staffmode.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class VanishManager {

    private final Plugin plugin;
    private final ConfigManager configManager;
    private final Set<UUID> vanishedPlayers = new HashSet<>();

    public VanishManager(Plugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    public boolean isVanished(Player player) {
        return vanishedPlayers.contains(player.getUniqueId());
    }

    public boolean toggleVanish(Player player) {
        boolean next = !isVanished(player);
        setVanished(player, next);
        return next;
    }

    public void setVanished(Player player, boolean vanished) {
        if (vanished) {
            vanishedPlayers.add(player.getUniqueId());
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (other.equals(player)) {
                    continue;
                }
                if (!canSeeVanished(other)) {
                    other.hidePlayer(plugin, player);
                } else {
                    other.showPlayer(plugin, player);
                }
            }
        } else {
            vanishedPlayers.remove(player.getUniqueId());
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (!other.equals(player)) {
                    other.showPlayer(plugin, player);
                }
            }
        }
    }

    public void applyVisibilityForJoiningPlayer(Player joining) {
        for (UUID uuid : vanishedPlayers) {
            Player vanished = Bukkit.getPlayer(uuid);
            if (vanished == null || !vanished.isOnline() || vanished.equals(joining)) {
                continue;
            }
            if (!canSeeVanished(joining)) {
                joining.hidePlayer(plugin, vanished);
            } else {
                joining.showPlayer(plugin, vanished);
            }
        }
    }

    public void refreshAllVisibility() {
        for (UUID uuid : vanishedPlayers) {
            Player vanished = Bukkit.getPlayer(uuid);
            if (vanished != null && vanished.isOnline()) {
                setVanished(vanished, true);
            }
        }
    }

    public void handleQuit(Player player) {
        vanishedPlayers.remove(player.getUniqueId());
    }

    public void unvanishAll() {
        for (UUID uuid : new HashSet<>(vanishedPlayers)) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                setVanished(player, false);
            }
        }
        vanishedPlayers.clear();
    }

    public Set<UUID> getVanishedPlayers() {
        return Collections.unmodifiableSet(vanishedPlayers);
    }

    private boolean canSeeVanished(Player viewer) {
        if (!configManager.getBoolean("vanish.see-other-staff", true)) {
            return false;
        }
        return viewer.hasPermission("staffmode.vanish") || viewer.hasPermission("staffmode.use");
    }
}
