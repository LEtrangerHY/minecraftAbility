package org.core.coreSystem.cores.VOL4.Warden.Passive;

import org.bukkit.Color;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.Warden;
import org.core.effect.damageSystem.ForceDamage;
import org.core.models.absModelSystem.modelManager;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class basicAttack {

    private static final Color NETHERITE = Color.fromRGB(74, 62, 66);
    private static final Color SCULK = Color.fromRGB(40, 220, 235);
    private static final Color SHADOW = Color.fromRGB(18, 16, 18);
    private static final Particle.DustOptions HANDLE = new Particle.DustOptions(Color.fromRGB(46, 36, 34), 0.7f);
    private static final Particle.DustOptions HEAD = new Particle.DustOptions(Color.fromRGB(58, 50, 54), 0.6f);

    private final Warden config;
    private final JavaPlugin plugin;
    private final signalSense signal;
    private final ironMask mask;
    private final NamespacedKey swingKey;

    public basicAttack(Warden config, JavaPlugin plugin, signalSense signal, ironMask mask) {
        this.config = config;
        this.plugin = plugin;
        this.signal = signal;
        this.mask = mask;
        this.swingKey = new NamespacedKey(plugin, "warden_swing");
    }

    public double tempo(Player player) {
        if (mask.phase(player) == ironMask.BERSERK) return 1.0;
        return signal.curve(player);
    }

    public long cooldown(Player player) {
        return Math.round(config.basic_Attack_Cool - (config.basic_Attack_Cool - config.basic_Attack_Cool_Min) * tempo(player));
    }

    public void attack(Player player) {
        World world = player.getWorld();
        Location pivot = player.getLocation().add(0, config.basic_Height, 0);

        float yaw = pivot.getYaw();
        Vector forward = new Vector(-Math.sin(Math.toRadians(yaw)), 0, Math.cos(Math.toRadians(yaw))).normalize();
        Vector right = new Vector(-forward.getZ(), 0, forward.getX()).normalize();
        UUID uuid = player.getUniqueId();
        boolean descend = config.basic_Descend.remove(uuid);
        if (!descend) config.basic_Descend.add(uuid);
        double tiltDegree = descend && config.basic_Tilt_Last.containsKey(uuid)
                ? config.basic_Tilt_Last.get(uuid)
                : config.basic_Tilt + ThreadLocalRandom.current().nextDouble(-config.basic_Tilt_Jitter, config.basic_Tilt_Jitter);
        config.basic_Tilt_Last.put(uuid, tiltDegree);
        double tilt = Math.toRadians(tiltDegree);
        Vector side = right.clone().multiply(Math.cos(tilt)).add(new Vector(0, Math.sin(tilt), 0)).normalize();
        Vector normal = side.getCrossProduct(forward).normalize();

        double curve = signal.curve(player);
        double angle = config.basic_Angle_Min + (config.basic_Angle_Max - config.basic_Angle_Min) * curve;
        double half = Math.toRadians(angle / 2.0);
        double tempo = tempo(player);
        double speed = config.basic_Swing_Speed + (config.basic_Swing_Speed_Max - config.basic_Swing_Speed) * tempo;
        int ticks = Math.max((int) Math.round(4 - 2 * tempo), (int) Math.ceil(angle / speed));
        int windupTicks = (int) Math.round(config.basic_Windup - (config.basic_Windup - config.basic_Windup_Min) * tempo);

        Particle.DustTransition edge = new Particle.DustTransition(mix(NETHERITE, SCULK, curve), SHADOW, (float) (1.3 + 0.3 * curve));
        Particle.DustTransition body = new Particle.DustTransition(mix(NETHERITE, SCULK, curve * 0.6), SHADOW, 0.9f);

        world.playSound(pivot, Sound.ENTITY_WARDEN_HEARTBEAT, 0.7f, 0.8f);
        boolean lunge = descend && aim(player) != null;
        burden(player, true);

        swing(player, forward, side, normal, half, descend ? -1 : 1, ticks, windupTicks, edge, body, curve, (float) (0.15 * tempo), lunge);
    }

    public LivingEntity aim(Player player) {
        World world = player.getWorld();
        Location eye = player.getEyeLocation();
        Vector look = eye.getDirection().normalize();

        double limit = config.basic_Lunge_Range;
        RayTraceResult block = world.rayTraceBlocks(eye, look, limit, FluidCollisionMode.NEVER, true);
        if (block != null) limit = block.getHitPosition().distance(eye.toVector());

        RayTraceResult hit = world.rayTraceEntities(eye, look, limit, config.basic_Aim_Width, e -> isTarget(player, e));
        return hit != null && hit.getHitEntity() instanceof LivingEntity target ? target : null;
    }

    private void lunge(Player player) {
        World world = player.getWorld();
        Vector look = player.getEyeLocation().getDirection().normalize();
        look.setY(Math.max(-0.2, Math.min(0.4, look.getY())));
        player.setVelocity(look.normalize().multiply(config.basic_Lunge_Speed));

        Location feet = player.getLocation();
        world.spawnParticle(Particle.DUST_COLOR_TRANSITION, feet.clone().add(0, 0.2, 0), 8, 0.3, 0.05, 0.3, 0, new Particle.DustTransition(NETHERITE, SHADOW, 1.0f));
        world.playSound(feet, Sound.ENTITY_WIND_CHARGE_THROW, 0.9f, 0.6f);
    }

    private void swing(Player player, Vector forward, Vector side, Vector normal, double half, int sign, int ticks, int windupTicks,
                       Particle.DustTransition edge, Particle.DustTransition body, double curve, float pitch, boolean lunge) {
        World world = player.getWorld();
        Set<UUID> struck = new HashSet<>();
        double radius = config.basic_Reach;
        double start = -half * sign;
        double baseY = player.getLocation().getY() + config.basic_Height;

        new BukkitRunnable() {
            int windup = 0;
            int tick = 0;
            double from = start;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()) {
                    burden(player, false);
                    cancel();
                    return;
                }

                Location pivot = player.getLocation();
                pivot.setY(baseY);

                if (windup < windupTicks) {
                    windup++;
                    blade(world, pivot, forward, side, start - 0.12 * windup * sign, radius, body, sign);
                    return;
                }

                if (tick == 0) {
                    if (lunge) lunge(player);
                    world.playSound(pivot, Sound.ITEM_TRIDENT_RIPTIDE_1, 1.0f, 0.75f + pitch);
                    world.playSound(pivot, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.3f, 0.5f + pitch);
                    world.playSound(pivot, Sound.ITEM_TRIDENT_THROW, 1.0f, 0.5f + pitch);
                    if (curve > 0.5) world.playSound(pivot, Sound.BLOCK_SCULK_SENSOR_CLICKING_STOP, 0.7f, 0.6f);
                }
                if (tick == ticks / 2) {
                    world.playSound(pivot, Sound.ENTITY_PLAYER_ATTACK_NODAMAGE, 1.2f, 0.5f + pitch);
                }

                tick++;
                double eased = Math.pow((double) tick / ticks, config.basic_Ease);
                double to = start + 2 * half * eased * sign;

                for (Entity entity : world.getNearbyEntities(pivot, radius + 1.0, radius + 1.0, radius + 1.0)) {
                    if (!isTarget(player, entity) || struck.contains(entity.getUniqueId())) continue;
                    if (!inArc((LivingEntity) entity, pivot, forward, side, normal, radius, from, to)) continue;
                    if (!player.hasLineOfSight(entity)) continue;
                    strike(player, (LivingEntity) entity, pivot, struck.isEmpty());
                    struck.add(entity.getUniqueId());
                }

                trail(world, pivot, forward, side, from, to, radius, edge, body);
                if (tick >= ticks) {
                    blade(world, pivot, forward, side, to, radius, edge, sign);
                    if (struck.isEmpty()) world.playSound(pivot, Sound.BLOCK_HEAVY_CORE_STEP, 0.8f, 0.6f);
                    burden(player, false);
                    cancel();
                    return;
                }
                from = to;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private boolean inArc(LivingEntity target, Location pivot, Vector forward, Vector side, Vector normal, double radius, double from, double to) {
        BoundingBox box = target.getBoundingBox();
        Vector rel = box.getCenter().subtract(pivot.toVector());
        double halfWidth = box.getWidthX() / 2.0;

        double offPlane = rel.dot(normal);
        if (Math.abs(offPlane) > config.basic_Thickness + box.getHeight() / 2.0) return false;

        Vector inPlane = rel.clone().subtract(normal.clone().multiply(offPlane));
        double distance = inPlane.length();
        if (distance > radius + halfWidth) return false;
        if (distance <= halfWidth + 0.3) return true;

        double at = Math.atan2(inPlane.dot(side), inPlane.dot(forward));
        double allowance = Math.asin(Math.min(1.0, halfWidth / distance));
        return at + allowance >= Math.min(from, to) && at - allowance <= Math.max(from, to);
    }

    private void strike(Player player, LivingEntity target, Location pivot, boolean first) {
        DamageSource source = DamageSource.builder(DamageType.PLAYER_ATTACK)
                .withCausingEntity(player)
                .withDirectEntity(player)
                .build();
        new ForceDamage(target, config.basic_Damage, source, true).applyEffect(player);

        Vector push = target.getLocation().toVector().subtract(pivot.toVector()).setY(0);
        if (push.lengthSquared() > 1e-6) {
            push.normalize().multiply(config.basic_Knockback).setY(0.18);
            target.setVelocity(target.getVelocity().add(push));
        }

        World world = target.getWorld();
        Location center = target.getLocation().add(0, target.getHeight() * 0.55, 0);
        world.spawnParticle(Particle.CRIT, center, 14, 0.25, 0.3, 0.25, 0.25);
        world.spawnParticle(Particle.DAMAGE_INDICATOR, center, 3, 0.15, 0.2, 0.15, 0.1);
        Block ground = target.getLocation().subtract(0, 0.2, 0).getBlock();
        if (ground.getType().isSolid()) {
            world.spawnParticle(Particle.BLOCK, target.getLocation().add(0, 0.1, 0), 14, 0.35, 0.05, 0.35, 0.15, ground.getBlockData());
        }
        world.playSound(center, Sound.BLOCK_NETHERITE_BLOCK_HIT, first ? 1.6f : 0.9f, 0.5f);
        world.playSound(center, Sound.ITEM_MACE_SMASH_AIR, first ? 1.3f : 0.7f, 0.55f);
        if (first) {
            world.playSound(center, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.2f, 0.55f);
            world.playSound(center, Sound.ENTITY_RAVAGER_ATTACK, 1.0f, 0.65f);
            world.playSound(center, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 1.0f, 0.85f);
            world.playSound(center, Sound.BLOCK_ANVIL_LAND, 0.5f, 0.55f);
        }
    }

    private void burden(Player player, boolean on) {
        AttributeInstance speed = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speed == null) return;
        if (speed.getModifier(swingKey) != null) speed.removeModifier(swingKey);
        if (!on) return;
        speed.addTransientModifier(new AttributeModifier(swingKey, -config.basic_Self_Slow, AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.ANY));
    }

    public boolean isTarget(Player player, Entity entity) {
        if (!(entity instanceof LivingEntity) || entity == player || entity.isDead() || entity.isInvulnerable()) return false;
        if (entity instanceof ArmorStand || modelManager.isTracked(entity)) return false;
        return !(entity instanceof Player p && p.getGameMode() == GameMode.SPECTATOR);
    }

    private Color mix(Color a, Color b, double t) {
        return Color.fromRGB(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private Location point(Location pivot, Vector forward, Vector side, double angle, double length) {
        return pivot.clone().add(forward.clone().multiply(Math.cos(angle) * length)).add(side.clone().multiply(Math.sin(angle) * length));
    }

    private void trail(World world, Location pivot, Vector forward, Vector side, double from, double to, double radius,
                       Particle.DustTransition edge, Particle.DustTransition body) {
        double inner = config.basic_Trail_Inner;
        int steps = Math.max(2, (int) Math.ceil(Math.abs(to - from) * radius / 0.15));
        for (int i = 0; i <= steps; i++) {
            double a = from + (to - from) * i / steps;
            world.spawnParticle(Particle.DUST_COLOR_TRANSITION, point(pivot, forward, side, a, radius), 1, 0, 0, 0, 0, edge);
            world.spawnParticle(Particle.DUST_COLOR_TRANSITION, point(pivot, forward, side, a, radius - 0.2), 1, 0, 0, 0, 0, edge);
            if (i % 2 == 0) {
                world.spawnParticle(Particle.DUST_COLOR_TRANSITION, point(pivot, forward, side, a, radius - 0.4), 1, 0, 0, 0, 0, edge);
            }
            if (i % 3 == 0) {
                double length = inner + Math.random() * (radius - 0.6 - inner);
                world.spawnParticle(Particle.DUST_COLOR_TRANSITION, point(pivot, forward, side, a, length), 1, 0.03, 0.03, 0.03, 0, body);
            }
        }
    }

    private void blade(World world, Location pivot, Vector forward, Vector side, double angle, double radius, Particle.DustTransition edge, int sign) {
        Vector out = forward.clone().multiply(Math.cos(angle)).add(side.clone().multiply(Math.sin(angle))).normalize();
        Vector tangent = forward.clone().multiply(-Math.sin(angle)).add(side.clone().multiply(Math.cos(angle))).normalize().multiply(sign);
        for (double length = 0.4; length <= radius - 0.6; length += 0.18) {
            world.spawnParticle(Particle.DUST, pivot.clone().add(out.clone().multiply(length)), 1, 0, 0, 0, 0, HANDLE);
        }
        Location head = pivot.clone().add(out.clone().multiply(radius - 0.45));
        for (double u = -0.45; u <= 0.4501; u += 0.075) {
            double reach = 0.42 - u * u * 0.9;
            Location row = head.clone().add(out.clone().multiply(u));
            for (double t = -0.12; t < reach; t += 0.08) {
                world.spawnParticle(Particle.DUST, row.clone().add(tangent.clone().multiply(t)), 1, 0, 0, 0, 0, HEAD);
            }
            world.spawnParticle(Particle.DUST_COLOR_TRANSITION, row.clone().add(tangent.clone().multiply(reach)), 1, 0, 0, 0, 0, edge);
        }
    }
}