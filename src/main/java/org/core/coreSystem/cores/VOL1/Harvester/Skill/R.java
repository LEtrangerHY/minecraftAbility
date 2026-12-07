package org.core.coreSystem.cores.VOL1.Harvester.Skill;

import org.core.effect.effectPlugin.swingEchoGuard;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.core.cool.Cool;
import org.core.effect.damageSystem.ForceDamage;
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.cores.VOL1.Harvester.coreSystem.Harvester;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

public class R implements SkillBase {

    public final Harvester config;
    private final JavaPlugin plugin;
    private final Cool cool;

    private static final Set<Material> UNBREAKABLE_BLOCKS = Set.of(
            Material.BEDROCK, Material.BARRIER, Material.COMMAND_BLOCK,
            Material.CHAIN_COMMAND_BLOCK, Material.REPEATING_COMMAND_BLOCK,
            Material.END_PORTAL_FRAME, Material.END_PORTAL, Material.NETHER_PORTAL,
            Material.STRUCTURE_BLOCK, Material.JIGSAW, Material.GRASS_BLOCK, Material.DIRT
    );

    public R(Harvester config, JavaPlugin plugin, Cool cool){
        this.config = config;
        this.plugin = plugin;
        this.cool = cool;
    }

    @Override
    public void Trigger(Player player) {

        swingEchoGuard.swingMainHand(player);
        World world = player.getWorld();

        world.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 1);
        world.playSound(player.getLocation(), Sound.ITEM_TRIDENT_THROW, 1, 1);

        Boolean invisibility = player.isInvisible();
        double slashLength = (invisibility) ? 4 : 6.4;
        double maxAngle = (invisibility) ? Math.toRadians(100) : Math.toRadians(24);
        double maxTicks = (invisibility) ? 6 : 4;
        double innerRadius = 2;

        double hitThreshold = Math.cos(maxAngle + 0.1);

        HashSet<Entity> hitEntities = new HashSet<>();
        config.damaged.put(player.getUniqueId(), hitEntities);

        double amp = Harvester.SKILL_AMP.get(0) * player.getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, "R"), PersistentDataType.LONG, 0L);
        double rawDamage = config.r_Skill_damage * (1 + amp);
        double finalDamage = (invisibility) ? rawDamage * 2 : rawDamage;

        Location origin = player.getEyeLocation().add(0, -0.7, 0);

        Vector forward = player.getLocation().getDirection().normalize();
        Vector worldUp = new Vector(0, 1, 0);
        if (Math.abs(forward.dot(worldUp)) > 0.95) worldUp = new Vector(1, 0, 0);
        Vector right = forward.clone().crossProduct(worldUp).normalize();
        Vector up = right.clone().crossProduct(forward).normalize();

        Particle.DustOptions dustOption_slash = new Particle.DustOptions(Color.fromRGB(108, 108, 44), 0.6f);
        Particle.DustOptions dustOption_slash_gra = new Particle.DustOptions(Color.fromRGB(166, 166, 88), 0.6f);

        DamageSource source = DamageSource.builder(DamageType.PLAYER_ATTACK)
                .withCausingEntity(player)
                .withDirectEntity(player)
                .build();

        config.rskill_using.put(player.getUniqueId(), true);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {

                if (invisibility) {
                    Title title = Title.title(
                            Component.empty(),
                            Component.text("Invisible shot!").color(NamedTextColor.YELLOW),
                            Title.Times.times(Duration.ZERO, Duration.ofMillis(800), Duration.ofMillis(200))
                    );
                    player.showTitle(title);
                }

                if (ticks > maxTicks || player.isDead() || !player.isOnline()) {
                    config.rskill_using.remove(player.getUniqueId());
                    config.damaged.remove(player.getUniqueId(), hitEntities);
                    this.cancel();
                    return;
                }

                double progress = ((ticks) * (maxAngle * 2 / maxTicks)) - maxAngle;

                double sinP = Math.sin(progress);
                double cosP = Math.cos(progress);

                Vector sweepCenterDir = right.clone().multiply(sinP).add(forward.clone().multiply(cosP)).normalize();

                for (Entity entity : world.getNearbyEntities(origin, slashLength + 0.5, slashLength + 0.5, slashLength + 0.5)) {
                    if (!(entity instanceof LivingEntity target) || entity == player) continue;
                    if (hitEntities.contains(target)) continue;

                    Vector toTarget = target.getLocation().toVector().subtract(origin.toVector());

                    if (toTarget.lengthSquared() > (slashLength + 0.5) * (slashLength + 0.5)) continue;

                    Vector toTargetPlanar = toTarget.clone().subtract(up.clone().multiply(toTarget.dot(up))).normalize();

                    double dotProduct = sweepCenterDir.dot(toTargetPlanar);

                    if (dotProduct >= hitThreshold) {
                        hitEntities.add(target);

                        if (invisibility) {
                            world.spawnParticle(Particle.CRIT, target.getLocation().clone().add(0, 1.3, 0), 26, 0.4, 0.4, 0.4, 1);
                            world.playSound(target.getLocation().clone().add(0, 1.3, 0), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1, 1);
                        }

                        ForceDamage forceDamage = new ForceDamage(target, finalDamage, source, true);
                        forceDamage.applyEffect(player);
                    }
                }

                for (double length = 0; length <= slashLength; length += 0.1) {
                    for (double angle = -maxAngle; angle <= maxAngle; angle += Math.toRadians(2)) {

                        double xOffset = Math.sin(angle + progress) * length;
                        double zOffset = Math.cos(angle + progress) * length;
                        double yOffset = 0;

                        Vector local = right.clone().multiply(xOffset)
                                .add(forward.clone().multiply(zOffset))
                                .add(up.clone().multiply(yOffset));

                        Location particleLocation = origin.clone().add(local);

                        if (length >= innerRadius) {
                            if (Math.random() < 0.26) {
                                world.spawnParticle(Particle.DUST, particleLocation, 1, 0, 0, 0, 0, dustOption_slash);
                            } else {
                                world.spawnParticle(Particle.DUST, particleLocation, 1, 0, 0, 0, 0, dustOption_slash_gra);
                            }
                        }

                        Block blockDown = particleLocation.clone().getBlock();
                        Block blockUp = particleLocation.clone().add(0, 1, 0).getBlock();
                        if (isBreakablePlant(blockDown)) breakBlockSafely(player, blockDown);
                        if (isBreakablePlant(blockUp)) breakBlockSafely(player, blockUp);
                    }
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private boolean isBreakablePlant(Block block) {
        return switch (block.getType()) {
            case SHORT_GRASS, TALL_GRASS, WHEAT, POTATOES, CARROTS, BEETROOTS -> true;
            default -> false;
        };
    }

    public void breakBlockSafely(Player player, Block block) {
        if (UNBREAKABLE_BLOCKS.contains(block.getType())) return;

        block.getWorld().spawnParticle(
                Particle.BLOCK,
                block.getLocation().add(0.5, 0.5, 0.5),
                6,
                0.3, 0.3, 0.3,
                block.getBlockData()
        );

        block.breakNaturally(new ItemStack(Material.IRON_HOE), false);
    }
}