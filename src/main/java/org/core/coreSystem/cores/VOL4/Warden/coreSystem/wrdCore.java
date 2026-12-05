package org.core.coreSystem.cores.VOL4.Warden.coreSystem;

import io.papermc.paper.event.player.PlayerArmSwingEvent;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDispenseArmorEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.Event;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.core.cool.Cool;
import org.core.coreSystem.absCoreSystem.ConfigWrapper;
import org.core.coreSystem.absCoreSystem.SkillBase;
import org.core.coreSystem.absCoreSystem.absCore;
import org.core.coreSystem.cores.VOL4.Warden.Passive.basicAttack;
import org.core.coreSystem.cores.VOL4.Warden.Passive.ironMask;
import org.core.coreSystem.cores.VOL4.Warden.Passive.signalSense;
import org.core.coreSystem.cores.VOL4.Warden.Skill.F;
import org.core.coreSystem.cores.VOL4.Warden.Skill.Q;
import org.core.coreSystem.cores.VOL4.Warden.Skill.R;
import org.core.effect.crowdControl.Stun;
import org.core.effect.effectPlugin.swingEchoGuard;
import org.core.main.Core;
import org.core.main.coreConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class wrdCore extends absCore {
    private final Core plugin;
    private final Warden config;

    private final ironMask mask;
    private final signalSense signal;
    private final basicAttack attack;
    private final Map<UUID, Integer> lastUseTick = new HashMap<>();

    private final R Rskill;
    private final Q Qskill;
    private final F Fskill;

    public wrdCore(Core plugin, coreConfig tag, Warden config, Cool cool) {
        super(tag, cool);

        this.plugin = plugin;
        this.config = config;

        this.mask = new ironMask(config, plugin);
        this.signal = new signalSense(config);
        this.attack = new basicAttack(config, plugin, signal, mask);

        this.Rskill = new R(config, plugin, attack, mask);
        this.Qskill = new Q(config, plugin, signal);
        this.Fskill = new F(config, plugin, mask);

        absCore.skillCastListener = signal::skill;

        new BukkitRunnable() {
            @Override
            public void run() {
                tick();
            }
        }.runTaskTimer(plugin, 1L, 1L);

        plugin.getLogger().info("Warden downloaded...");
    }

    private void tick() {
        int now = Bukkit.getCurrentTick();

        if (now % 20 == 0) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (contains(player)) config.managed.add(player.getUniqueId());
            }
            signal.sweep(now);
        }

        for (UUID uuid : new ArrayList<>(config.managed)) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                config.managed.remove(uuid);
                BossBar bar = config.rage_Bar.remove(uuid);
                if (bar != null) bar.removeAll();
                continue;
            }
            if (!contains(player)) {
                mask.release(player);
                config.variableReset(player);
                config.managed.remove(uuid);
                continue;
            }
            if (player.isDead()) continue;

            mask.tick(player, now);
            signal.tick(player, now);
            mask.bar(player, now);
            mask.haste(player, mask.speed(player) + signal.speed(player));
            player.sendExperienceChange((float) Math.min(1.0, signal.value(player) / config.signal_Max), player.getLevel());
        }
    }

    @Override
    public void manualReset(Player player) {
        super.manualReset(player);
        mask.equip(player);
        config.managed.add(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onVanillaAttack(PrePlayerAttackEntityEvent event) {
        Player player = event.getPlayer();
        if (!contains(player) || !hasProperItems(player)) return;

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onUseInput(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!contains(player)) return;

        lastUseTick.put(player.getUniqueId(), Bukkit.getCurrentTick());
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onAttackSwing(PlayerArmSwingEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        if (!contains(player) || !hasProperItems(player) || Stun.isStunned(player)) return;
        if (swingEchoGuard.isEchoPending(player)) return;

        Integer used = lastUseTick.get(player.getUniqueId());
        if (used != null && Bukkit.getCurrentTick() - used <= 1) return;

        if (cool.isReloading(player, "L")) return;

        if (config.basic_Descend.contains(player.getUniqueId()) && Fskill.isEmpowered(player)) {
            LivingEntity target = attack.aim(player);
            if (target != null) {
                cool.setCooldown(player, Fskill.seize(player, target), "L");
                return;
            }
        }

        cool.setCooldown(player, attack.cooldown(player), "L");
        attack.attack(player);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void maskGuard(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !contains(player)) return;

        int now = Bukkit.getCurrentTick();
        double taken = event.getDamage() * Math.max(0.0, 1.0 + mask.taken(player, now));
        event.setDamage(taken);
        mask.hurt(player, taken, now);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void passiveDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamageSource().getCausingEntity() instanceof Player player) || !contains(player)) return;
        if (event.getEntity() == player || !(event.getEntity() instanceof LivingEntity)) return;

        event.setDamage(event.getDamage() * (1.0 + mask.power(player) + signal.power(player)));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void signalHit(EntityDamageByEntityEvent event) {
        Entity victim = event.getEntity();
        Entity causer = event.getDamageSource().getCausingEntity();

        if (causer instanceof Player player && contains(player) && victim != player
                && victim instanceof LivingEntity target && event.getFinalDamage() > 0) {
            signal.slow(player, target, Bukkit.getCurrentTick());
        }

        signal.hit(victim, causer);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void signalLaunch(ProjectileLaunchEvent event) {
        signal.projectile(event.getEntity(), event.getEntity().getShooter());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void maskClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (mask.isMask(event.getCurrentItem()) || mask.isMask(event.getCursor())) {
            event.setCancelled(true);
            return;
        }
        if (!contains(player)) return;

        boolean helmet = event.getClickedInventory() instanceof PlayerInventory && event.getSlot() == 39;
        boolean equip = event.isShiftClick() && isHeadwear(event.getCurrentItem());
        if (helmet || equip) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void maskDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        boolean masked = mask.isMask(event.getOldCursor());
        for (int raw : event.getRawSlots()) {
            if (masked) break;
            masked = contains(player) && event.getView().getInventory(raw) instanceof PlayerInventory
                    && event.getView().convertSlot(raw) == 39;
        }
        if (masked) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void maskDrop(PlayerDropItemEvent event) {
        if (mask.isMask(event.getItemDrop().getItemStack())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void maskWear(PlayerInteractEvent event) {
        if (!contains(event.getPlayer()) || !isHeadwear(event.getItem())) return;
        event.setUseItemInHand(Event.Result.DENY);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void maskDispense(BlockDispenseArmorEvent event) {
        if (event.getTargetEntity() instanceof Player player && contains(player)) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void maskDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(mask::isMask);
        if (contains(event.getEntity())) mask.strip(event.getEntity());
    }

    private boolean isHeadwear(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        return item.getType().getEquipmentSlot() == EquipmentSlot.HEAD;
    }

    @Override
    protected boolean contains(Player player) {
        return tag.Warden.contains(player);
    }

    @Override
    protected boolean isCustomAttackUser(Player player) {
        return false;
    }

    @Override
    protected void LSkill(PlayerInteractEvent event, Player player) {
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
        return main.getType() == Warden.WEAPON && off.getType() == Material.AIR;
    }

    @Override
    protected boolean isItemRequired(Player player) {
        return hasProperItems(player);
    }

    @Override
    protected boolean isDropRequired(Player player, ItemStack droppedItem) {
        return droppedItem.getType() == Warden.WEAPON && player.getInventory().getItemInOffHand().getType() == Material.AIR;
    }

    @Override
    protected boolean isRCondition(Player player) {
        return true;
    }

    @Override
    protected boolean isQCondition(Player player) {
        return true;
    }

    @Override
    protected boolean isFCondition(Player player) {
        return true;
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
                return 0;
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