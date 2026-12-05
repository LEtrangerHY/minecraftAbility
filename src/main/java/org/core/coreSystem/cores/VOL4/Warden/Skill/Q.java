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
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.cores.VOL4.Warden.Passive.signalSense;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.Warden;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Q implements SkillBase {

    private static final Particle.DustTransition WAVE = new Particle.DustTransition(Color.fromRGB(40, 220, 235), Color.fromRGB(8, 52, 62), 1.1f);
    private static final Particle.DustTransition MARK = new Particle.DustTransition(Color.fromRGB(40, 220, 235), Color.fromRGB(8, 52, 62), 0.6f);

    private final Warden config;
    private final JavaPlugin plugin;
    private final signalSense signal;

    public Q(Warden config, JavaPlugin plugin, signalSense signal) {
        this.config = config;
        this.plugin = plugin;
        this.signal = signal;
    }

    @Override
    public void Trigger(Player player) {
        UUID uuid = player.getUniqueId();
        int start = Bukkit.getCurrentTick();
        config.q_Start.put(uuid, start);
        config.q_Heard.put(uuid, new HashMap<>());

        World world = player.getWorld();
        Location feet = player.getLocation();
        world.spawnParticle(Particle.SCULK_SOUL, feet.clone().add(0, 0.3, 0), 14, 0.6, 0.1, 0.6, 0.05);
        world.playSound(feet, Sound.ENTITY_WARDEN_LISTENING, 1.2f, 0.8f);
        world.playSound(feet, Sound.BLOCK_SCULK_CATALYST_BLOOM, 1.0f, 0.7f);
        world.playSound(feet, Sound.BLOCK_SCULK_SPREAD, 1.0f, 0.6f);

        run(player, start);
    }

    private void run(Player player, int start) {
        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                Integer current = config.q_Start.get(player.getUniqueId());
                if (!player.isOnline() || player.isDead() || current == null || current != start || !signal.silenced(player)) {
                    cancel();
                    return;
                }

                World world = player.getWorld();
                Location feet = player.getLocation();
                double radius = signal.radius(player);

                if (tick < 8) {
                    double r = radius * (tick + 1) / 8.0;
                    int points = (int) Math.max(16, r * 8);
                    for (int i = 0; i < points; i++) {
                        double theta = Math.PI * 2 * i / points;
                        world.spawnParticle(Particle.DUST_COLOR_TRANSITION, feet.clone().add(Math.cos(theta) * r, 0.2, Math.sin(theta) * r), 1, 0, 0, 0, 0, WAVE);
                    }
                }

                if (tick % 5 == 0) marks(player);
                if (tick % 30 == 0 && tick > 0) world.playSound(feet, Sound.ENTITY_WARDEN_TENDRIL_CLICKS, 0.6f, 0.9f);

                tick++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void marks(Player player) {
        Map<UUID, Double> heard = config.q_Heard.get(player.getUniqueId());
        if (heard == null) return;
        for (Map.Entry<UUID, Double> entry : heard.entrySet()) {
            double fill = entry.getValue() / config.q_Threshold;
            if (fill <= 0) continue;
            Entity entity = Bukkit.getEntity(entry.getKey());
            if (!(entity instanceof LivingEntity target) || !target.isValid() || target.getWorld() != player.getWorld()) continue;

            Location head = target.getLocation().add(0, target.getHeight() + 0.35, 0);
            int points = 10;
            int lit = (int) Math.ceil(points * Math.min(1.0, fill));
            for (int i = 0; i < lit; i++) {
                double theta = Math.PI * 2 * i / points - Math.PI / 2;
                target.getWorld().spawnParticle(Particle.DUST_COLOR_TRANSITION, head.clone().add(Math.cos(theta) * 0.35, 0, Math.sin(theta) * 0.35), 1, 0, 0, 0, 0, MARK);
            }
        }
    }
}