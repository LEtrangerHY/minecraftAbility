package org.core.coreSystem.cores.VOL1.Pyro.coreSystem;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SmallFireball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.core.cool.Cool;
import org.core.main.Core;
import org.core.effect.debuff.Burn;
import org.core.effect.damageSystem.ForceDamage;
import org.core.main.coreConfig;
import org.core.coreSystem.absCoreSystem.ConfigWrapper;
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.absCoreSystem.absCore;
import org.core.coreSystem.cores.VOL1.Pyro.Passive.Causalgia;
import org.core.coreSystem.cores.VOL1.Pyro.Skill.F;
import org.core.coreSystem.cores.VOL1.Pyro.Skill.Q;
import org.core.coreSystem.cores.VOL1.Pyro.Skill.R;

public class pyroCore extends absCore {
    private final Core plugin;
    private final Pyro config;

    public final Causalgia causalgia;

    private final R Rskill;
    private final Q Qskill;
    private final F Fskill;

    public pyroCore(Core plugin, coreConfig tag, Pyro config, Cool cool) {
        super(tag, cool);

        this.plugin = plugin;
        this.config = config;

        this.causalgia = new Causalgia(tag, config, plugin, cool);

        this.Rskill = new R(config, plugin, cool);
        this.Qskill = new Q(config, plugin, cool);
        this.Fskill = new F(config, plugin, cool);

        plugin.getLogger().info("Pyro downloaded...");
    }

    public void Burst(Player player, Location burstLoction, double burnChance){
        World world = player.getWorld();

        world.playSound(burstLoction, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 1, 1);
        world.spawnParticle(Particle.FLAME, burstLoction, 28, 0, 0, 0, 0.7);
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, burstLoction, 14, 0, 0, 0, 0.7);

        DamageSource source = DamageSource.builder(DamageType.MAGIC)
                .withCausingEntity(player)
                .withDirectEntity(player)
                .build();

        for (Entity entity : world.getNearbyEntities(burstLoction, 3, 3, 3)) {
            if (entity instanceof LivingEntity target && entity != player) {

                if (Math.random() < burnChance) {
                    Burn burn = new Burn(target, 7000L);
                    burn.applyEffect(player);
                }

                ForceDamage forceDamage = new ForceDamage(target, 2.0, source, false);
                forceDamage.applyEffect(player);

                Vector direction = entity.getLocation().toVector().subtract(burstLoction.toVector()).normalize().multiply(0.5);
                direction.setY(0.5);
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if(tag.Pyro.contains(player)) {
            if (event.getCause() == EntityDamageEvent.DamageCause.FIRE ||
                    event.getCause() == EntityDamageEvent.DamageCause.FIRE_TICK ||
                    event.getCause() == EntityDamageEvent.DamageCause.LAVA) {

                event.setCancelled(true);
                player.setFireTicks(0);
                return;
            }

            if (event.getCause() == EntityDamageEvent.DamageCause.FALL &&
                    player.getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, "noFallDamage"), PersistentDataType.BOOLEAN, false)) {
                event.setCancelled(true);
                player.getPersistentDataContainer().remove(new NamespacedKey(plugin, "noFallDamage"));
            }
        }
    }

    @EventHandler
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();

        if(tag.Pyro.contains(player)) {
            if (player.getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, "noFallDamage"), PersistentDataType.BOOLEAN, false)) {
                player.getPersistentDataContainer().remove(new NamespacedKey(plugin, "noFallDamage"));
            }
        }
    }

    @Override
    protected boolean contains(Player player) {
        return tag.Pyro.contains(player);
    }

    @Override
    protected boolean isCustomAttackUser(Player player) {
        return true;
    }

    @Override
    protected void onLSkillCooldown(PlayerInteractEvent event, Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_FLINTANDSTEEL_USE, 1, 1);
    }

    @Override
    protected void LSkill(PlayerInteractEvent event, Player player) {
        event.setCancelled(true);

        World world = player.getWorld();
        Vector direction = player.getLocation().getDirection().normalize().multiply(1.3);

        AttributeInstance attackSpeed = player.getAttribute(Attribute.ATTACK_SPEED);
        if (attackSpeed != null) attackSpeed.setBaseValue(1 / 1.4);

        world.playSound(player.getLocation(), Sound.ITEM_FIRECHARGE_USE, 1, 1);

        if (config.q_Empower.getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis()) {
            world.playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1, 1);
            for (double angle : new double[]{-config.q_Spread, 0, config.q_Spread}) {
                shootFireball(player, direction.clone().rotateAroundY(Math.toRadians(angle)));
            }
        } else {
            launch(player, direction);
        }
    }

    private void shootFireball(Player player, Vector direction) {
        Vector dir = direction.clone().normalize();
        Location spawn = player.getEyeLocation().add(dir.clone().multiply(0.8));

        SmallFireball ball = player.getWorld().spawn(spawn, SmallFireball.class, fireball -> {
            fireball.setShooter(player);
            fireball.setIsIncendiary(false);
            fireball.setYield(0);
            fireball.setVelocity(dir.clone().multiply(config.q_Ball_Speed));
            fireball.setAcceleration(dir.clone().multiply(config.q_Ball_Speed * 0.05));
            fireball.getPersistentDataContainer().set(new NamespacedKey(plugin, "pyro_wildfire"), PersistentDataType.BYTE, (byte) 1);
        });

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (ball.isValid()) {
                ball.getWorld().spawnParticle(Particle.SMOKE, ball.getLocation(), 6, 0.1, 0.1, 0.1, 0.02);
                ball.remove();
            }
        }, config.q_Ball_Life);
    }

    @EventHandler
    public void onWildfireHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof SmallFireball ball)) return;
        if (!ball.getPersistentDataContainer().has(new NamespacedKey(plugin, "pyro_wildfire"))) return;
        if (!(ball.getShooter() instanceof Player player)) return;

        event.setCancelled(true);

        Entity hit = event.getHitEntity();
        if (player.equals(hit)) return;

        Location burstLocation = ball.getLocation();

        if (hit instanceof LivingEntity target) {
            DamageSource source = DamageSource.builder(DamageType.MAGIC)
                    .withCausingEntity(player)
                    .withDirectEntity(player)
                    .build();
            new ForceDamage(target, 5.0, source, false).applyEffect(player);
        }

        Burst(player, burstLocation, config.q_Burn_Chance);
        ball.remove();
    }

    private void launch(Player player, Vector direction) {
        World world = player.getWorld();
        Location playerLocation = player.getLocation();

        DamageSource source = DamageSource.builder(DamageType.MAGIC)
                .withCausingEntity(player)
                .withDirectEntity(player)
                .build();

        new BukkitRunnable() {
            int ticks = 0;
            boolean hit = false;

            Vector axis = direction.clone().normalize();
            Vector p1 = new Vector(-axis.getZ(), 0, axis.getX());
            Location lastLocation = playerLocation.clone().add(0, 1.4, 0).add(direction.clone().multiply(0.5));
            Particle.DustOptions fireDust = new Particle.DustOptions(Color.fromRGB(255, 100, 0), 0.8f);

            @Override
            public void run() {
                if (p1.lengthSquared() < 0.001) {
                    p1 = new Vector(1, 0, 0);
                } else {
                    p1.normalize();
                }

                if (ticks >= 17 || hit) {
                    this.cancel();
                    return;
                }

                Location currentLocation = playerLocation.clone()
                        .add(0, 1.4, 0)
                        .add(direction.clone().multiply(ticks * 1.5));

                double distance = lastLocation.distance(currentLocation);
                if (distance > 0) {
                    Vector linkDir = currentLocation.toVector().subtract(lastLocation.toVector()).normalize();

                    for (double d = 0; d <= distance; d += 0.3) {
                        Location point = lastLocation.clone().add(linkDir.clone().multiply(d));

                        double currentAngle = (ticks + (d / distance)) * 1.2;

                        Vector off1 = p1.clone().multiply(0.35).rotateAroundAxis(axis, currentAngle);
                        Vector off2 = p1.clone().multiply(0.35).rotateAroundAxis(axis, currentAngle + Math.PI);

                        world.spawnParticle(Particle.FLAME, point, 1, 0.05, 0.05, 0.05, 0);

                        world.spawnParticle(Particle.SOUL_FIRE_FLAME, point.clone().add(off1), 1, 0, 0, 0, 0);
                        world.spawnParticle(Particle.FLAME, point.clone().add(off2), 1, 0, 0, 0, 0);
                        world.spawnParticle(Particle.DUST, point.clone().add(off1), 1, 0, 0, 0, 0, fireDust);
                    }
                }

                lastLocation = currentLocation;

                Block block = currentLocation.getBlock();

                if (block.isBurnable() || block.getType() == Material.ICE || block.getType() == Material.SNOW || block.getType() == Material.BLUE_ICE || block.getType() == Material.FROSTED_ICE || block.getType() == Material.PACKED_ICE || block.getType() == Material.POWDER_SNOW || block.getType() == Material.SNOW_BLOCK) {
                    if(block.getType() == Material.BLUE_ICE) {
                        if(Math.random() < 0.06) {
                            block.setType(Material.FIRE);
                        }
                    } else {
                        block.setType(Material.FIRE);
                    }
                    if(Math.random() < 0.2) {
                        block.getWorld().playSound(block.getLocation(), Sound.ENTITY_GENERIC_BURN, 1, 1);
                    }
                }

                if(!block.isPassable()){
                    Burst(player, currentLocation, 0.3);
                    hit = true;
                }

                if (!hit) {
                    for (Entity entity : world.getNearbyEntities(currentLocation, 0.7, 0.7, 0.7)) {
                        if (entity instanceof LivingEntity target && entity != player) {

                            ForceDamage forceDamage = new ForceDamage(target, 5.0, source, false);
                            forceDamage.applyEffect(player);
                            Burst(player, currentLocation, 0.3);
                            hit = true;
                            break;
                        }
                    }
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    @Override
    protected SkillBase getRSkill() {
        return Rskill;
    }

    @Override
    protected SkillBase getQSkill() {
        return Qskill;
    }

    @Override
    protected SkillBase getFSkill() {
        return Fskill;
    }

    private boolean hasProperItems(Player player) {
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();
        return main.getType() == Material.BLAZE_ROD && off.getType() == Material.BLAZE_POWDER;
    }

    private boolean canUseRSkill(Player player) { return true; }

    private boolean canUseQSkill(Player player) { return true; }

    private boolean canUseFSkill(Player player) { return true; }

    @Override
    protected boolean isItemRequired(Player player) {
        if (hasProperItems(player)) {
            return true;
        } else {
            AttributeInstance attackSpeed = player.getAttribute(Attribute.ATTACK_SPEED);
            if (attackSpeed != null) attackSpeed.setBaseValue(4.0);
            return false;
        }
    }

    @Override
    protected boolean isDropRequired(Player player, ItemStack droppedItem){
        ItemStack off = player.getInventory().getItemInOffHand();
        return droppedItem.getType() == Material.BLAZE_ROD &&
                off.getType() == Material.BLAZE_POWDER;
    }

    @Override
    protected boolean isRCondition(Player player) {
        return canUseRSkill(player);
    }

    @Override
    protected boolean isQCondition(Player player) {
        return canUseQSkill(player);
    }

    @Override
    protected boolean isFCondition(Player player) {
        return canUseFSkill(player);
    }

    @Override
    protected ConfigWrapper getConfigWrapper() {
        return new ConfigWrapper() {
            @Override
            public void variableReset(Player player) {
                config.variableReset(player);
            }

            @Override
            public void cooldownReset(Player player) {
                cool.setCooldown(player, config.frozenCool, "R");
                cool.setCooldown(player, config.frozenCool, "Q");
                cool.setCooldown(player, config.frozenCool, "F");

                cool.updateCooldown(player, "R", config.frozenCool);
                cool.updateCooldown(player, "Q", config.frozenCool);
                cool.updateCooldown(player, "F", config.frozenCool);
            }

            @Override
            public long getLcooldown(Player player) {
                return 1400L;
            }

            @Override
            public long getRcooldown(Player player) {
                return config.R_COOLDOWN.getOrDefault(player.getUniqueId(), config.r_Skill_Cool);
            }

            @Override
            public long getQcooldown(Player player) {
                return config.Q_COOLDOWN.getOrDefault(player.getUniqueId(), config.q_Skill_Cool);
            }

            @Override
            public long getFcooldown(Player player) {
                return config.F_COOLDOWN.getOrDefault(player.getUniqueId(), config.f_Skill_Cool);
            }
        };
    }
}