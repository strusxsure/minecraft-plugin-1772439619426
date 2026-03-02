package com.stormai.plugin;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.*;

public class WandManager {

    private final Plugin plugin;
    private final Map<String, Wand> wands = new HashMap<>();
    private final Map<java.util.UUID, Map<String, Long>> playerCooldowns = new HashMap<>();
    private final Map<java.util.UUID, Integer> playerMana = new HashMap<>();

    public WandManager(Plugin plugin) {
        this.plugin = plugin;
    }

    public void loadWands() {
        // Load wand definitions from config.yml > wands section
        ConfigurationSection root = plugin.getConfig().getConfigurationSection("wands");
        if (root == null) return;

        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) continue;
            Wand wand = Wand.fromConfigSection(section);
            wands.put(wand.getId(), wand);
        }

        // Initialize each player with default mana (= 0, will be auto‑filled on first use)
        plugin.getServer().getOnlinePlayers().forEach(this::initPlayer);
    }

    private void initPlayer(Player p) {
        playerMana.put(p.getUniqueId(), 0);
        playerCooldowns.put(p.getUniqueId(), new HashMap<>());
    }

    public Wand getWand(String id) {
        return wands.get(id);
    }

    public Set<String> getRegisteredIds() {
        return wands.keySet();
    }

    /* ---------- Cooldown handling ---------- */
    public boolean isOnCooldown(java.util.UUID uuid, String id) {
        Map<String, Long> map = playerCooldowns.get(uuid);
        if (map == null) return false;
        Long ts = map.get(id);
        return ts != null && System.currentTimeMillis() / 1000L < ts;
    }

    public void applyCooldown(java.util.UUID uuid, String id) {
        playerCooldowns.computeIfAbsent(uuid, k -> new HashMap<>())
                .put(id, System.currentTimeMillis() / 1000L + getWand(id).getCooldownSeconds());
    }

    public long getRemainingCooldown(java.util.UUID uuid, String id) {
        Map<String, Long> map = playerCooldowns.get(uuid);
        if (map == null) return 0;
        Long ts = map.get(id);
        if (ts == null) return 0;
        long remaining = ts - (System.currentTimeMillis() / 1000L);
        return Math.max(remaining, 0);
    }

    /* ---------- Mana handling ---------- */
    public int getMana(java.util.UUID uuid) {
        return playerMana.getOrDefault(uuid, 0);
    }

    public void setMana(java.util.UUID uuid, int amount) {
        playerMana.put(uuid, Math.max(0, amount));
    }

    public void deductMana(java.util.UUID uuid, int amount) {
        int cur = getMana(uuid);
        setMana(uuid, Math.max(0, cur - amount));
    }

    /* ---------- WorldGuard region check (optional) ---------- */
    public boolean isInAllowedRegion(Player p) {
        // If WorldGuard is loaded, ensure the player's location lies inside a region named "magic"
        Plugin wg = plugin.getServer().getPluginManager().getPlugin("WorldGuard");
        if (wg == null) return true; // no WorldGuard → allow
        try {
            var regManager = wg.getClass().getMethod("getRegionManager").invoke(wg);
            var mgr = regManager.getClass().getMethod("getRegionAtLocation", org.bukkit.Location.class).invoke(regManager, p.getLocation());
            var regions = mgr.getClass().getMethod("getRegions").invoke(mgr);
            //noinspection unchecked
            for (Object reg : (Iterable<?>) regions) {
                String name = (String) reg.getClass().getMethod("getName").invoke(reg);
                if (name.equalsIgnoreCase("magic")) return true;
            }
        } catch (Exception e) {
            // reflection failures – safely ignore
        }
        return false;
    }

    /** Expose the plugin instance for scheduling tasks */
    public Plugin getPlugin() {
        return plugin;
    }
}