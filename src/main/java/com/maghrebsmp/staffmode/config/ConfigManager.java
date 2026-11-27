package com.maghrebsmp.staffmode.config;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        this.config = plugin.getConfig();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public String getPrefix() {
        return color(config.getString("messages.prefix", "&8[&bStaffMode&8] &r"));
    }

    public String getMessage(String path, String... replacements) {
        String raw = config.getString("messages." + path, "&cMissing message: " + path);
        if (replacements.length % 2 == 0) {
            for (int i = 0; i < replacements.length; i += 2) {
                raw = raw.replace(replacements[i], replacements[i + 1]);
            }
        }
        return color(raw.replace("%prefix%", getPrefix()));
    }

    public void send(CommandSender sender, String path, String... replacements) {
        String msg = getMessage(path, replacements);
        if (!msg.isEmpty()) {
            sender.sendMessage(msg);
        }
    }

    public List<String> getColoredList(String path) {
        List<String> list = config.getStringList(path);
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(ConfigManager::color).collect(Collectors.toList());
    }

    public String getString(String path, String def) {
        return color(config.getString(path, def));
    }

    public Material getMaterial(String path, Material def) {
        String name = config.getString(path);
        if (name == null || name.isBlank()) {
            return def;
        }
        Material mat = Material.matchMaterial(name.trim().toUpperCase());
        return mat != null ? mat : def;
    }

    public int getInt(String path, int def) {
        return config.getInt(path, def);
    }

    public boolean getBoolean(String path, boolean def) {
        return config.getBoolean(path, def);
    }

    @SuppressWarnings("deprecation")
    public static String color(String text) {
        if (text == null) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
