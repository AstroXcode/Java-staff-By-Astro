package com.maghrebsmp.staffmode.model;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class PlayerStateSnapshot {

    private final ItemStack[] storageContents;
    private final ItemStack[] armorContents;
    private final ItemStack offHandItem;
    private final GameMode gameMode;
    private final boolean allowFlight;
    private final boolean flying;
    private final double health;
    private final int foodLevel;
    private final float saturation;

    private PlayerStateSnapshot(
            ItemStack[] storageContents,
            ItemStack[] armorContents,
            ItemStack offHandItem,
            GameMode gameMode,
            boolean allowFlight,
            boolean flying,
            double health,
            int foodLevel,
            float saturation
    ) {
        this.storageContents = storageContents;
        this.armorContents = armorContents;
        this.offHandItem = offHandItem;
        this.gameMode = gameMode;
        this.allowFlight = allowFlight;
        this.flying = flying;
        this.health = health;
        this.foodLevel = foodLevel;
        this.saturation = saturation;
    }

    public static PlayerStateSnapshot capture(Player player) {
        PlayerInventory inv = player.getInventory();
        return new PlayerStateSnapshot(
                cloneArray(inv.getStorageContents()),
                cloneArray(inv.getArmorContents()),
                cloneItem(inv.getItemInOffHand()),
                player.getGameMode(),
                player.getAllowFlight(),
                player.isFlying(),
                player.getHealth(),
                player.getFoodLevel(),
                player.getSaturation()
        );
    }

    public void restore(Player player) {
        PlayerInventory inv = player.getInventory();
        inv.clear();
        inv.setStorageContents(cloneArray(storageContents));
        inv.setArmorContents(cloneArray(armorContents));
        inv.setItemInOffHand(cloneItem(offHandItem));

        player.setGameMode(gameMode);
        player.setAllowFlight(allowFlight);
        if (allowFlight) {
            player.setFlying(flying);
        } else {
            player.setFlying(false);
        }

        double maxHealth = player.getMaxHealth();
        player.setHealth(Math.min(Math.max(health, 0.5), maxHealth));
        player.setFoodLevel(foodLevel);
        player.setSaturation(saturation);
        player.updateInventory();
    }

    private static ItemStack[] cloneArray(ItemStack[] source) {
        if (source == null) {
            return new ItemStack[0];
        }
        ItemStack[] copy = new ItemStack[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = cloneItem(source[i]);
        }
        return copy;
    }

    private static ItemStack cloneItem(ItemStack item) {
        return item == null ? null : item.clone();
    }
}
