package com.maghrebsmp.staffmode.command;

import com.maghrebsmp.staffmode.config.ConfigManager;
import com.maghrebsmp.staffmode.manager.FreezeManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FreezeCommand implements CommandExecutor, TabCompleter {

    private final ConfigManager configManager;
    private final FreezeManager freezeManager;

    public FreezeCommand(ConfigManager configManager, FreezeManager freezeManager) {
        this.configManager = configManager;
        this.freezeManager = freezeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("staffmode.freeze")) {
            configManager.send(sender, "no-permission");
            return true;
        }

        if (args.length < 1) {
            configManager.send(sender, "freeze.usage");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null || !target.isOnline()) {
            configManager.send(sender, "player-not-found", "%player%", args[0]);
            return true;
        }

        if (sender instanceof Player staff && staff.equals(target)) {
            configManager.send(sender, "freeze.cannot-freeze-self");
            return true;
        }

        if (target.hasPermission("staffmode.freeze.exempt") && !sender.isOp()) {
            configManager.send(sender, "freeze.exempt", "%player%", target.getName());
            return true;
        }

        freezeManager.toggleFreeze(target, sender);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !sender.hasPermission("staffmode.freeze")) {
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
