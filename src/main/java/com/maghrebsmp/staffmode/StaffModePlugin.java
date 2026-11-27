package com.maghrebsmp.staffmode;

import com.maghrebsmp.staffmode.command.FreezeCommand;
import com.maghrebsmp.staffmode.command.InvseeCommand;
import com.maghrebsmp.staffmode.command.StaffCommand;
import com.maghrebsmp.staffmode.command.VanishCommand;
import com.maghrebsmp.staffmode.config.ConfigManager;
import com.maghrebsmp.staffmode.listener.FreezeListener;
import com.maghrebsmp.staffmode.listener.StaffListener;
import com.maghrebsmp.staffmode.manager.FreezeManager;
import com.maghrebsmp.staffmode.manager.InvseeManager;
import com.maghrebsmp.staffmode.manager.StaffManager;
import com.maghrebsmp.staffmode.manager.VanishManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffModePlugin extends JavaPlugin {

    private ConfigManager configManager;
    private VanishManager vanishManager;
    private FreezeManager freezeManager;
    private InvseeManager invseeManager;
    private StaffManager staffManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.vanishManager = new VanishManager(this, configManager);
        this.freezeManager = new FreezeManager(this, configManager);
        this.invseeManager = new InvseeManager(this, configManager);
        this.staffManager = new StaffManager(this, configManager, vanishManager);

        registerCommands();
        registerListeners();

        getLogger().info("StaffMode enabled for Maghreb SMP.");
    }

    @Override
    public void onDisable() {
        if (staffManager != null) {
            staffManager.restoreAll();
        }
        if (freezeManager != null) {
            freezeManager.clearAll();
        }
        if (invseeManager != null) {
            invseeManager.shutdown();
        }
        getLogger().info("StaffMode disabled. All staff states restored.");
    }

    private void registerCommands() {
        StaffCommand staffCommand = new StaffCommand(configManager, staffManager, vanishManager, freezeManager);
        bindCommand("staff", staffCommand);

        VanishCommand vanishCommand = new VanishCommand(configManager, vanishManager, staffManager);
        bindCommand("vanish", vanishCommand);

        FreezeCommand freezeCommand = new FreezeCommand(configManager, freezeManager);
        bindCommand("freeze", freezeCommand);

        InvseeCommand invseeCommand = new InvseeCommand(configManager, invseeManager);
        bindCommand("invsee", invseeCommand);
    }

    private void bindCommand(String name, Object handler) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().severe("Command '" + name + "' is missing from plugin.yml!");
            return;
        }
        if (handler instanceof org.bukkit.command.CommandExecutor executor) {
            command.setExecutor(executor);
        }
        if (handler instanceof org.bukkit.command.TabCompleter completer) {
            command.setTabCompleter(completer);
        }
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new StaffListener(this, configManager, staffManager, vanishManager, freezeManager, invseeManager), this);
        pm.registerEvents(new FreezeListener(configManager, freezeManager), this);
    }
}
