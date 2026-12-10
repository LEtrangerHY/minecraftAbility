package org.core.game.PVP.gameManager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.core.game.PVP.gameManager.gameFlow.matchManager;
import org.core.game.PVP.gameManager.gameFlow.matchManager.Match;
import org.core.game.PVP.gameManager.gameFlow.phaseLoader;
import org.core.game.PVP.gameRule.alliesSystem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class scoreManager implements Listener {

    public static final List<Integer> PLACE_SCORE = List.of(90, 60, 40);
    public static final int KILL_SCORE = 20;
    public static final int ASSIST_SCORE = 15;
    public static final int GROWTH_SCORE = 10;
    public static final List<Double> ALLY_PENALTY = List.of(0.0, 0.0, 0.20, 0.35);

    public static final int COPPER = 1;
    public static final int IRON = 2;
    public static final int GOLD = 4;
    public static final int DIAMOND = 8;

    private static final Map<Material, Integer> ITEM_SCORE = new HashMap<>();
    private static final Set<InventoryType> LOOT_INVENTORIES = EnumSet.of(
            InventoryType.CHEST, InventoryType.BARREL, InventoryType.SHULKER_BOX,
            InventoryType.DISPENSER, InventoryType.DROPPER, InventoryType.HOPPER
    );

    static {
        put(COPPER, Material.RAW_COPPER, Material.COPPER_INGOT, Material.AMETHYST_SHARD);
        put(IRON, Material.RAW_IRON, Material.IRON_INGOT, Material.NAME_TAG, Material.SADDLE);
        put(GOLD, Material.RAW_GOLD, Material.GOLD_INGOT, Material.EMERALD, Material.GOLDEN_APPLE,
                Material.NAUTILUS_SHELL, Material.BREEZE_ROD, Material.TRIAL_KEY);
        put(DIAMOND, Material.DIAMOND, Material.ENCHANTED_GOLDEN_APPLE, Material.TOTEM_OF_UNDYING,
                Material.ECHO_SHARD, Material.HEART_OF_THE_SEA, Material.TRIDENT, Material.HEAVY_CORE,
                Material.OMINOUS_TRIAL_KEY);
        put(COPPER * 9, Material.COPPER_BLOCK, Material.RAW_COPPER_BLOCK);
        put(IRON * 9, Material.IRON_BLOCK, Material.RAW_IRON_BLOCK);
        put(GOLD * 9, Material.GOLD_BLOCK, Material.RAW_GOLD_BLOCK);
        put(DIAMOND * 9, Material.DIAMOND_BLOCK);

        Map<String, Integer> tiers = Map.of("COPPER", COPPER, "IRON", IRON, "GOLDEN", GOLD, "DIAMOND", DIAMOND);
        Map<String, Integer> parts = Map.of("SHOVEL", 1, "SWORD", 2, "HOE", 2, "PICKAXE", 3, "AXE", 3,
                "BOOTS", 4, "HELMET", 5, "LEGGINGS", 7, "CHESTPLATE", 8);
        for (Map.Entry<String, Integer> tier : tiers.entrySet()) {
            for (Map.Entry<String, Integer> part : parts.entrySet()) {
                Material material = Material.matchMaterial(tier.getKey() + "_" + part.getKey());
                if (material != null) ITEM_SCORE.put(material, tier.getValue() * part.getValue());
            }
        }
    }

    private static void put(int score, Material... materials) {
        for (Material material : materials) {
            ITEM_SCORE.put(material, score);
        }
    }

    private static final class Stat {
        private int kills;
        private int assists;
        private int resources;
    }

    private final phaseLoader phase;
    private final alliesSystem allies;
    private final NamespacedKey scoredKey;
    private final Map<String, Map<UUID, Stat>> stats = new HashMap<>();

    public scoreManager(JavaPlugin plugin, phaseLoader phase, alliesSystem allies) {
        this.phase = phase;
        this.allies = allies;
        this.scoredKey = new NamespacedKey(plugin, "core_scored");
    }

    private Stat stat(Match match, UUID id) {
        return stats.computeIfAbsent(match.world().getName(), name -> new HashMap<>()).computeIfAbsent(id, key -> new Stat());
    }

    public void addKill(Match match, UUID id) {
        stat(match, id).kills++;
    }

    public void addAssist(Match match, UUID id) {
        stat(match, id).assists++;
    }

    public static int itemScore(ItemStack item) {
        if (item == null) return 0;
        return ITEM_SCORE.getOrDefault(item.getType(), 0) * item.getAmount();
    }

    private boolean scorable(ItemStack item) {
        if (item == null || !ITEM_SCORE.containsKey(item.getType())) return false;
        if (phase.isKit(item)) return false;
        return !item.hasItemMeta() || !item.getItemMeta().getPersistentDataContainer().has(scoredKey, PersistentDataType.BYTE);
    }

    private ItemStack mark(ItemStack item) {
        ItemStack marked = item.clone();
        ItemMeta meta = marked.getItemMeta();
        if (meta == null) return marked;
        meta.getPersistentDataContainer().set(scoredKey, PersistentDataType.BYTE, (byte) 1);
        marked.setItemMeta(meta);
        return marked;
    }

    private Match activeMatch(Player player) {
        Match match = matchManager.get(player.getWorld());
        if (match == null || match.ended() || !match.isAlive(player.getUniqueId())) return null;
        return match;
    }

    private void collect(Player player, Match match, ItemStack item) {
        int points = itemScore(item);
        if (points <= 0) return;
        stat(match, player.getUniqueId()).resources += points;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        Match match = activeMatch(player);
        if (match == null) return;
        ItemStack item = event.getItem().getItemStack();
        if (!scorable(item)) return;
        collect(player, match, item);
        event.getItem().setItemStack(mark(item));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (matchManager.get(player.getWorld()) == null) return;
        Inventory clicked = event.getClickedInventory();
        ItemStack current = event.getCurrentItem();
        if (clicked == null || current == null || !scorable(current)) return;

        if (clicked.getType() == InventoryType.MERCHANT && event.getSlotType() == InventoryType.SlotType.RESULT) {
            event.setCurrentItem(mark(current));
            return;
        }
        if (!LOOT_INVENTORIES.contains(clicked.getType())) return;

        Match match = activeMatch(player);
        if (match == null) return;
        collect(player, match, current);
        event.setCurrentItem(mark(current));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCraft(PrepareItemCraftEvent event) {
        ItemStack result = event.getInventory().getResult();
        if (!scorable(result)) return;
        if (event.getViewers().isEmpty() || matchManager.get(event.getViewers().get(0).getWorld()) == null) return;
        event.getInventory().setResult(mark(result));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSmelt(FurnaceSmeltEvent event) {
        if (matchManager.get(event.getBlock().getWorld()) == null) return;
        ItemStack result = event.getResult();
        if (scorable(result)) event.setResult(mark(result));
    }

    public void report(Match match, List<Set<UUID>> ranking) {
        Map<UUID, Integer> place = new HashMap<>();
        for (int i = 0; i < ranking.size(); i++) {
            int points = i < PLACE_SCORE.size() ? PLACE_SCORE.get(i) : 0;
            for (UUID id : ranking.get(i)) place.put(id, points);
        }

        List<UUID> order = new ArrayList<>(match.players());
        Map<UUID, Integer> totals = new HashMap<>();
        for (UUID id : order) {
            Stat stat = stat(match, id);
            int raw = place.getOrDefault(id, 0) + stat.kills * KILL_SCORE + stat.assists * ASSIST_SCORE
                    + (int) matchManager.coreLevel(id) * GROWTH_SCORE + stat.resources;
            int teamSize = Math.min(allies.team(match, id).size(), ALLY_PENALTY.size() - 1);
            totals.put(id, (int) Math.floor(raw * (1.0 - ALLY_PENALTY.get(teamSize))));
        }
        order.sort(Comparator.comparingInt((UUID id) -> totals.get(id)).reversed());

        if (!ranking.isEmpty()) {
            List<String> winners = new ArrayList<>();
            for (UUID id : ranking.get(0)) winners.add(name(id));
            match.broadcast(Component.text("1위: " + String.join(", ", winners), NamedTextColor.GOLD));
        }
        match.broadcast(Component.text("------ 점수 ------", NamedTextColor.YELLOW));
        for (UUID id : order) {
            Stat stat = stat(match, id);
            match.broadcast(Component.text(name(id) + " : " + totals.get(id) + "점 (순위 " + place.getOrDefault(id, 0)
                    + " / 킬 " + stat.kills + " / 어시스트 " + stat.assists + " / 레벨 " + matchManager.coreLevel(id)
                    + " / 자원 " + stat.resources + ")", NamedTextColor.WHITE));
        }
    }

    private static String name(UUID id) {
        Player player = Bukkit.getPlayer(id);
        return player == null ? Bukkit.getOfflinePlayer(id).getName() + "" : player.getName();
    }

    public void clear(Match match) {
        stats.remove(match.world().getName());
    }
}