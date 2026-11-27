package com.maghrebsmp.staffmode.command;

import com.maghrebsmp.staffmode.config.ConfigManager;
import com.maghrebsmp.staffmode.manager.FreezeManager;
import com.maghrebsmp.staffmode.manager.StaffManager;
import com.maghrebsmp.staffmode.manager.VanishManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public final class StaffCommand implements CommandExecutor, TabCompleter {

    private final ConfigManager configManager;
    private final StaffManager staffManager;
    private final VanishManager vanishManager;
    private final FreezeManager freezeManager;

    public StaffCommand(
            ConfigManager configManager,
            StaffManager staffManager,
            VanishManager vanishManager,
            FreezeManager freezeManager
    ) {
        this.configManager = configManager;
        this.staffManager = staffManager;
        this.vanishManager = vanishManager;
        this.freezeManager = freezeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("staffmode.admin")) {
                configManager.send(sender, "no-permission");
                return true;
            }
            configManager.reload();
            freezeManager.reload();
            vanishManager.refreshAllVisibility();
            configManager.send(sender, "reload-success");
            return true;
        }

        if (!(sender instanceof Player player)) {
            configManager.send(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("staffmode.use")) {
            configManager.send(player, "no-permission");
            return true;
        }

        staffManager.toggleStaffMode(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("staffmode.admin")) {
            if ("reload".startsWith(args[0].toLowerCase())) {
                return List.of("reload");
            }
        }
        return Collections.emptyList();
    }
}
