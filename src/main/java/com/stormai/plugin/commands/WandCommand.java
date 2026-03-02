package com.stormai.plugin.commands;

import com.stormai.plugin.Main;
import com.stormai.plugin.Wand;
import com.stormai.plugin.WandManager;
import org.bukkit.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.ItemFlag;
import org.bukkit.plugin.Plugin;
import java.util.*;

public class WandCommand implements CommandExecutor, TabCompleter {

    private final Plugin plugin;
    private final WandManager manager;

    public WandCommand(Plugin plugin) {
        this.plugin = plugin;
        this.manager = ((Main) plugin).getWandManager();
        plugin.getServer().getPluginCommand("wand").setTabCompleter(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Only players may use this command.");
            return true;
        }

        // Permission checks
        if (args.length == 0) {
            p.sendMessage(ChatColor.YELLOW + "Use /wand <give|list|reload>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give" -> handleGive(p, label, args);
            case "list" -> handleList(p);
            case "reload" -> handleReload(p);
            default -> p.sendMessage(ChatColor.RED + "Unknown subcommand. Use /wand <give|list|reload>");
        }
        return true;
    }

    private void handleGive(Player p, String label, String[] args) {
        if (!p.hasPermission("mysticwands.give")) {
            p.sendMessage(ChatColor.RED + "You do not have permission.");
            return;
        }
        if (args.length < 3) {
            p.sendMessage(ChatColor.YELLOW + "Usage: /wand give <player> <wandtype>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        String type = args[2].toUpperCase();

        if (target == null) {
            p.sendMessage(ChatColor.RED + "Player not found.");
            return;
        }

        Wand wand = manager.getWand(type);
        if (wand == null) {
            p.sendMessage(ChatColor.RED + "No wand with ID '" + type + "' defined.");
            return;
        }

        // Build the item
        ItemStack item = new ItemStack(wand.getMaterial());
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + wand.getDisplayName());
        meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Damage: " + wand.getDamage(),
                ChatColor.GRAY + "Radius: " + wand.getRadius(),
                ChatColor.GRAY + "Mana: " + wand.getManaCost(),
                ChatColor.GRAY + "Cooldown: " + wand.getCooldownSeconds() + "s"
        ));
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.setCustomModelData(wand.getCustomModelData());
        item.setItemMeta(meta);

        target.getInventory().addItem(item);
        p.sendMessage(ChatColor.GREEN + "Given " + wand.getDisplayName() + " to " + target.getName() + ".");
    }

    private void handleList(Player p) {
        if (!p.hasPermission("mysticwands.list")) {
            p.sendMessage(ChatColor.RED + "You do not have permission.");
            return;
        }
        p.sendMessage(ChatColor.YELLOW + "Registered wands:");
        manager.getRegisteredIds().forEach(id -> {
            Wand w = manager.getWand(id);
            p.sendMessage(ChatColor.GRAY + " - " + w.getId() + ": " + w.getDisplayName());
        });
    }

    private void handleReload(Player p) {
        if (!p.hasPermission("mysticwands.reload")) {
            p.sendMessage(ChatColor.RED + "You do not have permission.");
            return;
        }
        manager.loadWands();
        p.sendMessage(ChatColor.GREEN + "Wand configuration reloaded.");
    }

    /* ---------- Tab Completion ---------- */
    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            return new java.util.ArrayList<>(Arrays.asList("give", "list", "reload"));
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("give")) {
                return new java.util.ArrayList<>();
            }
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            // Player name suggestions could be added here
            return new java.util.ArrayList<>();
        }
        return new java.util.ArrayList<>();
    }
}