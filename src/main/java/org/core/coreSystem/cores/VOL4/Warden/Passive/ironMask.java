package org.core.coreSystem.cores.VOL4.Warden.Passive;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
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

    public ironMask(Warden config, JavaPlugin plugin) {
        this.config = config;
        this.maskKey = new NamespacedKey(plugin, "warden_mask");
        this.guardKey = new NamespacedKey(plugin, "warden_guard");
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

    private double recovery(Player player, int now) {
        Integer start = config.recover_Start.get(player.getUniqueId());
        if (start == null) return 1.0;
        return Math.min(1.0, (now - start) / (double) config.recover_Ticks);
    }

    public double guard(Player player, int now) {
        if (phase(player) != MASKED) return config.broken_Guard;
        double masked = config.mask_Guard_Max + (config.mask_Guard_Min - config.mask_Guard_Max) * fill(player);
        return config.broken_Guard + (masked - config.broken_Guard) * recovery(player, now);
    }

    public double power(Player player) {
        if (phase(player) == BERSERK) return config.berserk_Multiplier;
        if (phase(player) == BARE) return 1.0;
        return 1.0 + config.rage_Damage_Max * fill(player);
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
        config.recover_Start.remove(uuid);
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
            if (elapsed >= config.bare_Ticks) {
                config.phase.put(uuid, MASKED);
                config.phase_Start.put(uuid, now);
                config.recover_Start.put(uuid, now);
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
            if (recovery(player, now) >= 1.0) config.recover_Start.remove(uuid);
        }

        if (now % 10 == 0) {
            enforce(player);
            knockback(player, now);
        }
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

        double amount = phase(player) == MASKED ? config.mask_Knockback * recovery(player, now) : 0;
        if (amount <= 0) return;
        resistance.addTransientModifier(new AttributeModifier(guardKey, amount, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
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

    public void release(Player player) {
        strip(player);
        AttributeInstance resistance = player.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (resistance != null && resistance.getModifier(guardKey) != null) resistance.removeModifier(guardKey);
        player.sendExperienceChange(player.getExp(), player.getLevel());
    }
}