package com.maghrebsmp.staffmode.model;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

public enum StaffTool {
    RANDOM_TELEPORT("random-teleport"),
    INSPECT_INVENTORY("inspect-inventory"),
    FREEZE_PLAYER("freeze-player"),
    VANISH_TOGGLE("vanish-toggle"),
    EXIT_STAFF("exit-staff");

    private static final String KEY_NAME = "staff_tool";
    private final String configKey;

    StaffTool(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigKey() {
        return configKey;
    }

    public static NamespacedKey getKey(Plugin plugin) {
        return new NamespacedKey(plugin, KEY_NAME);
    }

    public static void tag(Plugin plugin, ItemStack item, StaffTool tool) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(getKey(plugin), PersistentDataType.STRING, tool.name());
            item.setItemMeta(meta);
        }
    }

    public static Optional<StaffTool> fromItem(Plugin plugin, ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return Optional.empty();
        }
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        String value = pdc.get(getKey(plugin), PersistentDataType.STRING);
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(StaffTool.valueOf(value));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
