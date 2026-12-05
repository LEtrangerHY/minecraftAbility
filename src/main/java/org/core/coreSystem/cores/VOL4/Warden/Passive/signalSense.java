package org.core.coreSystem.cores.VOL4.Warden.Passive;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.Vibration;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.Warden;
import org.core.effect.crowdControl.Stun;
import org.core.models.absModelSystem.modelManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class signalSense {

    private static final Color SCULK_DIM = Color.fromRGB(8, 52, 62);
    private static final Color SCULK_GLOW = Color.fromRGB(40, 220, 235);

    private final Warden config;

    public signalSense(Warden config) {
        this.config = config;
    }

    public double value(Player warden) {
        return config.signal.getOrDefault(warden.getUniqueId(), 0.0);
    }

    public double curve(Player warden) {
        return Math.pow(Math.min(1.0, value(warden) / config.signal_Max), config.signal_Curve);
    }

    public double power(Player warden) {
        return config.signal_Damage_Max * curve(warden);
    }

    public double speed(Player warden) {
        return config.signal_Speed_Max * curve(warden);
    }

    public boolean silenced(Player warden) {
        Integer start = config.q_Start.get(warden.getUniqueId());
        if (start == null) return false;
        if (Bukkit.getCurrentTick() - start >= config.q_Duration) {
            config.q_Start.remove(warden.getUniqueId());
            config.q_Heard.remove(warden.getUniqueId());
            return false;
        }
        return true;
    }

    public double radius(Player warden) {
        return config.signal_Radius * (silenced(warden) ? 1.0 + config.q_Range_Bonus : 1.0);
    }

    private void gain(Player warden, Location source, double base, Entity actor) {
        if (source.getWorld() != warden.getWorld()) return;
        double radius = radius(warden);
        double distance = source.distance(warden.getLocation());
        if (distance > radius) return;

        double factor = Math.max(config.signal_Min_Factor, 1.0 - distance / radius);
        config.signal.put(warden.getUniqueId(), Math.min(config.signal_Max, value(warden) + base * factor));
        config.signal_Last.put(warden.getUniqueId(), Bukkit.getCurrentTick());
        receive(warden, source, base, distance);
        hush(warden, actor, base * factor);
    }

    private void hush(Player warden, Entity actor, double amount) {
        if (actor == null || !silenced(warden) || !sensed(warden, actor)) return;
        if (actor.getLocation().distance(warden.getLocation()) > radius(warden)) return;

        HashMap<UUID, Double> heard = config.q_Heard.computeIfAbsent(warden.getUniqueId(), k -> new HashMap<>());
        double total = heard.getOrDefault(actor.getUniqueId(), 0.0) + amount;
        if (total < config.q_Threshold) {
            heard.put(actor.getUniqueId(), total);
            return;
        }

        heard.put(actor.getUniqueId(), 0.0);
        new Stun(actor, config.q_Stun).applyEffect(warden);

        World world = actor.getWorld();
        Location head = actor.getLocation().add(0, ((LivingEntity) actor).getHeight() + 0.2, 0);
        world.spawnParticle(Particle.SCULK_CHARGE_POP, head, 14, 0.3, 0.2, 0.3, 0.04);
        world.spawnParticle(Particle.SCULK_SOUL, actor.getLocation().add(0, 0.2, 0), 6, 0.3, 0.05, 0.3, 0.03);
        world.playSound(head, Sound.BLOCK_SCULK_SENSOR_CLICKING, 1.2f, 1.4f);
        world.playSound(head, Sound.BLOCK_SCULK_CATALYST_BLOOM, 1.0f, 0.8f);
        warden.playSound(warden.getLocation(), Sound.ENTITY_WARDEN_TENDRIL_CLICKS, 1.0f, 1.0f);
    }

    private void receive(Player warden, Location source, double base, double distance) {
        UUID uuid = warden.getUniqueId();
        int now = Bukkit.getCurrentTick();
        boolean loud = base >= config.signal_Vibe_Loud;
        if (!loud && now - config.signal_Vibe.getOrDefault(uuid, Integer.MIN_VALUE / 2) < config.signal_Vibe_Gap) return;
        config.signal_Vibe.put(uuid, now);

        World world = warden.getWorld();
        Location origin = source.clone().add(0, 0.6, 0);
        int arrival = Math.max(4, (int) Math.round(distance * 2));
        world.spawnParticle(Particle.VIBRATION, origin, 1, new Vibration(new Vibration.Destination.EntityDestination(warden), arrival));
        world.spawnParticle(Particle.SCULK_CHARGE_POP, origin, loud ? 6 : 2, 0.15, 0.1, 0.15, 0.02);
        warden.playSound(warden.getLocation(), Sound.BLOCK_SCULK_SENSOR_CLICKING, loud ? 0.7f : 0.35f, 0.8f + (float) Math.min(1.0, base / 12.0) * 0.6f);
    }

    private int tier(double signal) {
        int step = 0;
        for (int i = 0; i < config.slow_Steps.size(); i++) {
            if (signal >= config.slow_Steps.get(i)) step = i;
        }
        return step;
    }

    private void ring(Player warden, int now) {
        double curve = curve(warden);
        double r = radius(warden);
        Location center = warden.getLocation();
        double y = center.getY() + 0.15;
        int r0 = (int) (SCULK_DIM.getRed() + (SCULK_GLOW.getRed() - SCULK_DIM.getRed()) * curve);
        int g0 = (int) (SCULK_DIM.getGreen() + (SCULK_GLOW.getGreen() - SCULK_DIM.getGreen()) * curve);
        int b0 = (int) (SCULK_DIM.getBlue() + (SCULK_GLOW.getBlue() - SCULK_DIM.getBlue()) * curve);
        Particle.DustTransition dust = new Particle.DustTransition(Color.fromRGB(r0, g0, b0), SCULK_DIM, (float) (0.6 + 0.5 * curve));
        double spin = now * 0.01;
        int points = config.signal_Ring_Points;
        for (int i = 0; i < points; i++) {
            double theta = spin + Math.PI * 2 * i / points;
            Location p = new Location(center.getWorld(), center.getX() + Math.cos(theta) * r, y, center.getZ() + Math.sin(theta) * r);
            warden.spawnParticle(Particle.DUST_COLOR_TRANSITION, p, 1, 0, 0, 0, 0, dust);
        }
    }

    private void shriek(Player warden, int tier) {
        World world = warden.getWorld();
        Location center = warden.getLocation();
        world.spawnParticle(Particle.SHRIEK, center.clone().add(0, 0.5, 0), 1, 0, 0, 0, 0, 0);
        int points = 24;
        for (int i = 0; i < points; i++) {
            double theta = Math.PI * 2 * i / points;
            world.spawnParticle(Particle.SCULK_SOUL, center.clone().add(Math.cos(theta) * 0.8, 0.2, Math.sin(theta) * 0.8), 0, Math.cos(theta), 0.15, Math.sin(theta), 0.12);
        }
        world.playSound(center, Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 0.5f + tier * 0.2f, 1.3f - tier * 0.15f);
    }

    private boolean sensed(Player warden, Entity entity) {
        if (!(entity instanceof LivingEntity) || entity == warden || entity.isDead()) return false;
        if (entity instanceof ArmorStand || modelManager.isTracked(entity)) return false;
        return !(entity instanceof Player player && player.getGameMode() == GameMode.SPECTATOR);
    }

    private List<Player> wardens() {
        List<Player> list = new ArrayList<>();
        for (UUID uuid : config.managed) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && !player.isDead()) list.add(player);
        }
        return list;
    }

    public void tick(Player warden, int now) {
        UUID uuid = warden.getUniqueId();
        if (now - config.signal_Last.getOrDefault(uuid, Integer.MIN_VALUE / 2) >= config.signal_Quiet) {
            double faded = value(warden) - config.signal_Fade / 20.0;
            if (faded <= 0) config.signal.remove(uuid);
            else config.signal.put(uuid, faded);
        }

        int tier = tier(value(warden));
        int lastTier = config.signal_Tier.getOrDefault(uuid, 0);
        if (tier > lastTier) shriek(warden, tier);
        if (tier != lastTier) config.signal_Tier.put(uuid, tier);

        if (now % config.signal_Ring_Interval == 0) ring(warden, now);

        boolean air = now % 2 == 0;
        boolean move = now % config.signal_Move_Interval == 0;
        if (!air && !move) return;

        double r = radius(warden);
        List<Entity> nearby = new ArrayList<>();
        for (Entity entity : warden.getWorld().getNearbyEntities(warden.getLocation(), r, r, r)) {
            if (sensed(warden, entity) && entity.getLocation().distance(warden.getLocation()) <= r) nearby.add(entity);
        }

        if (air) {
            Map<UUID, Integer> before = config.trace_Air.getOrDefault(uuid, Map.of());
            Map<UUID, Integer> after = new HashMap<>();
            for (Entity entity : nearby) {
                int airborne = before.getOrDefault(entity.getUniqueId(), 0);
                if (entity.isOnGround()) {
                    boolean sneaking = entity instanceof Player player && player.isSneaking();
                    if (airborne >= config.signal_Air_Ticks && !sneaking) gain(warden, entity.getLocation(), config.gain_Land, entity);
                    after.put(entity.getUniqueId(), 0);
                } else {
                    after.put(entity.getUniqueId(), airborne + 2);
                }
            }
            config.trace_Air.put(uuid, after);
        }

        if (move) {
            Map<UUID, Location> before = config.trace_Spot.getOrDefault(uuid, Map.of());
            Map<UUID, Location> after = new HashMap<>();
            for (Entity entity : nearby) {
                Location spot = entity.getLocation();
                Location last = before.get(entity.getUniqueId());
                after.put(entity.getUniqueId(), spot);
                if (last == null || last.getWorld() != spot.getWorld()) continue;

                double dx = spot.getX() - last.getX();
                double dz = spot.getZ() - last.getZ();
                double moved = Math.sqrt(dx * dx + dz * dz);

                if (entity instanceof Player player) {
                    if (player.isSneaking()) continue;
                    if (player.isSprinting() && moved > config.walk_Distance) gain(warden, spot, config.gain_Run, entity);
                    else if (moved > config.walk_Distance) gain(warden, spot, config.gain_Walk, entity);
                } else if (moved > config.run_Distance) {
                    gain(warden, spot, config.gain_Run, entity);
                } else if (moved > config.walk_Distance) {
                    gain(warden, spot, config.gain_Walk, entity);
                }
            }
            config.trace_Spot.put(uuid, after);
        }
    }

    public void skill(Player caster) {
        for (Player warden : wardens()) {
            if (warden != caster) gain(warden, caster.getLocation(), config.gain_Skill, caster);
        }
    }

    public void projectile(Entity projectile, Object shooter) {
        for (Player warden : wardens()) {
            if (shooter != warden) gain(warden, projectile.getLocation(), config.gain_Projectile, shooter instanceof Entity e ? e : null);
        }
    }

    public void hit(Entity victim, Entity causer) {
        if (causer == null) return;
        for (Player warden : wardens()) {
            if (causer == warden) continue;
            if (victim == warden) gain(warden, causer.getLocation(), config.gain_Self_Hit, causer);
            else gain(warden, victim.getLocation(), config.gain_Other_Hit, causer);
        }
    }

    public void slow(Player warden, LivingEntity target, int now) {
        UUID id = target.getUniqueId();
        if (config.slowed_Until.getOrDefault(id, Integer.MIN_VALUE) > now) return;

        int step = tier(value(warden));
        int ticks = config.slow_Ticks.get(step);
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, ticks, config.slow_Levels.get(step), false, true, true));
        config.slowed_Until.put(id, now + ticks);
    }

    public void sweep(int now) {
        config.slowed_Until.values().removeIf(until -> until <= now);
    }
}