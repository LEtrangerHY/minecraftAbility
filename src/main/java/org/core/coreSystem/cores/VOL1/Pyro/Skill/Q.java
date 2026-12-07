package org.core.coreSystem.cores.VOL1.Pyro.Skill;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.core.cool.Cool;
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.cores.VOL1.Pyro.coreSystem.Pyro;

import java.time.Duration;

public class Q implements SkillBase {

    private final Pyro config;
    private final JavaPlugin plugin;
    private final Cool cool;

    public Q(Pyro config, JavaPlugin plugin, Cool cool) {
        this.config = config;
        this.plugin = plugin;
        this.cool = cool;
    }

    @Override
    public void Trigger(Player player){

        ItemStack offhandItem = player.getInventory().getItem(EquipmentSlot.OFF_HAND);

        if(offhandItem.getType() == Material.BLAZE_POWDER && offhandItem.getAmount() > 7) {
            World world = player.getWorld();
            Location center = player.getLocation();

            world.playSound(center, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);
            world.playSound(center, Sound.ITEM_FIRECHARGE_USE, 1.0f, 1.0f);
            world.playSound(center, Sound.ENTITY_BLAZE_AMBIENT, 1.0f, 0.8f);

            world.spawnParticle(Particle.END_ROD, center.clone().add(0, 1.2, 0), 70, 0.7, 0.7, 0.7, 0.7);
            world.spawnParticle(Particle.SOUL_FIRE_FLAME, center, 21, 0.1, 0.1, 0.1, 0.9);
            world.spawnParticle(Particle.FLAME, center, 21, 0.1, 0.1, 0.1, 0.9);

            config.q_Empower.put(player.getUniqueId(), System.currentTimeMillis() + config.q_Duration);
            cool.setCooldown(player, config.q_Duration, "Wildfire", "boss");

            castFlare(player, center);
            empowerAura(player);

            offhandItem.setAmount(offhandItem.getAmount() - 7);
        } else {
            player.getWorld().playSound(player.getLocation(), Sound.ITEM_FLINTANDSTEEL_USE, 1, 1);
            Title title = Title.title(
                    Component.empty(),
                    Component.text("blaze powder needed").color(NamedTextColor.RED),
                    Title.Times.times(Duration.ZERO, Duration.ofMillis(300), Duration.ofMillis(200))
            );
            player.showTitle(title);
            long cools = 500L;
            cool.updateCooldown(player, "Q", cools);
        }
    }

    private void castFlare(Player player, Location center) {
        World world = center.getWorld();
        Vector look = center.getDirection().setY(0);
        Vector forward = look.lengthSquared() < 0.001 ? new Vector(0, 0, 1) : look.normalize();
        Location origin = center.clone().add(0, 0.1, 0);
        Location chest = center.clone().add(0, 1.2, 0);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks > 8) {
                    cancel();
                    return;
                }

                double ring = 0.4 + ticks * 0.3;
                for (int i = 0; i < 28; i++) {
                    double angle = 2 * Math.PI * i / 28;
                    Location point = origin.clone().add(Math.cos(angle) * ring, 0, Math.sin(angle) * ring);
                    world.spawnParticle(ticks % 2 == 0 ? Particle.FLAME : Particle.SOUL_FIRE_FLAME, point, 1, 0, 0.02, 0, 0);
                }

                if (ticks <= 5) {
                    for (double spread : new double[]{-config.q_Spread, 0, config.q_Spread}) {
                        Vector jet = forward.clone().rotateAroundY(Math.toRadians(spread)).multiply(0.6 + ticks * 0.55);
                        Location point = chest.clone().add(jet);
                        world.spawnParticle(Particle.FLAME, point, 3, 0.06, 0.06, 0.06, 0.01);
                        world.spawnParticle(Particle.SMALL_FLAME, point, 2, 0.04, 0.04, 0.04, 0.01);
                    }
                }

                if (ticks == 0) {
                    world.spawnParticle(Particle.LAVA, chest, 6, 0.3, 0.2, 0.3, 0);
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void empowerAura(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || config.q_Empower.getOrDefault(player.getUniqueId(), 0L) <= System.currentTimeMillis()) {
                    cancel();
                    return;
                }

                Location eye = player.getEyeLocation();
                Vector dir = eye.getDirection();
                Vector right = dir.clone().crossProduct(new Vector(0, 1, 0));
                if (right.lengthSquared() < 0.001) right = new Vector(1, 0, 0);
                right.normalize();
                Location hand = eye.clone().add(dir.multiply(0.5)).add(right.multiply(0.35)).add(0, -0.45, 0);

                player.getWorld().spawnParticle(Particle.FLAME, hand, 2, 0.05, 0.05, 0.05, 0.01);
                player.getWorld().spawnParticle(Particle.SMALL_FLAME, hand, 1, 0.08, 0.08, 0.08, 0);
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }
}