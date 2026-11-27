package com.maghrebsmp.staffmode.command;

import com.maghrebsmp.staffmode.config.ConfigManager;
import com.maghrebsmp.staffmode.manager.StaffManager;
import com.maghrebsmp.staffmode.manager.VanishManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public final class VanishCommand implements CommandExecutor, TabCompleter {

    private final ConfigManager configManager;
    private final VanishManager vanishManager;
    private final StaffManager staffManager;

    public VanishCommand(ConfigManager configManager, VanishManager vanishManager, StaffManager staffManager) {
        this.configManager = configManager;
        this.vanishManager = vanishManager;
        this.staffManager = staffManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            configManager.send(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("staffmode.vanish")) {
            configManager.send(player, "no-permission");
            return true;
        }

        boolean vanished = vanishManager.toggleVanish(player);
        staffManager.refreshVanishTool(player);
        configManager.send(player, vanished ? "vanish.enabled" : "vanish.disabled");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return Collections.emptyList();
    }
}
