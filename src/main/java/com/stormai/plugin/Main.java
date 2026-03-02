package com.stormai.plugin;

import com.stormai.plugin.commands.WandCommand;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private WandManager wandManager;

    @Override
    public void onLoad() {
        // Plugin loads – initialize manager
        wandManager = new WandManager(this);
        wandManager.loadWands();
    }

    @Override
    public void onEnable() {
        // Register the /wand command
        getCommand("wand").setExecutor(new WandCommand(this));
        getCommand("wand").setTabCompleter(new WandCommand(this));

        // Ensure config.yml exists
        saveDefaultConfig();
    }

    @Override
    public void onDisable() {
        // Cleanup if needed
    }

    /** Provides global access to wand data */
    public WandManager getWandManager() {
        return wandManager;
    }
}