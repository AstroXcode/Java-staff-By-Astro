package com.maghrebsmp.staffmode.manager;

import com.maghrebsmp.staffmode.config.ConfigManager;
import com.maghrebsmp.staffmode.model.PlayerStateSnapshot;
import com.maghrebsmp.staffmode.model.StaffTool;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class StaffManager {

    private final Plugin plugin;
    private final ConfigManager configManager;
    private final VanishManager vanishManager;
    private final Map<UUID, PlayerStateSnapshot> activeStaff = new HashMap<>();

    public StaffManager(Plugin plugin, ConfigManager configManager, VanishManager vanishManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.vanishManager = vanishManager;
    }

    public boolean isInStaffMode(Player player) {
        return activeStaff.containsKey(player.getUniqueId());
    }

    public boolean toggleStaffMode(Player player) {
        if (isInStaffMode(player)) {
            disableStaffMode(player);
            return false;
        } else {
            enableStaffMode(player);
            return true;
        }
    }

    public void enableStaffMode(Player player) {
        if (isInStaffMode(player)) {
            return;
        }
        PlayerStateSnapshot snapshot = PlayerStateSnapshot.capture(player);
        activeStaff.put(player.getUniqueId(), snapshot);

        player.getInventory().clear();
        player.getInventory().setArmorContents(new ItemStack[4]);
        player.getInventory().setItemInOffHand(null);

        GameMode staffGameMode = parseGameMode(configManager.getString("staff-mode.gamemode", "SURVIVAL"));
        player.setGameMode(staffGameMode);

        if (configManager.getBoolean("staff-mode.allow-flight", true)) {
            player.setAllowFlight(true);
            player.setFlying(true);
        }

        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.setFireTicks(0);

        if (configManager.getBoolean("staff-mode.auto-vanish", true)) {
            vanishManager.setVanished(player, true);
        }

        giveStaffTools(player);
        player.updateInventory();
        configManager.send(player, "staff.enabled");
    }

    public void disableStaffMode(Player player) {
        PlayerStateSnapshot snapshot = activeStaff.remove(player.getUniqueId());
        if (snapshot == null) {
            return;
        }

        snapshot.restore(player);
        if (configManager.getBoolean("staff-mode.auto-vanish", true)) {
            vanishManager.setVanished(player, false);
        }

        configManager.send(player, "staff.disabled");
    }

    public void handleQuit(Player player) {
        PlayerStateSnapshot snapshot = activeStaff.remove(player.getUniqueId());
        if (snapshot != null) {
            snapshot.restore(player);
        }
        vanishManager.handleQuit(player);
    }

    public void restoreAll() {
        for (Map.Entry<UUID, PlayerStateSnapshot> entry : new HashMap<>(activeStaff).entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null && player.isOnline()) {
                entry.getValue().restore(player);
                configManager.send(player, "staff.disabled");
            }
        }
        activeStaff.clear();
        vanishManager.unvanishAll();
    }

    public void giveStaffTools(Player player) {
        player.getInventory().clear();
        for (StaffTool tool : StaffTool.values()) {
            String basePath = "tools." + tool.getConfigKey();
            if (!configManager.getBoolean(basePath + ".enabled", true)) {
                continue;
            }
            int slot = configManager.getInt(basePath + ".slot", defaultSlot(tool));
            if (slot < 0 || slot > 35) {
                continue;
            }
            player.getInventory().setItem(slot, buildToolItem(player, tool));
        }
    }

    public ItemStack buildToolItem(Player player, StaffTool tool) {
        String basePath = "tools." + tool.getConfigKey();
        Material material;
        String name;

        if (tool == StaffTool.VANISH_TOGGLE) {
            boolean vanished = vanishManager.isVanished(player);
            String stateKey = vanished ? ".vanished" : ".visible";
            material = configManager.getMaterial(
                    basePath + stateKey + ".material",
                    vanished ? Material.LIME_DYE : Material.GRAY_DYE
            );
            name = configManager.getString(
                    basePath + stateKey + ".name",
                    vanished ? "&aVanish: &lON" : "&cVanish: &lOFF"
            );
        } else {
            material = configManager.getMaterial(basePath + ".material", defaultMaterial(tool));
            name = configManager.getString(basePath + ".name", defaultName(tool));
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            List<String> lore = configManager.getColoredList(basePath + ".lore");
            if (!lore.isEmpty()) {
                meta.setLore(lore);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }
        StaffTool.tag(plugin, item, tool);
        return item;
    }

    public void refreshVanishTool(Player player) {
        if (!isInStaffMode(player)) {
            return;
        }
        String basePath = "tools." + StaffTool.VANISH_TOGGLE.getConfigKey();
        if (!configManager.getBoolean(basePath + ".enabled", true)) {
            return;
        }
        int slot = configManager.getInt(basePath + ".slot", defaultSlot(StaffTool.VANISH_TOGGLE));
        if (slot >= 0 && slot <= 35) {
            player.getInventory().setItem(slot, buildToolItem(player, StaffTool.VANISH_TOGGLE));
            player.updateInventory();
        }
    }

    public void randomTeleport(Player staff) {
        List<Player> candidates = new ArrayList<>();
        boolean excludeStaff = configManager.getBoolean("random-teleport.exclude-staff", true);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.equals(staff)) {
                continue;
            }
            if (excludeStaff && isInStaffMode(online)) {
                continue;
            }
            candidates.add(online);
        }

        if (candidates.isEmpty() && excludeStaff) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.equals(staff)) {
                    candidates.add(online);
                }
            }
        }

        if (candidates.isEmpty()) {
            configManager.send(staff, "random-teleport.no-players");
            return;
        }

        Player target = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
        staff.teleport(target.getLocation());
        configManager.send(staff, "random-teleport.teleported", "%player%", target.getName());
    }

    private GameMode parseGameMode(String name) {
        if (name == null) {
            return GameMode.SURVIVAL;
        }
        try {
            return GameMode.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return GameMode.SURVIVAL;
        }
    }

    private int defaultSlot(StaffTool tool) {
        return switch (tool) {
            case RANDOM_TELEPORT -> 0;
            case INSPECT_INVENTORY -> 1;
            case FREEZE_PLAYER -> 2;
            case VANISH_TOGGLE -> 7;
            case EXIT_STAFF -> 8;
        };
    }

    private Material defaultMaterial(StaffTool tool) {
        return switch (tool) {
            case RANDOM_TELEPORT -> Material.COMPASS;
            case INSPECT_INVENTORY -> Material.BOOK;
            case FREEZE_PLAYER -> Material.PACKED_ICE;
            case VANISH_TOGGLE -> Material.LIME_DYE;
            case EXIT_STAFF -> Material.RED_DYE;
        };
    }

    private String defaultName(StaffTool tool) {
        return switch (tool) {
            case RANDOM_TELEPORT -> "&bRandom Teleport";
            case INSPECT_INVENTORY -> "&eInspect Inventory";
            case FREEZE_PLAYER -> "&bFreeze Player";
            case VANISH_TOGGLE -> "&aVanish Toggle";
            case EXIT_STAFF -> "&cExit Staff Mode";
        };
    }
}
