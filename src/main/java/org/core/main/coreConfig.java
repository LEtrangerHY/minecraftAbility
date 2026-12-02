package org.core.main;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.core.cool.Cool;
import org.core.effect.effectPlugin.swingEchoGuard;
import org.core.coreSystem.absCoreSystem.absCore;
import org.core.playerSettings.persistentPlayerSet;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class coreConfig {

    private final JavaPlugin plugin;
    private final Cool cool;

    private final Map<String, absCore> coreRegistry = new HashMap<>();

    public Set<Player> PLAYER;
    public Set<Player> Nightel;
    public Set<Player> Benzene;
    public Set<Player> Bamboo;
    public Set<Player> Carpenter;
    public Set<Player> Dagger;
    public Set<Player> Pyro;
    public Set<Player> Glacier;
    public Set<Player> Knight;
    public Set<Player> Luster;
    public Set<Player> Blaze;
    public Set<Player> Commander;
    public Set<Player> Harvester;
    public Set<Player> Blossom;
    public Set<Player> Blue;
    public Set<Player> Swordsman;
    public Set<Player> Saboteur;
    public Set<Player> Burst;
    public Set<Player> Lavender;
    public Set<Player> Rose;
    public Set<Player> Residue;
    public Set<Player> Darmes;
    public Set<Player> Charlotte;
    public Set<Player> Adam;
    public Set<Player> Undead;
    public Set<Player> Cheshire;
    public Set<Player> Jester;
    public Set<Player> Stroke;
    public Set<Player> Scout;
    public Set<Player> Apocalypse;
    public Set<Player> Warden;

    public coreConfig(JavaPlugin plugin, Cool cool) {
        this.plugin = plugin;
        this.cool = cool;

        this.PLAYER = new persistentPlayerSet(plugin, "setting_player");
        this.Nightel = new persistentPlayerSet(plugin, "setting_nightel");
        this.Benzene = new persistentPlayerSet(plugin, "setting_benzene");
        this.Bamboo = new persistentPlayerSet(plugin, "setting_bamboo");
        this.Carpenter = new persistentPlayerSet(plugin, "setting_carpenter");
        this.Dagger = new persistentPlayerSet(plugin, "setting_dagger");
        this.Pyro = new persistentPlayerSet(plugin, "setting_pyro");
        this.Glacier = new persistentPlayerSet(plugin, "setting_glacier");
        this.Knight = new persistentPlayerSet(plugin, "setting_knight");
        this.Luster = new persistentPlayerSet(plugin, "setting_luster");
        this.Blaze = new persistentPlayerSet(plugin, "setting_blaze");
        this.Commander = new persistentPlayerSet(plugin, "setting_commander");
        this.Harvester = new persistentPlayerSet(plugin, "setting_harvester");
        this.Blossom = new persistentPlayerSet(plugin, "setting_blossom");
        this.Blue = new persistentPlayerSet(plugin, "setting_blue");
        this.Swordsman = new persistentPlayerSet(plugin, "setting_swordsman");
        this.Saboteur = new persistentPlayerSet(plugin, "setting_saboteur");
        this.Burst = new persistentPlayerSet(plugin, "setting_burst");
        this.Lavender = new persistentPlayerSet(plugin, "setting_lavender");
        this.Rose = new persistentPlayerSet(plugin, "setting_rose");
        this.Residue = new persistentPlayerSet(plugin, "setting_residue");
        this.Darmes = new persistentPlayerSet(plugin, "setting_darmes");
        this.Charlotte = new persistentPlayerSet(plugin, "setting_charlotte");
        this.Adam = new persistentPlayerSet(plugin, "setting_adam");
        this.Undead = new persistentPlayerSet(plugin, "setting_undead");
        this.Cheshire = new persistentPlayerSet(plugin, "setting_cheshire");
        this.Jester = new persistentPlayerSet(plugin, "setting_jester");
        this.Stroke = new persistentPlayerSet(plugin, "setting_stroke");
        this.Scout = new persistentPlayerSet(plugin, "setting_scout");
        this.Apocalypse = new persistentPlayerSet(plugin, "setting_apocalypse");
        this.Warden = new persistentPlayerSet(plugin, "setting_warden");
    }

    public void registerCore(String name, absCore core) {
        coreRegistry.put(name.toLowerCase(), core);
    }

    public String getPlayerCore(Player player) {
        if (PLAYER.contains(player)) return "PLAYER";
        if (Nightel.contains(player)) return "NIGHTEL";
        if (Benzene.contains(player)) return "BENZENE";
        if (Bamboo.contains(player)) return "BAMBOO";
        if (Carpenter.contains(player)) return "CARPENTER";
        if (Dagger.contains(player)) return "DAGGER";
        if (Pyro.contains(player)) return "PYRO";
        if (Glacier.contains(player)) return "GLACIER";
        if (Knight.contains(player)) return "KNIGHT";
        if (Luster.contains(player)) return "LUSTER";
        if (Blaze.contains(player)) return "BLAZE";
        if (Commander.contains(player)) return "COMMANDER";
        if (Harvester.contains(player)) return "HARVESTER";
        if (Blossom.contains(player)) return "BLOSSOM";
        if (Blue.contains(player)) return "BLUE";
        if (Swordsman.contains(player)) return "SWORDSMAN";
        if (Saboteur.contains(player)) return "SABOTEUR";
        if (Burst.contains(player)) return "BURST";
        if (Lavender.contains(player)) return "LAVENDER";
        if (Rose.contains(player)) return "ROSE";
        if (Residue.contains(player)) return "RESIDUE";
        if (Darmes.contains(player)) return "DARMES";
        if (Charlotte.contains(player)) return "CHARLOTTE";
        if (Adam.contains(player)) return "ADAM";
        if (Undead.contains(player)) return "UNDEAD";
        if (Cheshire.contains(player)) return "CHESHIRE";
        if (Jester.contains(player)) return "JESTER";
        if (Stroke.contains(player)) return "STROKE";
        if (Scout.contains(player)) return "SCOUT";
        if (Apocalypse.contains(player)) return "APOCALYPSE";
        if (Warden.contains(player)) return "WARDEN";
        return "NONE";
    }

    public void clearPlayerCore(Player player){
        swingEchoGuard.reset(player);
        player.setWalkSpeed(0.2f);
        player.getAttribute(Attribute.ATTACK_SPEED).setBaseValue(4.0);
        player.setInvisible(false);
        player.setInvulnerable(false);

        cool.setCooldown(player, 10000L, "R");
        cool.setCooldown(player, 10000L, "Q");
        cool.setCooldown(player, 10000L, "F");

        cool.resumeCooldown(player, "R");
        cool.updateCooldown(player, "R", 10000L);
        cool.resumeCooldown(player, "Q");
        cool.updateCooldown(player, "Q", 10000L);
        cool.resumeCooldown(player, "F");
        cool.updateCooldown(player, "F", 10000L);

        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_player"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_nightel"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_benzene"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_bamboo"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_carpenter"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_dagger"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_pyro"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_glacier"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_knight"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_luster"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_blaze"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_commander"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_harvester"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_blossom"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_blue"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_swordsman"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_saboteur"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_burst"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_lavender"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_rose"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_residue"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_darmes"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_charlotte"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_adam"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_undead"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_cheshire"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_jester"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_stroke"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_scout"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_apocalypse"), PersistentDataType.BYTE, (byte) 0);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "setting_warden"), PersistentDataType.BYTE, (byte) 0);
    }

    public void clearCooldowns(Player player) {
        cool.clearAll(player);
    }

    public void setSetting(Player player, String setting, boolean value) {
        NamespacedKey key = getSettingKey(setting);
        if (key == null) return;

        PersistentDataContainer container = player.getPersistentDataContainer();
        container.set(key, PersistentDataType.BYTE, value ? (byte) 1 : (byte) 0);

        if (value) {
            absCore core = coreRegistry.get(setting.toLowerCase());
            if (core != null) {
                core.manualReset(player);
            }
        }

        ItemStack dataLoreBook = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = dataLoreBook.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("DataMenu")
                    .color(NamedTextColor.LIGHT_PURPLE)
                    .decoration(TextDecoration.ITALIC, false));
            dataLoreBook.setItemMeta(meta);
        }
        player.getInventory().addItem(dataLoreBook);
    }

    private NamespacedKey getSettingKey(String setting) {
        return switch (setting.toLowerCase()) {
            case "player" -> new NamespacedKey(plugin, "setting_player");
            case "nightel" -> new NamespacedKey(plugin, "setting_nightel");
            case "benzene" -> new NamespacedKey(plugin, "setting_benzene");
            case "bamboo" -> new NamespacedKey(plugin, "setting_bamboo");
            case "carpenter" -> new NamespacedKey(plugin, "setting_carpenter");
            case "dagger" -> new NamespacedKey(plugin, "setting_dagger");
            case "pyro" -> new NamespacedKey(plugin, "setting_pyro");
            case "glacier" -> new NamespacedKey(plugin, "setting_glacier");
            case "knight" -> new NamespacedKey(plugin, "setting_knight");
            case "luster" -> new NamespacedKey(plugin, "setting_luster");
            case "blaze" -> new NamespacedKey(plugin, "setting_blaze");
            case "commander" -> new NamespacedKey(plugin, "setting_commander");
            case "harvester" -> new NamespacedKey(plugin, "setting_harvester");
            case "blossom" -> new NamespacedKey(plugin, "setting_blossom");
            case "blue" -> new NamespacedKey(plugin, "setting_blue");
            case "swordsman" -> new NamespacedKey(plugin, "setting_swordsman");
            case "saboteur" -> new NamespacedKey(plugin, "setting_saboteur");
            case "burst" -> new NamespacedKey(plugin, "setting_burst");
            case "lavender" -> new NamespacedKey(plugin, "setting_lavender");
            case "rose" -> new NamespacedKey(plugin, "setting_rose");
            case "residue" -> new NamespacedKey(plugin, "setting_residue");
            case "darmes" -> new NamespacedKey(plugin, "setting_darmes");
            case "charlotte" -> new NamespacedKey(plugin, "setting_charlotte");
            case "adam" -> new NamespacedKey(plugin, "setting_adam");
            case "undead" -> new NamespacedKey(plugin, "setting_undead");
            case "cheshire" -> new NamespacedKey(plugin, "setting_cheshire");
            case "jester" -> new NamespacedKey(plugin, "setting_jester");
            case "stroke" -> new NamespacedKey(plugin, "setting_stroke");
            case "scout" -> new NamespacedKey(plugin, "setting_scout");
            case "apocalypse" -> new NamespacedKey(plugin, "setting_apocalypse");
            case "warden" -> new NamespacedKey(plugin, "setting_warden");
            default -> null;
        };
    }
}