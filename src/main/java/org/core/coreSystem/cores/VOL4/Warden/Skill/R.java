package org.core.coreSystem.cores.VOL4.Warden.Skill;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.cores.VOL4.Warden.Passive.basicAttack;
import org.core.coreSystem.cores.VOL4.Warden.Passive.ironMask;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.Warden;
import org.core.effect.crowdControl.Grounding;
import org.core.effect.crowdControl.Stiff;
import org.core.effect.crowdControl.Stun;

import java.util.ArrayList;
import java.util.List;

public class R implements SkillBase {

    private static final Particle.DustTransition ASH = new Particle.DustTransition(Color.fromRGB(80, 78, 84), Color.fromRGB(20, 20, 22), 1.0f);
    private static final Particle.DustTransition SHELL = new Particle.DustTransition(Color.fromRGB(150, 150, 160), Color.fromRGB(50, 48, 54), 0.8f);

    private final Warden config;
    private final JavaPlugin plugin;
    private final basicAttack attack;
    private final ironMask mask;

    public R(Warden config, JavaPlugin plugin, basicAttack attack, ironMask mask) {
        this.config = config;
        this.plugin = plugin;
        this.attack = attack;
        this.mask = mask;
    }

    @Override
    public void Trigger(Player player) {
        World world = player.getWorld();
        Location feet = player.getLocation();

        int now = Bukkit.getCurrentTick();
        config.r_Guard_Saved.put(player.getUniqueId(), mask.guard(player, now));
        config.r_Guard_Start.put(player.getUniqueId(), now);

        Vector dir = player.getEyeLocation().getDirection();
        dir.setY(Math.max(config.r_Pitch_Min, Math.min(config.r_Pitch_Max, dir.getY())));
        Vector launch = dir.normalize().multiply(config.r_Dash_Speed);
        Vector flat = launch.clone().setY(0);

        player.setVelocity(launch);
        carry(player, launch);

        double r = config.r_Radius;
        int points = 40;
        for (int i = 0; i < points; i++) {
            double theta = Math.PI * 2 * i / points;
            world.spawnParticle(Particle.DUST_COLOR_TRANSITION, feet.clone().add(Math.cos(theta) * r, 0.15, Math.sin(theta) * r), 1, 0, 0, 0, 0, ASH);
        }
        world.spawnParticle(Particle.LARGE_SMOKE, feet.clone().add(0, 0.3, 0), 12, 0.5, 0.1, 0.5, 0.04);
        world.playSound(feet, Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.2f, 0.5f);
        world.playSound(feet, Sound.ENTITY_BREEZE_WIND_BURST, 1.0f, 0.6f);
        world.playSound(feet, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 0.9f, 0.6f);

        run(player, flat);
    }

    private List<LivingEntity> carry(Player player, Vector velocity) {
        List<LivingEntity> carried = new ArrayList<>();
        Location center = player.getLocation();
        double r = config.r_Radius;
        for (Entity entity : player.getWorld().getNearbyEntities(center.clone().add(0, 1.0, 0), r, r, r)) {
            if (!attack.isTarget(player, entity)) continue;
            if (entity.getLocation().distance(center) > r) continue;
            entity.setVelocity(velocity);
            carried.add((LivingEntity) entity);
        }
        return carried;
    }

    private boolean interrupted(Player player, Vector flat) {
        if (Stun.isStunned(player) || Stiff.isStiff(player) || Grounding.isGrounded(player)) return true;
        Vector now = player.getVelocity().setY(0);
        Vector axis = flat.clone().normalize();
        double along = now.dot(axis);
        double lateral = now.clone().subtract(axis.clone().multiply(along)).length();
        return along < 0 || lateral > config.r_Push_Tolerance;
    }

    private void run(Player player, Vector flat) {
        new BukkitRunnable() {
            int tick = 0;
            boolean dashing = true;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || tick >= config.r_Guard_Ticks) {
                    cancel();
                    return;
                }

                World world = player.getWorld();
                tick++;

                if (dashing) {
                    if (tick > config.r_Dash_Ticks || interrupted(player, flat)) {
                        dashing = false;
                    } else {
                        Vector velocity = flat.clone().setY(player.getVelocity().getY());
                        player.setVelocity(velocity);
                        for (LivingEntity target : carry(player, velocity)) {
                            world.spawnParticle(Particle.SMOKE, target.getLocation().add(0, target.getHeight() / 2, 0), 2, 0.2, 0.3, 0.2, 0.01);
                        }
                        world.spawnParticle(Particle.DUST_COLOR_TRANSITION, player.getLocation().add(0, 0.8, 0), 4, 0.3, 0.4, 0.3, 0, ASH);
                    }
                }

                if (tick % 4 == 0 && mask.phase(player) == ironMask.MASKED) {
                    double saved = config.r_Guard_Saved.getOrDefault(player.getUniqueId(), config.r_Guard);
                    double span = config.r_Guard - saved;
                    double strength = span <= 1e-6 ? 0.0 : (mask.guard(player, Bukkit.getCurrentTick()) - saved) / span;
                    int points = (int) Math.round(4 + 10 * strength);
                    Location chest = player.getLocation().add(0, 1.1, 0);
                    double spin = tick * 0.15;
                    for (int i = 0; i < points; i++) {
                        double theta = spin + Math.PI * 2 * i / points;
                        world.spawnParticle(Particle.DUST_COLOR_TRANSITION, chest.clone().add(Math.cos(theta) * 0.75, Math.sin(theta * 2) * 0.25, Math.sin(theta) * 0.75), 1, 0, 0, 0, 0, SHELL);
                    }
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}