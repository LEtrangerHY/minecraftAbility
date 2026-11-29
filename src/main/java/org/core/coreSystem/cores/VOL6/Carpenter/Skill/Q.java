package org.core.coreSystem.cores.VOL6.Carpenter.Skill;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Input;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.core.cool.Cool;
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.cores.VOL6.Carpenter.Passive.basicAttack;
import org.core.coreSystem.cores.VOL6.Carpenter.coreSystem.Carpenter;
import org.core.effect.crowdControl.ForceDamage;
import org.core.effect.crowdControl.Invulnerable;
import org.core.effect.effectPlugin.swingEchoGuard;
import org.core.models.coresObj.carpHookModel;

import java.util.UUID;

public class Q implements SkillBase {

    private static final BlockData CHAIN = Material.IRON_CHAIN.createBlockData();

    private static final int GRAB = 0;
    private static final int DASH = 1;
    private static final int YANK = 2;

    private final Carpenter config;
    private final JavaPlugin plugin;
    private final Cool cool;
    private final basicAttack attack;

    public Q(Carpenter config, JavaPlugin plugin, Cool cool, basicAttack attack) {
        this.config = config;
        this.plugin = plugin;
        this.cool = cool;
        this.attack = attack;
    }

    @Override
    public void Trigger(Player player) {
        UUID uuid = player.getUniqueId();
        if (config.q_using.getOrDefault(uuid, false)) return;

        Input input = player.getCurrentInput();
        int mode = GRAB;
        if (input.isForward() && !input.isBackward()) mode = DASH;
        if (input.isBackward() && !input.isForward()) mode = YANK;

        config.q_using.put(uuid, true);
        swingEchoGuard.swingMainHand(player);
        new Invulnerable(player, (long) Math.ceil(config.q_Range / config.q_Speed + 1) * 50L).applyEffect(player);

        World world = player.getWorld();
        world.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_THROW, 1.0f, 0.6f);
        world.playSound(player.getLocation(), Sound.BLOCK_CHAIN_PLACE, 0.8f, 1.2f);

        throwHook(player, mode);
    }

    private Location hand(Player player) {
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection();
        Vector right = new Vector(-dir.getZ(), 0, dir.getX());
        if (right.lengthSquared() > 1e-6) right.normalize().multiply(0.3);
        return eye.add(0, -0.35, 0).add(right);
    }

    private void throwHook(Player player, int mode) {
        UUID uuid = player.getUniqueId();
        World world = player.getWorld();
        Vector dir = player.getEyeLocation().getDirection().normalize();

        carpHookModel model = new carpHookModel(world, player, hand(player));

        new BukkitRunnable() {
            Location tip = hand(player);
            double travelled = 0;
            boolean returning = false;

            @Override
            public void run() {
                if (!active(player, world)) {
                    finish(uuid, model);
                    cancel();
                    return;
                }

                if (returning) {
                    Vector back = hand(player).toVector().subtract(tip.toVector());
                    if (back.length() <= config.q_Speed * 1.5) {
                        finish(uuid, model);
                        cancel();
                        return;
                    }
                    tip = tip.add(back.normalize().multiply(config.q_Speed * 1.5));
                    model.move(tip, dir);
                    return;
                }

                double step = Math.min(config.q_Speed, config.q_Range - travelled);
                RayTraceResult block = world.rayTraceBlocks(tip, dir, step, FluidCollisionMode.NEVER, true);
                double blockDistance = block != null ? block.getHitPosition().distance(tip.toVector()) : step;
                RayTraceResult hit = world.rayTraceEntities(tip, dir, blockDistance, config.q_Hook_Size, e -> attack.isTarget(player, e));

                if (hit != null && hit.getHitEntity() instanceof LivingEntity target) {
                    model.move(body(target), dir);
                    latchEntity(player, target, mode, model);
                    cancel();
                    return;
                }

                if (block != null) {
                    Location at = block.getHitPosition().toLocation(world);
                    model.move(at, dir);
                    latchBlock(player, at, block, mode, model);
                    cancel();
                    return;
                }

                tip = tip.add(dir.clone().multiply(step));
                travelled += step;
                model.move(tip, dir);

                if (travelled >= config.q_Range - 1e-6) {
                    world.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 0.8f, 1.2f);
                    returning = true;
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void latchEntity(Player player, LivingEntity target, int mode, carpHookModel model) {
        UUID uuid = player.getUniqueId();
        World world = player.getWorld();

        double amp = config.q_Skill_amp * player.getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, "Q"), PersistentDataType.LONG, 0L);
        DamageSource source = DamageSource.builder(DamageType.PLAYER_ATTACK)
                .withCausingEntity(player)
                .withDirectEntity(player)
                .build();

        config.q_damaging.put(uuid, true);
        new ForceDamage(target, config.q_Skill_damage * (1 + amp), source, true).applyEffect(player);
        config.q_damaging.remove(uuid);

        Location at = body(target);
        world.spawnParticle(Particle.BLOCK, at, 8, 0.15, 0.2, 0.15, 0.1, CHAIN);
        world.spawnParticle(Particle.CRIT, at, 6, 0.15, 0.2, 0.15, 0.2);
        world.playSound(at, Sound.ITEM_TRIDENT_HIT, 1.0f, 1.1f);
        world.playSound(at, Sound.BLOCK_CHAIN_HIT, 1.0f, 0.8f);

        if (mode == YANK) {
            Vector fling = player.getLocation().toVector().subtract(target.getLocation().toVector());
            if (fling.lengthSquared() > 1e-6) fling.normalize().multiply(config.q_Yank_Power).setY(0.35);
            target.setVelocity(fling);
            new Invulnerable(player, config.q_Yank_Guard).applyEffect(player);
            world.playSound(at, Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.0f, 0.6f);
            follow(player, target, model, 6);
            return;
        }

        new Invulnerable(player, config.q_Reel_Ticks * 50L).applyEffect(player);

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (!active(player, world) || !target.isValid() || target.isDead()
                        || target.getWorld() != world || tick >= config.q_Reel_Ticks) {
                    end();
                    return;
                }

                model.move(body(target), body(target).toVector().subtract(player.getEyeLocation().toVector()));

                if (mode == DASH) {
                    Vector gap = target.getLocation().add(0, target.getHeight() * 0.5, 0).toVector()
                            .subtract(player.getLocation().add(0, player.getHeight() * 0.5, 0).toVector());
                    player.setFallDistance(0);
                    if (gap.length() <= config.q_Arrive_Distance) {
                        player.setVelocity(gap.normalize().multiply(0.2));
                        end();
                        return;
                    }
                    player.setVelocity(gap.normalize().multiply(config.q_Dash_Speed));
                } else {
                    Vector facing = player.getLocation().getDirection().setY(0);
                    if (facing.lengthSquared() < 1e-6) facing = new Vector(0, 0, 1);
                    Location hold = player.getLocation().add(facing.normalize().multiply(config.q_Hold_Distance));
                    Vector gap = hold.toVector().subtract(target.getLocation().toVector());
                    if (gap.length() <= 0.8) {
                        target.setVelocity(new Vector(0, Math.min(target.getVelocity().getY(), 0), 0));
                        end();
                        return;
                    }
                    target.setVelocity(gap.normalize().multiply(Math.min(config.q_Pull_Speed, gap.length() * 0.6)).setY(Math.max(-0.2, Math.min(0.4, gap.getY() * 0.3))));
                }
                tick++;
            }

            private void end() {
                if (player.isOnline() && !player.isDead()) new Invulnerable(player, config.q_Grace).applyEffect(player);
                if (mode == GRAB && target.isValid() && !target.isDead()) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, config.q_Slow_Ticks, config.q_Slow_Level, false, true, true));
                }
                world.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 0.8f, 1.0f);
                finish(uuid, model);
                cancel();
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private void latchBlock(Player player, Location at, RayTraceResult block, int mode, carpHookModel model) {
        UUID uuid = player.getUniqueId();
        World world = player.getWorld();

        if (block.getHitBlock() != null) {
            world.spawnParticle(Particle.BLOCK, at, 10, 0.15, 0.15, 0.15, 0.1, block.getHitBlock().getBlockData());
        }
        world.playSound(at, Sound.ITEM_TRIDENT_HIT_GROUND, 1.0f, 1.0f);

        if (mode != DASH) {
            world.playSound(at, Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 0.8f, 1.4f);
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> finish(uuid, model), 4L);
            return;
        }

        new Invulnerable(player, config.q_Reel_Ticks * 50L).applyEffect(player);

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (!active(player, world) || tick >= config.q_Reel_Ticks) {
                    finish(uuid, model);
                    cancel();
                    return;
                }

                Vector gap = at.toVector().subtract(player.getLocation().add(0, player.getHeight() * 0.5, 0).toVector());
                player.setFallDistance(0);
                if (gap.length() <= config.q_Arrive_Distance) {
                    player.setVelocity(gap.normalize().multiply(0.2));
                    new Invulnerable(player, config.q_Grace).applyEffect(player);
                    world.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 0.8f, 1.0f);
                    finish(uuid, model);
                    cancel();
                    return;
                }
                player.setVelocity(gap.normalize().multiply(config.q_Dash_Speed));
                tick++;
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private void follow(Player player, LivingEntity target, carpHookModel model, int ticks) {
        UUID uuid = player.getUniqueId();
        World world = player.getWorld();

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (!active(player, world) || tick >= ticks || !target.isValid() || target.getWorld() != world) {
                    finish(uuid, model);
                    cancel();
                    return;
                }
                model.move(body(target), body(target).toVector().subtract(player.getEyeLocation().toVector()));
                tick++;
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private boolean active(Player player, World world) {
        return player.isOnline() && !player.isDead() && player.getWorld() == world
                && config.q_using.getOrDefault(player.getUniqueId(), false);
    }

    private Location body(LivingEntity target) {
        return target.getLocation().add(0, target.getHeight() * 0.6, 0);
    }

    private void finish(UUID uuid, carpHookModel model) {
        model.remove();
        config.q_using.remove(uuid);
    }
}