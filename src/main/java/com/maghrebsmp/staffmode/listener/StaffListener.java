package com.maghrebsmp.staffmode.listener;

import com.maghrebsmp.staffmode.config.ConfigManager;
import com.maghrebsmp.staffmode.manager.FreezeManager;
import com.maghrebsmp.staffmode.manager.InvseeManager;
import com.maghrebsmp.staffmode.manager.StaffManager;
import com.maghrebsmp.staffmode.manager.VanishManager;
import com.maghrebsmp.staffmode.model.StaffTool;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

public final class StaffListener implements Listener {

    private final Plugin plugin;
    private final ConfigManager configManager;
    private final StaffManager staffManager;
    private final VanishManager vanishManager;
    private final FreezeManager freezeManager;
    private final InvseeManager invseeManager;

    public StaffListener(
            Plugin plugin,
            ConfigManager configManager,
            StaffManager staffManager,
            VanishManager vanishManager,
            FreezeManager freezeManager,
            InvseeManager invseeManager
    ) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.staffManager = staffManager;
        this.vanishManager = vanishManager;
        this.freezeManager = freezeManager;
        this.invseeManager = invseeManager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        vanishManager.applyVisibilityForJoiningPlayer(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        staffManager.handleQuit(player);
        freezeManager.handleQuit(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (staffManager.isInStaffMode(player)
                || StaffTool.fromItem(plugin, event.getItemDrop().getItemStack()).isPresent()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player
                && staffManager.isInStaffMode(player)
                && configManager.getBoolean("staff-mode.prevent-item-pickup", true)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof InvseeManager.InvseeHolder) {
            event.setCancelled(true);
            return;
        }

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (staffManager.isInStaffMode(player)) {
            if (configManager.getBoolean("staff-mode.prevent-inventory-modify", true)
                    || StaffTool.fromItem(plugin, event.getCurrentItem()).isPresent()
                    || StaffTool.fromItem(plugin, event.getCursor()).isPresent()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof InvseeManager.InvseeHolder) {
            event.setCancelled(true);
            return;
        }

        if (event.getWhoClicked() instanceof Player player
                && staffManager.isInStaffMode(player)
                && configManager.getBoolean("staff-mode.prevent-inventory-modify", true)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSwapHandItems(PlayerSwapHandItemsEvent event) {
        if (staffManager.isInStaffMode(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (staffManager.isInStaffMode(player)) {
            event.setCancelled(true);
            player.setFireTicks(0);
        } else if (freezeManager.isFrozen(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager)) {
            return;
        }
        if (freezeManager.isFrozen(damager)) {
            event.setCancelled(true);
            return;
        }
        if (staffManager.isInStaffMode(damager)
                && configManager.getBoolean("staff-mode.prevent-pvp-damage", true)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player && staffManager.isInStaffMode(player)) {
            event.setCancelled(true);
            player.setFoodLevel(20);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (staffManager.isInStaffMode(player)) {
            event.getDrops().clear();
            event.setKeepInventory(true);
            event.setKeepLevel(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        if (!staffManager.isInStaffMode(player)) {
            return;
        }

        Optional<StaffTool> toolOpt = StaffTool.fromItem(plugin, event.getItem());
        if (toolOpt.isEmpty()) {
            return;
        }

        event.setCancelled(true);
        switch (toolOpt.get()) {
            case RANDOM_TELEPORT -> staffManager.randomTeleport(player);
            case VANISH_TOGGLE -> {
                if (!player.hasPermission("staffmode.vanish")) {
                    configManager.send(player, "no-permission");
                    return;
                }
                boolean vanished = vanishManager.toggleVanish(player);
                staffManager.refreshVanishTool(player);
                configManager.send(player, vanished ? "vanish.enabled" : "vanish.disabled");
            }
            case EXIT_STAFF -> staffManager.disableStaffMode(player);
            default -> {
                // Entity-targeted tools are handled in onPlayerInteractEntity
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player staff = event.getPlayer();
        if (!staffManager.isInStaffMode(staff)) {
            return;
        }
        if (!(event.getRightClicked() instanceof Player target)) {
            return;
        }

        ItemStack held = staff.getInventory().getItemInMainHand();
        Optional<StaffTool> toolOpt = StaffTool.fromItem(plugin, held);
        if (toolOpt.isEmpty()) {
            return;
        }

        event.setCancelled(true);
        switch (toolOpt.get()) {
            case INSPECT_INVENTORY -> {
                if (!staff.hasPermission("staffmode.invsee")) {
                    configManager.send(staff, "no-permission");
                    return;
                }
                invseeManager.openInventory(staff, target);
            }
            case FREEZE_PLAYER -> {
                if (!staff.hasPermission("staffmode.freeze")) {
                    configManager.send(staff, "no-permission");
                    return;
                }
                freezeManager.toggleFreeze(target, staff);
            }
            default -> {
                // Non-entity tools are handled in onPlayerInteract
            }
        }
    }
}
