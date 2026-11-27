package com.maghrebsmp.staffmode.command;

import com.maghrebsmp.staffmode.config.ConfigManager;
import com.maghrebsmp.staffmode.manager.InvseeManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class InvseeCommand implements CommandExecutor, TabCompleter {

    private final ConfigManager configManager;
    private final InvseeManager invseeManager;

    public InvseeCommand(ConfigManager configManager, InvseeManager invseeManager) {
        this.configManager = configManager;
        this.invseeManager = invseeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            configManager.send(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("staffmode.invsee")) {
            configManager.send(player, "no-permission");
            return true;
        }

        if (args.length < 1) {
            configManager.send(player, "invsee.usage");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null || !target.isOnline()) {
            configManager.send(player, "player-not-found", "%player%", args[0]);
            return true;
        }

        if (player.equals(target)) {
            configManager.send(player, "invsee.cannot-inspect-self");
            return true;
        }

        invseeManager.openInventory(player, target);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !sender.hasPermission("staffmode.invsee")) {
            return Collections.emptyList();
        }
        String prefix = args[0].toLowerCase();
        List<String> matches = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getName().toLowerCase().startsWith(prefix)) {
                matches.add(player.getName());
            }
        }
        return matches;
    }
}
