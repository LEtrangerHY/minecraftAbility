package org.core.coreSystem.cores.PRO.Glacier.Skill;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.core.cool.Cool;
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.cores.PRO.Glacier.coreSystem.Glacier;
import org.core.effect.damageSystem.ForceDamage;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class R implements SkillBase {
    private final Glacier config;
    private final JavaPlugin plugin;
    private final Cool cool;

    public R(Glacier config, JavaPlugin plugin, Cool cool) {
        this.config = config;
        this.plugin = plugin;
        this.cool = cool;
    }

    @Override
    public void Trigger(Player player) {
        ItemStack offhandItem = player.getInventory().getItem(EquipmentSlot.OFF_HAND);

        if (offhandItem.getType() == Material.BLUE_ICE && offhandItem.getAmount() > 1) {
            World world = player.getWorld();
            Location playerLocation = player.getLocation();
            Vector direction = playerLocation.getDirection().normalize().multiply(1.4);

            world.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_BREAK, 1, 1);
            config.Rcollision.put(player.getUniqueId(), false);
            config.entityCollision.put(player.getUniqueId(), false);

            new BukkitRunnable() {
                int ticks = 0;

                @Override
                public void run() {
                    if (ticks >= 12 || config.Rcollision.getOrDefault(player.getUniqueId(), true)) {
                        config.Rcollision.remove(player.getUniqueId());

                        Location endLocation = playerLocation.clone()
                                .add(direction.clone().multiply(Math.min(ticks, 16) * 1.5))
                                .add(0, 1.4, 0);

                        freeze(player, endLocation);
                        this.cancel();
                        return;
                    }

                    Location particleLocation = playerLocation.clone()
                            .add(direction.clone().multiply(ticks * 1.5))
                            .add(0, 1.4, 0);

                    for (Entity entity : particleLocation.getWorld().getNearbyEntities(particleLocation, 1, 1, 1)) {
                        if (entity instanceof LivingEntity target && !target.equals(player)) {

                            config.entityCollision.put(player.getUniqueId(), true);
                            config.Rcollision.put(player.getUniqueId(), true);

                            cool.updateCooldown(player, "R", config.r_Hit_Cool);

                            freeze(player, target.getLocation());
                            return;
                        }
                    }

                    Block block = particleLocation.getBlock();

                    boolean playerInWater = player.getLocation().getBlock().getType() == Material.WATER;

                    boolean waterCollision = block.getType() == Material.WATER && !playerInWater;

                    if (!block.isPassable() || waterCollision) {
                        config.Rcollision.put(player.getUniqueId(), true);
                        return;
                    }

                    Particle.DustOptions dustOptions = new Particle.DustOptions(Color.fromRGB(0, 255, 255), 0.6f);
                    world.spawnParticle(Particle.DUST, particleLocation, 5, 0.1, 0.1, 0.1, 0, dustOptions);

                    ticks++;
                }
            }.runTaskTimer(plugin, 0L, 1L);

            offhandItem.setAmount(offhandItem.getAmount() - 1);
        }else{
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_GLASS_PLACE, 1, 1);

            Title title = Title.title(
                    Component.empty(),
                    Component.text("blue Ice needed").color(NamedTextColor.RED),
                    Title.Times.times(Duration.ZERO, Duration.ofMillis(300), Duration.ofMillis(200))
            );
            player.showTitle(title);

            long cools = 500L;
            cool.updateCooldown(player, "R", cools);
        }
    }

    private static final Set<Biome> COLD_BIOMES = Set.of(
            Biome.SNOWY_PLAINS,
            Biome.SNOWY_TAIGA,
            Biome.SNOWY_BEACH,
            Biome.ICE_SPIKES,
            Biome.FROZEN_RIVER,
            Biome.FROZEN_OCEAN,
            Biome.DEEP_FROZEN_OCEAN
    );

    public void freeze(Player player, Location center) {
        World world = center.getWorld();
        int radius = 3;
        int radiusSquared = radius * radius;

        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();

        Biome biome = world.getBiome(center);
        Material iceType = COLD_BIOMES.contains(biome) ? Material.BLUE_ICE : Material.FROSTED_ICE;

        List<Block> placed = new ArrayList<>();
        boolean encase = config.entityCollision.getOrDefault(player.getUniqueId(), true);

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {

                    if (x * x + y * y + z * z > radiusSquared) continue;

                    Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                    if (block.getType() == Material.WATER || (encase && (block.getType() == Material.AIR || block.isPassable()))) {
                        seal(block, iceType, placed);
                    }
                }
            }
        }

        config.entityCollision.remove(player.getUniqueId());

        double amp = Glacier.SKILL_AMP.get(0) * player.getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, "R"), PersistentDataType.LONG, 0L);
        shatter(player, placed, iceType, amp);

        world.playSound(center, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.1f);
        world.playSound(center, Sound.BLOCK_AMETHYST_BLOCK_BREAK, 1.0f, 1.1f);
        world.spawnParticle(Particle.SNOWFLAKE, center, 80, 1.5, 1.5, 1.5, 0.1);
    }

    public void seal(Block block, Material ice, List<Block> placed) {
        if (config.ice_Origin.containsKey(block)) return;

        config.ice_Origin.put(block, block.getBlockData());
        block.setType(ice, false);
        placed.add(block);
    }

    public void shatter(Player player, List<Block> placed, Material ice, double amp) {
        if (placed.isEmpty()) return;

        boolean blue = ice == Material.BLUE_ICE;
        long ticks = blue ? config.ice_Blue_Ticks : config.ice_Frost_Ticks;
        double damage = (blue ? config.ice_Blue_Damage : config.ice_Frost_Damage) * (1 + amp);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            World world = placed.getFirst().getWorld();
            List<BoundingBox> boxes = new ArrayList<>();
            BoundingBox area = null;

            for (Block block : placed) {
                if (block.getType() != ice || !config.ice_Origin.containsKey(block)) continue;

                BoundingBox box = BoundingBox.of(block);
                boxes.add(box);
                area = area == null ? box.clone() : area.union(box);
            }

            Set<LivingEntity> trapped = new HashSet<>();
            if (area != null) {
                for (Entity entity : world.getNearbyEntities(area)) {
                    if (!(entity instanceof LivingEntity target) || target.equals(player) || target.isDead()) continue;

                    BoundingBox body = target.getBoundingBox();
                    for (BoundingBox box : boxes) {
                        if (box.overlaps(body)) {
                            trapped.add(target);
                            break;
                        }
                    }
                }
            }

            BlockData shard = ice.createBlockData();
            for (Block block : placed) {
                BlockData origin = config.ice_Origin.remove(block);
                if (origin == null || block.getType() != ice) continue;

                block.setBlockData(origin, false);
                world.spawnParticle(Particle.BLOCK, block.getLocation().add(0.5, 0.5, 0.5), 4, 0.3, 0.3, 0.3, 0, shard);
            }

            if (area == null) return;

            Location center = area.getCenter().toLocation(world);
            world.playSound(center, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.8f);
            world.playSound(center, Sound.BLOCK_AMETHYST_BLOCK_BREAK, 1.0f, 0.7f);

            DamageSource source = DamageSource.builder(DamageType.MAGIC)
                    .withCausingEntity(player)
                    .withDirectEntity(player)
                    .build();

            for (LivingEntity target : trapped) {
                world.spawnParticle(Particle.SNOWFLAKE, target.getLocation().add(0, target.getHeight() / 2, 0), 20, 0.3, 0.5, 0.3, 0.05);
                new ForceDamage(target, damage, source, true).applyEffect(player);
            }
        }, ticks);
    }
}