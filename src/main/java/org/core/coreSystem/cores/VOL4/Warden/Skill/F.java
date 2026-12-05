package org.core.coreSystem.cores.VOL4.Warden.Skill;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.cores.VOL4.Warden.Passive.ironMask;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.Warden;
import org.core.effect.damageSystem.ForceDamage;
import org.core.effect.crowdControl.IgnoreCC;
import org.core.effect.crowdControl.Stiff;
import org.core.effect.crowdControl.Stun;

import java.util.UUID;

public class F implements SkillBase {

    private static final Particle.DustTransition EDGE = new Particle.DustTransition(Color.fromRGB(40, 220, 235), Color.fromRGB(10, 40, 48), 1.4f);
    private static final Particle.DustTransition BODY = new Particle.DustTransition(Color.fromRGB(74, 62, 66), Color.fromRGB(18, 16, 18), 0.9f);
    private static final Particle.DustOptions HANDLE = new Particle.DustOptions(Color.fromRGB(46, 36, 34), 0.7f);
    private static final Particle.DustOptions HEAD = new Particle.DustOptions(Color.fromRGB(58, 50, 54), 0.6f);

    private final Warden config;
    private final JavaPlugin plugin;
    private final ironMask mask;

    public F(Warden config, JavaPlugin plugin, ironMask mask) {
        this.config = config;
        this.plugin = plugin;
        this.mask = mask;
    }

    @Override
    public void Trigger(Player player) {
        UUID uuid = player.getUniqueId();
        int now = Bukkit.getCurrentTick();
        config.f_Empower.put(uuid, now);

        World world = player.getWorld();
        Location chest = player.getLocation().add(0, 1.1, 0);
        world.spawnParticle(Particle.SCULK_SOUL, chest, 12, 0.4, 0.4, 0.4, 0.03);
        world.spawnParticle(Particle.DUST_COLOR_TRANSITION, chest, 16, 0.35, 0.5, 0.35, 0, EDGE);
        world.playSound(chest, Sound.ENTITY_WARDEN_AGITATED, 1.0f, 0.8f);
        world.playSound(chest, Sound.BLOCK_CHAIN_PLACE, 1.0f, 0.6f);

        aura(player, now);
    }

    public boolean isEmpowered(Player player) {
        Integer start = config.f_Empower.get(player.getUniqueId());
        if (start == null) return false;
        if (Bukkit.getCurrentTick() - start > config.f_Window) {
            config.f_Empower.remove(player.getUniqueId());
            return false;
        }
        return true;
    }

    private void aura(Player player, int start) {
        new BukkitRunnable() {
            @Override
            public void run() {
                Integer current = config.f_Empower.get(player.getUniqueId());
                if (!player.isOnline() || player.isDead() || current == null || current != start) {
                    cancel();
                    return;
                }
                if (!isEmpowered(player)) {
                    World world = player.getWorld();
                    world.spawnParticle(Particle.SMOKE, player.getLocation().add(0, 1.0, 0), 6, 0.2, 0.2, 0.2, 0.01);
                    world.playSound(player.getLocation(), Sound.BLOCK_SCULK_SENSOR_CLICKING_STOP, 0.6f, 0.6f);
                    cancel();
                    return;
                }

                Location eye = player.getEyeLocation();
                Vector forward = eye.getDirection().setY(0);
                if (forward.lengthSquared() < 1e-6) forward = new Vector(0, 0, 1);
                forward.normalize();
                Vector right = new Vector(-forward.getZ(), 0, forward.getX());
                Location hand = player.getLocation().add(0, 1.0, 0).add(right.multiply(0.4)).add(forward.multiply(0.3));
                player.getWorld().spawnParticle(Particle.DUST_COLOR_TRANSITION, hand, 2, 0.08, 0.15, 0.08, 0, EDGE);
                player.getWorld().spawnParticle(Particle.SCULK_SOUL, hand, 1, 0.05, 0.1, 0.05, 0.01);
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    public long seize(Player player, LivingEntity target) {
        UUID uuid = player.getUniqueId();
        config.f_Empower.remove(uuid);
        config.basic_Descend.remove(uuid);

        boolean berserk = mask.phase(player) == ironMask.BERSERK;
        long stun = berserk ? config.f_Stun_Berserk : config.f_Stun;
        int chops = berserk ? config.f_Chops_Berserk : config.f_Chops;

        new Stun(target, stun).applyEffect(player);

        World world = player.getWorld();
        Location center = target.getLocation().add(0, target.getHeight() / 2, 0);
        world.spawnParticle(Particle.SCULK_SOUL, center, 10, 0.3, 0.4, 0.3, 0.04);
        world.spawnParticle(Particle.SHRIEK, player.getLocation().add(0, 0.5, 0), 1, 0, 0, 0, 0, 0);
        world.playSound(center, Sound.BLOCK_CHAIN_PLACE, 1.2f, 0.5f);
        world.playSound(center, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 1.0f, 0.7f);
        world.playSound(player.getLocation(), Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 1.0f, 1.1f);
        if (berserk) world.playSound(center, Sound.ENTITY_WARDEN_ROAR, 0.8f, 1.1f);

        long total = (config.f_Dash_Ticks + (long) chops * config.f_Chop_Interval + 2L) * 50L;
        IgnoreCC.apply(player, total + 100L);
        run(player, target, chops);
        return total;
    }

    private void focus(Player player, LivingEntity target) {
        Vector gap = target.getLocation().toVector().subtract(player.getLocation().toVector());
        if (gap.getX() == 0 && gap.getZ() == 0) return;
        float yaw = (float) Math.toDegrees(Math.atan2(-gap.getX(), gap.getZ()));
        player.setRotation(yaw, player.getLocation().getPitch());
    }

    private void release(Player player) {
        IgnoreCC.clear(player);
        Stiff.breakStiff(player);
    }

    private void run(Player player, LivingEntity target, int chops) {
        new BukkitRunnable() {
            int tick = 0;
            boolean reached = false;
            int frame = -1;
            double last = Math.toRadians(config.f_Raise_Angle);

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || !target.isValid() || target.isDead()
                        || target.getWorld() != player.getWorld()) {
                    release(player);
                    cancel();
                    return;
                }

                tick++;
                double distance = target.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0).length();

                if (!reached) {
                    if (distance <= config.f_Reach_Distance) {
                        reached = true;
                    } else if (tick > config.f_Dash_Ticks) {
                        if (distance > config.f_Hold_Distance) {
                            release(player);
                            cancel();
                            return;
                        }
                        reached = true;
                    } else {
                        Vector toward = target.getLocation().add(0, target.getHeight() / 2, 0).toVector()
                                .subtract(player.getLocation().add(0, 1.0, 0).toVector());
                        player.setVelocity(toward.normalize().multiply(config.f_Dash_Speed));
                        player.getWorld().spawnParticle(Particle.DUST_COLOR_TRANSITION, player.getLocation().add(0, 0.8, 0), 3, 0.25, 0.35, 0.25, 0, BODY);
                        return;
                    }
                    new Stiff(player, (long) chops * config.f_Chop_Interval * 50L + 50L, true).applyEffect(player);
                }

                player.setVelocity(new Vector(0, Math.min(0, player.getVelocity().getY()), 0));
                target.setVelocity(new Vector(0, Math.min(0, target.getVelocity().getY()), 0));
                focus(player, target);

                frame++;
                int index = frame / config.f_Chop_Interval;
                int step = frame % config.f_Chop_Interval;
                if (index >= chops) {
                    release(player);
                    cancel();
                    return;
                }

                boolean finale = index == chops - 1;
                Frame f = new Frame(player, target, index, finale);
                int raise = config.f_Raise_Frames;
                int swing = config.f_Swing_Frames;

                if (step < raise) {
                    double t = (step + 1) / (double) raise;
                    double angle = Math.toRadians(config.f_Raise_Angle + (finale ? 15 : 0) * t);
                    if (step == 0) raiseSound(f);
                    blade(f, angle, BODY);
                    last = angle;
                } else if (step < raise + swing) {
                    double t = (step - raise + 1) / (double) swing;
                    double top = Math.toRadians(config.f_Raise_Angle + (finale ? 15 : 0));
                    double bottom = Math.toRadians(config.f_Strike_Angle);
                    double angle = top + (bottom - top) * Math.pow(t, config.f_Swing_Ease);
                    if (step == raise) swingSound(f);
                    trail(f, last, angle);
                    last = angle;
                    if (step == raise + swing - 1) {
                        blade(f, angle, EDGE);
                        impact(f);
                    }
                } else if (step == raise + swing) {
                    afterglow(f);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private class Frame {
        final World world;
        final Player player;
        final LivingEntity target;
        final Location pivot;
        final Vector forward;
        final Vector up;
        final double radius;
        final int index;
        final boolean finale;

        Frame(Player player, LivingEntity target, int index, boolean finale) {
            this.world = player.getWorld();
            this.player = player;
            this.target = target;
            this.index = index;
            this.finale = finale;
            this.pivot = player.getLocation().add(0, 1.6, 0);
            Vector flat = target.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
            if (flat.lengthSquared() < 1e-6) flat = player.getLocation().getDirection().setY(0);
            this.forward = flat.normalize();
            Vector right = new Vector(-forward.getZ(), 0, forward.getX());
            double roll = Math.toRadians(finale ? 0 : (index % 2 == 0 ? config.f_Roll : -config.f_Roll));
            this.up = new Vector(0, Math.cos(roll), 0).add(right.multiply(Math.sin(roll))).normalize();
            double distance = target.getLocation().distance(player.getLocation());
            this.radius = Math.max(2.0, Math.min(3.8, distance + 0.5));
        }

        Location point(double angle, double length) {
            return pivot.clone().add(forward.clone().multiply(Math.cos(angle) * length)).add(up.clone().multiply(Math.sin(angle) * length));
        }
    }

    private void trail(Frame f, double from, double to) {
        int steps = Math.max(3, (int) Math.ceil(Math.abs(to - from) * f.radius / 0.12));
        for (int i = 0; i <= steps; i++) {
            double a = from + (to - from) * i / steps;
            f.world.spawnParticle(Particle.DUST_COLOR_TRANSITION, f.point(a, f.radius), 1, 0, 0, 0, 0, EDGE);
            f.world.spawnParticle(Particle.DUST_COLOR_TRANSITION, f.point(a, f.radius - 0.2), 1, 0, 0, 0, 0, EDGE);
            if (i % 2 == 0) f.world.spawnParticle(Particle.DUST_COLOR_TRANSITION, f.point(a, f.radius - 0.45), 1, 0, 0, 0, 0, EDGE);
            if (i % 3 == 0) {
                double length = 1.0 + Math.random() * (f.radius - 1.6);
                f.world.spawnParticle(Particle.DUST_COLOR_TRANSITION, f.point(a, length), 1, 0.03, 0.03, 0.03, 0, BODY);
            }
        }
    }

    private void blade(Frame f, double angle, Particle.DustTransition edge) {
        Vector out = f.forward.clone().multiply(Math.cos(angle)).add(f.up.clone().multiply(Math.sin(angle))).normalize();
        Vector tangent = f.forward.clone().multiply(Math.sin(angle)).subtract(f.up.clone().multiply(Math.cos(angle))).normalize();
        for (double length = 0.4; length <= f.radius - 0.6; length += 0.18) {
            f.world.spawnParticle(Particle.DUST, f.pivot.clone().add(out.clone().multiply(length)), 1, 0, 0, 0, 0, HANDLE);
        }
        Location head = f.pivot.clone().add(out.clone().multiply(f.radius - 0.45));
        for (double u = -0.45; u <= 0.4501; u += 0.075) {
            double reach = 0.42 - u * u * 0.9;
            Location row = head.clone().add(out.clone().multiply(u));
            for (double t = -0.12; t < reach; t += 0.08) {
                f.world.spawnParticle(Particle.DUST, row.clone().add(tangent.clone().multiply(t)), 1, 0, 0, 0, 0, HEAD);
            }
            f.world.spawnParticle(Particle.DUST_COLOR_TRANSITION, row.clone().add(tangent.clone().multiply(reach)), 1, 0, 0, 0, 0, edge);
        }
    }

    private void raiseSound(Frame f) {
        Location at = f.player.getLocation();
        float rise = (float) Math.min(0.3, f.index * 0.06);
        f.world.playSound(at, Sound.ENTITY_WARDEN_HEARTBEAT, 1.0f, 0.8f + rise);
        f.world.playSound(at, Sound.ITEM_ARMOR_EQUIP_NETHERITE, 0.8f, 0.6f + rise);
        if (f.finale) f.world.playSound(at, Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 0.9f, 0.8f);
    }

    private void swingSound(Frame f) {
        Location at = f.player.getLocation();
        float rise = (float) Math.min(0.3, f.index * 0.06);
        f.world.playSound(at, Sound.ITEM_TRIDENT_RIPTIDE_1, 1.0f, 0.8f + rise);
        f.world.playSound(at, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.2f, 0.5f + rise);
    }

    private void impact(Frame f) {
        DamageSource source = DamageSource.builder(DamageType.PLAYER_ATTACK)
                .withCausingEntity(f.player)
                .withDirectEntity(f.player)
                .build();
        new ForceDamage(f.target, config.f_Chop_Damage, source, true).applyEffect(f.player);

        Location feet = f.target.getLocation();
        Location center = feet.clone().add(0, f.target.getHeight() * 0.55, 0);
        f.world.spawnParticle(Particle.CRIT, center, f.finale ? 30 : 16, 0.3, 0.35, 0.3, 0.3);
        f.world.spawnParticle(Particle.SCULK_CHARGE_POP, center, f.finale ? 14 : 6, 0.3, 0.3, 0.3, 0.05);

        Block ground = feet.clone().subtract(0, 0.2, 0).getBlock();
        double ring = f.finale ? 1.8 : 1.0;
        int points = f.finale ? 28 : 16;
        for (int i = 0; i < points; i++) {
            double theta = Math.PI * 2 * i / points;
            Location p = feet.clone().add(Math.cos(theta) * ring, 0.1, Math.sin(theta) * ring);
            f.world.spawnParticle(Particle.DUST_COLOR_TRANSITION, p, 1, 0, 0, 0, 0, EDGE);
            if (ground.getType().isSolid()) {
                f.world.spawnParticle(Particle.BLOCK, p, 2, 0.05, 0.05, 0.05, 0.1, ground.getBlockData());
            }
        }

        float pitch = 0.5f + (float) (Math.random() * 0.1);
        f.world.playSound(center, Sound.BLOCK_NETHERITE_BLOCK_HIT, 1.6f, pitch);
        f.world.playSound(center, Sound.ITEM_MACE_SMASH_GROUND, 1.3f, 0.6f + (float) Math.min(0.2, f.index * 0.04));
        f.world.playSound(center, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 1.1f, 0.8f);
        f.world.playSound(center, Sound.ENTITY_IRON_GOLEM_ATTACK, 0.9f, 0.55f);
        if (f.finale) {
            f.world.spawnParticle(Particle.SHRIEK, feet.clone().add(0, 0.3, 0), 1, 0, 0, 0, 0, 0);
            f.world.spawnParticle(Particle.SCULK_SOUL, feet.clone().add(0, 0.2, 0), 20, 0.8, 0.1, 0.8, 0.06);
            f.world.playSound(center, Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 1.5f, 0.6f);
            f.world.playSound(center, Sound.BLOCK_ANVIL_LAND, 0.8f, 0.5f);
            f.world.playSound(center, Sound.ENTITY_RAVAGER_ATTACK, 1.0f, 0.6f);
        }
    }

    private void afterglow(Frame f) {
        Location feet = f.target.getLocation();
        f.world.spawnParticle(Particle.SMOKE, feet.clone().add(0, 0.2, 0), f.finale ? 14 : 5, 0.4, 0.05, 0.4, 0.02);
    }
}