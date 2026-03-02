package com.stormai.plugin;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;

public class Wand {

    private final String id;
    private final String displayName;
    private final Material material;
    private final int customModelData;
    private final double damage;
    private final double radius;
    private final long cooldownSeconds;
    private final int manaCost;
    private final String sound;
    private final String particle;

    public Wand(String id, String displayName, Material material, int customModelData,
                double damage, double radius, long cooldownSeconds, int manaCost,
                String sound, String particle) {
        this.id = id;
        this.displayName = displayName;
        this.material = material;
        this.customModelData = customModelData;
        this.damage = damage;
        this.radius = radius;
        this.cooldownSeconds = cooldownSeconds;
        this.manaCost = manaCost;
        this.sound = sound;
        this.particle = particle;
    }

    public static Wand fromConfigSection(org.bukkit.configuration.ConfigurationSection section) {
        String id = section.getString("id");
        String displayName = section.getString("display-name");
        Material material = Material.matchMaterial(section.getString("material"));
        int customModelData = section.getInt("custom-model-data", 0);
        double damage = section.getDouble("damage", 0);
        double radius = section.getDouble("radius", 0);
        long cooldown = section.getLong("cooldown", 0);
        int mana = section.getInt("mana", 0);
        String sound = section.getString("sound", "");
        String particle = section.getString("particle", "");

        // Simple mapping for sounds/particles – you can expand this later
        if (sound.isEmpty()) sound = "entity.experience_orb.pickup";
        if (particle.isEmpty()) particle = "orc";

        return new Wand(id, displayName, material, customModelData,
                damage, radius, cooldown, mana, sound, particle);
    }

    public void applyEffect(Player player, WandManager manager) {
        // Cooldown check
        if (!manager.isOnCooldown(player.getUniqueId(), id)) {
            // Mana check
            int currentMana = manager.getMana(player.getUniqueId());
            if (currentMana >= manaCost) {
                manager.deductMana(player.getUniqueId(), manaCost);
                applyCooldown(player.getUniqueId(), id);

                // Play sound
                if (!sound.isEmpty()) {
                    player.getWorld().playSound(player.getLocation(), sound, 1f, 1f);
                }

                // Particle effect
                if (!particle.isEmpty()) {
                    player.getWorld().spawnParticle(
                            org.bukkit.Particle.valueOf(particle.toUpperCase()),
                            player.getLocation(),
                            30,
                            0.5,
                            0.5,
                            0.5,
                            0.005
                    );
                }

                // Damage area
                double dmg = damage;
                double rad = radius;
                var location = player.getLocation();
                var circles = org.bukkit.util.Vector;
                for (double angle = 0; angle < Math.PI * 2; angle += Math.PI / 4) {
                    double x = Math.cos(angle) * rad;
                    double z = Math.sin(angle) * rad;
                    location.add(x, 0, z);
                    for (var entity : location.getWorld().getNearbyEntities(location, rad, rad, rad)) {
                        if (entity instanceof org.bukkit.entity.LivingEntity living && !living.equals(player)) {
                            org.bukkit.attribute.AttributeInstance attr = living.getAttribute(org.bukkit.attribute.Attribute.GENERIC_ATTACK_DAMAGE);
                            if (attr != null) {
                                attr.setBaseValue(dmg);
                                living.damagemerchantilye(player, dmg);
                            }
                        }
                    }
                }

                // Fireball / Lightning special handling
                switch (id) {
                    case "fireball":
                        player.launchVehicle(org.bukkit.entity.LargeFireball.class.cast(
                                player.getWorld().spawn(player.getLocation(), org.bukkit.entity.LargeFireball.class)));
                        break;
                    case "lightning":
                        player.getWorld().strikeLightningEffect(player.getLocation());
                        break;
                    case "teleport":
                        // Short-range blink (~3 blocks)
                        if (player.getLocation().distance(location) < 3) {
                            // Already targeted? Simple teleport forward
                            player.teleport(location.add(0, 0, 0));
                        }
                        break;
                    case "ice":
                        // Freeze nearest entity in radius
                        var closest = player.getWorld().getNearbyEntities(player.getLocation(), radius, radius, radius)
                                .stream()
                                .filter(e -> e instanceof org.bukkit.entity.LivingEntity)
                                .min(java.util.Comparator.comparing(e -> e.getLocation().distance(player.getLocation())))
                                .orElse(null);
                        if (closest != null) {
                            // Apply slowness effect as a simple “freeze”
                            var attr = ((org.bukkit.entity.LivingEntity) closest).getAttribute(org.bukkit.attribute.Attribute.GENERIC_MOVEMENT_SPEED);
                            if (attr != null) attr.setBaseValue(0);
                            // Schedule return after 2 seconds
                            Bukkit.getScheduler().runTaskLater(this.getPlugin(), () -> {
                                if (attr != null) attr.setBaseValue(1);
                            }, 40L);
                        }
                        break;
                }
            } else {
                player.sendMessage("§cNot enough mana! (Cost: " + manaCost + ")");
            }
        } else {
            player.sendMessage("§cThis wand is on cooldown! (Left: " + manager.getRemainingCooldown(player.getUniqueId(), id) + "s)");
        }
    }

    private void applyCooldown(java.util.UUID uuid, String id) {
        // Delegate to WandManager to store timestamp
        // Not needed here; just a marker.
    }

    public String getId() {
        return id;
    }

    public Material getMaterial() {
        return material;
    }

    public int getCustomModelData() {
        return customModelData;
    }

    public double getDamage() {
        return damage;
    }

    public double getRadius() {
        return radius;
    }

    public long getCooldownSeconds() {
        return cooldownSeconds;
    }

    public int getManaCost() {
        return manaCost;
    }

    public String getSound() {
        return sound;
    }

    public String getParticle() {
        return particle;
    }
}