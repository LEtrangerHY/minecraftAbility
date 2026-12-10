package org.core.game.PVP.gameManager.gameFlow;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.WorldBorder;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.core.game.PVP.gameManager.killSystem;
import org.core.game.PVP.gameManager.gameFlow.matchManager.Match;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class magnetField implements Listener {

    public static final double FINAL_DIAMETER = 64.0;
    public static final long WARNING_TIME = 360L;
    public static final long FINAL_TIME = 1740L;
    public static final long HEIGHT_END = 2100L;
    public static final double HEIGHT_RANGE = 28.0;

    private static final long[] STAGE_START = {480L, 900L, 1260L, 1560L};
    private static final long[] STAGE_END = {720L, 1080L, 1440L, 1740L};
    private static final double[] STAGE_FROM = {1.0, 0.6, 0.35, 0.15};
    private static final double[] STAGE_TO = {0.6, 0.35, 0.15, 0.0};
    private static final double DAMAGE_RATE = 1.0 / 12.0;
    private static final double DAMAGE_GROWTH = 10.0;
    private static final double FULL_HEIGHT = 384.0;
    private static final int SPAWN_TRIES = 24;
    private static final Set<CreatureSpawnEvent.SpawnReason> BLOCKED_REASONS = EnumSet.of(
            CreatureSpawnEvent.SpawnReason.NATURAL,
            CreatureSpawnEvent.SpawnReason.PATROL,
            CreatureSpawnEvent.SpawnReason.REINFORCEMENTS,
            CreatureSpawnEvent.SpawnReason.VILLAGE_INVASION
    );
    private static final Set<Material> UNSAFE_GROUND = Set.of(
            Material.WATER, Material.LAVA, Material.MAGMA_BLOCK, Material.CACTUS, Material.POWDER_SNOW
    );

    private killSystem kill;
    private final Map<UUID, Integer> outsideSeconds = new HashMap<>();
    private final Set<String> finalReached = new HashSet<>();

    public void link(killSystem kill) {
        this.kill = kill;
    }

    public void prepare(Match match) {
        WorldBorder border = match.world().getWorldBorder();
        border.setCenter(0, 0);
        border.setSize(match.diameter());
        border.setDamageAmount(0);
        border.setDamageBuffer(0);
        border.setWarningDistance(8);
    }

    private static double stageSize(Match match, double rate) {
        return Math.max(FINAL_DIAMETER, match.diameter() * rate);
    }

    public static double diameterAt(Match match, long t) {
        if (t < STAGE_START[0]) return match.diameter();
        for (int i = 0; i < STAGE_START.length; i++) {
            double from = stageSize(match, STAGE_FROM[i]);
            double to = stageSize(match, STAGE_TO[i]);
            if (t < STAGE_START[i]) return from;
            if (t < STAGE_END[i]) {
                double progress = (double) (t - STAGE_START[i]) / (STAGE_END[i] - STAGE_START[i]);
                return from + (to - from) * progress;
            }
        }
        return FINAL_DIAMETER;
    }

    public static double heightRange(long t) {
        if (t < FINAL_TIME) return Double.MAX_VALUE;
        if (t >= HEIGHT_END) return HEIGHT_RANGE;
        double progress = (double) (t - FINAL_TIME) / (HEIGHT_END - FINAL_TIME);
        return FULL_HEIGHT + (HEIGHT_RANGE - FULL_HEIGHT) * progress;
    }

    public void tick(Match match) {
        long t = match.elapsed();
        WorldBorder border = match.world().getWorldBorder();
        border.changeSize(diameterAt(match, t), 20L);

        if (t == WARNING_TIME) {
            notice(match, "2분 뒤 자기장이 좁아지기 시작합니다.");
        }
        for (long start : STAGE_START) {
            if (t == start) notice(match, "자기장이 좁아지기 시작합니다.");
        }
        if (t == FINAL_TIME) {
            finalReached.add(match.world().getName());
            notice(match, "최종 구역에 도달했습니다. 모든 플레이어의 위치가 드러나고 높이 제한이 시작됩니다.");
        }

        boolean finalZone = finalReached.contains(match.world().getName());
        double range = heightRange(t);
        for (Player player : match.onlineAlive()) {
            if (finalZone) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 40, 0, false, false, false));
            }

            boolean outside = !border.isInside(player.getLocation())
                    || Math.abs(player.getLocation().getY() - match.groundY()) > range;
            if (!outside) {
                outsideSeconds.remove(player.getUniqueId());
                continue;
            }
            int seconds = outsideSeconds.getOrDefault(player.getUniqueId(), 0);
            outsideSeconds.put(player.getUniqueId(), seconds + 1);
            applyDamage(player, seconds);
        }
    }

    private void applyDamage(Player player, int seconds) {
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth == null) return;
        double amount = maxHealth.getValue() * DAMAGE_RATE * (1 + seconds / DAMAGE_GROWTH);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT, 1.0f, 1.0f);
        if (player.getHealth() - amount <= 0) {
            kill.markEnvironmentDeath(player.getUniqueId());
            player.setHealth(0);
        } else {
            player.setHealth(player.getHealth() - amount);
        }
    }

    private void notice(Match match, String text) {
        match.broadcast(Component.text(text, NamedTextColor.RED));
        for (Player player : match.viewers()) {
            player.playSound(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.0f);
        }
    }

    public Location randomPoint(Match match) {
        WorldBorder border = match.world().getWorldBorder();
        double half = border.getSize() / 2 * 0.85;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Location fallback = null;

        for (int i = 0; i < SPAWN_TRIES; i++) {
            int x = (int) Math.round(border.getCenter().getX() + random.nextDouble(-half, half));
            int z = (int) Math.round(border.getCenter().getZ() + random.nextDouble(-half, half));
            Block ground = match.world().getHighestBlockAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
            Location point = ground.getLocation().add(0.5, 1, 0.5);
            if (fallback == null) fallback = point;
            if (ground.isLiquid() || UNSAFE_GROUND.contains(ground.getType())) continue;
            return point;
        }
        return fallback != null ? fallback : match.world().getSpawnLocation();
    }

    public void clear(Match match) {
        finalReached.remove(match.world().getName());
        for (UUID id : match.players()) {
            outsideSeconds.remove(id);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        if (!finalReached.contains(event.getLocation().getWorld().getName())) return;
        if (BLOCKED_REASONS.contains(event.getSpawnReason())) event.setCancelled(true);
    }
}