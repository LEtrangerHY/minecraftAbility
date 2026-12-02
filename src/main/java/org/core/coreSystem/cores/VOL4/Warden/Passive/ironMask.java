package org.core.coreSystem.cores.VOL4.Warden.Passive;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.Warden;

import java.util.UUID;

public class ironMask {

    public static final int MASKED = 0;
    public static final int BERSERK = 1;
    public static final int BARE = 2;

    private static final Particle.DustOptions RAGE = new Particle.DustOptions(Color.fromRGB(150, 12, 18), 1.0f);
    private static final Particle.DustOptions ASH = new Particle.DustOptions(Color.fromRGB(40, 40, 44), 1.1f);

    private final Warden config;
    private final NamespacedKey maskKey;
    private final NamespacedKey guardKey;
    private final NamespacedKey speedKey;

    public ironMask(Warden config, JavaPlugin plugin) {
        this.config = config;
        this.maskKey = new NamespacedKey(plugin, "warden_mask");
        this.guardKey = new NamespacedKey(plugin, "warden_guard");
        this.speedKey = new NamespacedKey(plugin, "warden_speed");
    }

    public ItemStack create() {
        ItemStack mask = ItemStack.of(Warden.MASK);
        mask.setData(DataComponentTypes.ITEM_NAME, Component.text("철면피").color(NamedTextColor.DARK_GRAY));
        mask.setData(DataComponentTypes.LORE, ItemLore.lore()
                .addLine(Component.text("귀속됨.").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .build());
        mask.setData(DataComponentTypes.EQUIPPABLE, Equippable.equippable(EquipmentSlot.HEAD)
                .cameraOverlay(Key.key("minecraft", "misc/pumpkinblur"))
                .swappable(false)
                .dispensable(false)
                .build());
        mask.editPersistentDataContainer(data -> data.set(maskKey, PersistentDataType.BOOLEAN, true));
        return mask;
    }

    public boolean isMask(ItemStack item) {
        return item != null && item.getType() == Warden.MASK
                && item.getPersistentDataContainer().has(maskKey, PersistentDataType.BOOLEAN);
    }

    public void equip(Player player) {
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (isMask(inventory.getItem(i))) inventory.setItem(i, null);
        }
        if (isMask(inventory.getItemInOffHand())) inventory.setItemInOffHand(null);
        if (isMask(player.getItemOnCursor())) player.setItemOnCursor(null);
        inventory.setHelmet(create());
    }

    public void strip(Player player) {
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getSize(); i++) {
            if (isMask(inventory.getItem(i))) inventory.setItem(i, null);
        }
        if (isMask(player.getItemOnCursor())) player.setItemOnCursor(null);
    }

    public int phase(Player player) {
        return config.phase.getOrDefault(player.getUniqueId(), MASKED);
    }

    private double threshold(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        return (maxHealth != null ? maxHealth.getValue() : 20.0) * config.rage_Threshold;
    }

    private double fill(Player player) {
        return Math.min(1.0, config.rage.getOrDefault(player.getUniqueId(), 0.0) / threshold(player));
    }

    public double taken(Player player, int now) {
        return switch (phase(player)) {
            case BERSERK -> config.broken_Taken;
            case BARE -> {
                int elapsed = now - config.phase_Start.getOrDefault(player.getUniqueId(), now);
                yield config.broken_Taken * Math.max(0.0, 1.0 - elapsed / (double) config.bare_Ticks);
            }
            default -> -config.mask_Guard;
        };
    }

    public double power(Player player) {
        return switch (phase(player)) {
            case BERSERK -> config.berserk_Power;
            case BARE -> 0.0;
            default -> config.rage_Damage_Max * fill(player);
        };
    }

    public double speed(Player player) {
        return phase(player) == BERSERK ? config.berserk_Speed : 0.0;
    }

    public void hurt(Player player, double raw, int now) {
        if (phase(player) != MASKED || raw <= 0) return;
        UUID uuid = player.getUniqueId();
        config.rage.merge(uuid, raw, Double::sum);
        config.rage_Hurt.put(uuid, now);
        if (config.rage.get(uuid) >= threshold(player)) shatter(player, now);
    }

    private void shatter(Player player, int now) {
        UUID uuid = player.getUniqueId();
        config.rage.put(uuid, 0.0);
        config.phase.put(uuid, BERSERK);
        config.phase_Start.put(uuid, now);
        strip(player);

        World world = player.getWorld();
        Location head = player.getEyeLocation();
        world.spawnParticle(Particle.ITEM, head, 24, 0.25, 0.25, 0.25, 0.12, ItemStack.of(Warden.MASK));
        world.spawnParticle(Particle.DUST, head, 30, 0.4, 0.4, 0.4, 0, RAGE);
        world.spawnParticle(Particle.LARGE_SMOKE, head, 10, 0.3, 0.3, 0.3, 0.03);
        world.playSound(head, Sound.ITEM_SHIELD_BREAK, 1.0f, 0.6f);
        world.playSound(head, Sound.ENTITY_WITHER_BREAK_BLOCK, 0.6f, 0.8f);
        world.playSound(head, Sound.ENTITY_RAVAGER_ROAR, 1.0f, 0.8f);
    }

    public void tick(Player player, int now) {
        UUID uuid = player.getUniqueId();
        int phase = phase(player);
        int elapsed = now - config.phase_Start.getOrDefault(uuid, now);

        if (phase == BERSERK) {
            if (now % 4 == 0) {
                player.getWorld().spawnParticle(Particle.DUST, player.getLocation().add(0, 1.0, 0), 4, 0.35, 0.5, 0.35, 0, RAGE);
            }
            if (elapsed >= config.berserk_Ticks) {
                config.phase.put(uuid, BARE);
                config.phase_Start.put(uuid, now);
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_BREATH, 1.0f, 0.7f);
            }
        } else if (phase == BARE) {
            mend(player);
            if (elapsed >= config.bare_Ticks) {
                config.phase.put(uuid, MASKED);
                config.phase_Start.put(uuid, now);
                equip(player);
                player.getWorld().spawnParticle(Particle.DUST, player.getEyeLocation(), 12, 0.25, 0.25, 0.25, 0, ASH);
                player.getWorld().playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.0f, 0.7f);
            }
        } else {
            int hurt = config.rage_Hurt.getOrDefault(uuid, now - config.rage_Decay_Delay);
            if (now - hurt >= config.rage_Decay_Delay) {
                double rage = config.rage.getOrDefault(uuid, 0.0) - threshold(player) * config.rage_Decay_Rate / 20.0;
                if (rage > 0) config.rage.put(uuid, rage);
                else config.rage.remove(uuid);
            }
        }

        if (now % 10 == 0) {
            enforce(player);
            knockback(player, now);
        }
    }

    private void mend(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth == null || player.getHealth() <= 0) return;
        double step = threshold(player) * config.bare_Heal / config.bare_Ticks;
        player.setHealth(Math.min(maxHealth.getValue(), player.getHealth() + step));
    }

    private void enforce(Player player) {
        PlayerInventory inventory = player.getInventory();
        ItemStack helmet = inventory.getHelmet();

        if (phase(player) == MASKED) {
            if (!isMask(helmet)) equip(player);
            return;
        }

        if (helmet != null && !helmet.getType().isAir()) {
            inventory.setHelmet(null);
            if (!isMask(helmet)) {
                inventory.addItem(helmet).values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
            }
        }
    }

    private void knockback(Player player, int now) {
        AttributeInstance resistance = player.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (resistance == null) return;
        if (resistance.getModifier(guardKey) != null) resistance.removeModifier(guardKey);

        double amount = phase(player) == MASKED ? config.mask_Knockback : 0;
        if (amount <= 0) return;
        resistance.addTransientModifier(new AttributeModifier(guardKey, amount, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
    }

    public void haste(Player player, double amount) {
        AttributeInstance speed = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speed == null) return;
        AttributeModifier current = speed.getModifier(speedKey);
        if (current != null && Math.abs(current.getAmount() - amount) < 0.005) return;
        if (current != null) speed.removeModifier(speedKey);
        if (amount <= 0.0005) return;
        speed.addTransientModifier(new AttributeModifier(speedKey, amount, AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.ANY));
    }

    public float gauge(Player player, int now) {
        int phase = phase(player);
        if (phase == BERSERK) {
            int elapsed = now - config.phase_Start.getOrDefault(player.getUniqueId(), now);
            return (float) Math.max(0.0, 1.0 - elapsed / (double) config.berserk_Ticks);
        }
        if (phase == BARE) return 0f;
        return (float) fill(player);
    }

    public void bar(Player player, int now) {
        int phase = phase(player);
        int elapsed = now - config.phase_Start.getOrDefault(player.getUniqueId(), now);

        String title;
        BarColor color;
        BarStyle style;
        double progress;
        if (phase == BERSERK) {
            title = "BERSERK";
            color = BarColor.RED;
            style = BarStyle.SOLID;
            progress = gauge(player, now);
        } else if (phase == BARE) {
            title = "Iron Mask - Recovering";
            color = BarColor.WHITE;
            style = BarStyle.SOLID;
            progress = Math.min(1.0, elapsed / (double) config.bare_Ticks);
        } else {
            double fill = fill(player);
            title = fill >= config.rage_Crack ? "Iron Mask - Cracking" : "Iron Mask - Rage";
            color = fill >= config.rage_Crack ? BarColor.PINK : BarColor.PURPLE;
            style = BarStyle.SEGMENTED_10;
            progress = fill;
        }

        BossBar bar = config.rage_Bar.get(player.getUniqueId());
        if (bar == null) {
            bar = Bukkit.createBossBar(title, color, style);
            config.rage_Bar.put(player.getUniqueId(), bar);
        }
        if (!bar.getPlayers().contains(player)) bar.addPlayer(player);
        if (!bar.getTitle().equals(title)) bar.setTitle(title);
        if (bar.getColor() != color) bar.setColor(color);
        if (bar.getStyle() != style) bar.setStyle(style);
        bar.setProgress(Math.max(0.0, Math.min(1.0, progress)));
    }

    public void hideBar(Player player) {
        BossBar bar = config.rage_Bar.remove(player.getUniqueId());
        if (bar != null) bar.removeAll();
    }

    public void release(Player player) {
        strip(player);
        hideBar(player);
        AttributeInstance resistance = player.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (resistance != null && resistance.getModifier(guardKey) != null) resistance.removeModifier(guardKey);
        AttributeInstance speed = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(speedKey) != null) speed.removeModifier(speedKey);
        player.sendExperienceChange(player.getExp(), player.getLevel());
    }
}