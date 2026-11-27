package com.maghrebsmp.staffmode.manager;

import com.maghrebsmp.staffmode.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

public final class InvseeManager {

    private final Plugin plugin;
    private final ConfigManager configManager;
    private BukkitTask refreshTask;

    public InvseeManager(Plugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        startRefreshTask();
    }

    public void openInventory(Player staff, Player target) {
        String title = configManager.getMessage("invsee.gui-title", "%player%", target.getName());
        InvseeHolder holder = new InvseeHolder(target.getUniqueId());
        Inventory gui = Bukkit.createInventory(holder, 45, title);
        holder.setInventory(gui);

        populate(gui, target);
        staff.openInventory(gui);
    }

    public void populate(Inventory gui, Player target) {
        PlayerInventory targetInv = target.getInventory();
        ItemStack[] storage = targetInv.getStorageContents();
        for (int i = 0; i < 36 && i < storage.length; i++) {
            gui.setItem(i, storage[i] != null ? storage[i].clone() : null);
        }

        ItemStack[] armor = targetInv.getArmorContents();
        gui.setItem(36, armorSlotOrPlaceholder(armor, 3, "&7Empty Helmet"));
        gui.setItem(37, armorSlotOrPlaceholder(armor, 2, "&7Empty Chestplate"));
        gui.setItem(38, armorSlotOrPlaceholder(armor, 1, "&7Empty Leggings"));
        gui.setItem(39, armorSlotOrPlaceholder(armor, 0, "&7Empty Boots"));

        ItemStack offHand = targetInv.getItemInOffHand();
        if (offHand != null && !offHand.getType().isAir()) {
            gui.setItem(40, offHand.clone());
        } else {
            gui.setItem(40, createPane(Material.LIGHT_GRAY_STAINED_GLASS_PANE, "&7Empty Offhand"));
        }

        ItemStack filler = createPane(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int slot = 41; slot < 45; slot++) {
            gui.setItem(slot, filler);
        }
    }

    public void shutdown() {
        if (refreshTask != null) {
            refreshTask.cancel();
            refreshTask = null;
        }
    }

    private void startRefreshTask() {
        refreshTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                Inventory top = viewer.getOpenInventory().getTopInventory();
                if (top.getHolder() instanceof InvseeHolder holder) {
                    Player target = Bukkit.getPlayer(holder.getTargetUuid());
                    if (target == null || !target.isOnline()) {
                        viewer.closeInventory();
                        configManager.send(viewer, "invsee.target-offline");
                    } else {
                        populate(top, target);
                    }
                }
            }
        }, 10L, 10L);
    }

    private ItemStack armorSlotOrPlaceholder(ItemStack[] armor, int index, String placeholderName) {
        if (armor != null && index < armor.length && armor[index] != null && !armor[index].getType().isAir()) {
            return armor[index].clone();
        }
        return createPane(Material.LIGHT_GRAY_STAINED_GLASS_PANE, placeholderName);
    }

    private ItemStack createPane(Material material, String name) {
        ItemStack pane = new ItemStack(material);
        ItemMeta meta = pane.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ConfigManager.color(name));
            pane.setItemMeta(meta);
        }
        return pane;
    }

    public static final class InvseeHolder implements InventoryHolder {
        private final UUID targetUuid;
        private Inventory inventory;

        public InvseeHolder(UUID targetUuid) {
            this.targetUuid = targetUuid;
        }

        public UUID getTargetUuid() {
            return targetUuid;
        }

        public void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
