package org.core.game.PVP.gameManager.gameFlow;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.core.game.PVP.gameManager.killSystem;
import org.core.game.PVP.gameManager.gameFlow.matchManager.Match;
import org.core.game.level.LevelingManager;
import org.core.main.coreConfig;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class phaseLoader implements Listener {

    public static final long FARM_END = 180L;
    public static final long SURVIVE_END = 360L;
    public static final long FORCE_END = 3000L;

    public enum Phase { FARMING, SURVIVAL, BATTLE }

    private record Kit(Material main, Material off, int offAmount) {
    }

    private static final Map<String, Kit> KITS = Map.ofEntries(
            Map.entry("BENZENE", new Kit(Material.IRON_SWORD, Material.IRON_CHAIN, 1)),
            Map.entry("NIGHTEL", new Kit(Material.IRON_SWORD, null, 0)),
            Map.entry("PLAYER", new Kit(Material.IRON_SWORD, null, 0)),
            Map.entry("BAMBOO", new Kit(Material.BAMBOO, Material.IRON_NUGGET, 8)),
            Map.entry("GLACIER", new Kit(Material.BREEZE_ROD, Material.BLUE_ICE, 21)),
            Map.entry("BLOSSOM", new Kit(Material.PINK_PETALS, null, 0)),
            Map.entry("COMMANDER", new Kit(Material.CLOCK, null, 0)),
            Map.entry("DAGGER", new Kit(Material.ECHO_SHARD, Material.ECHO_SHARD, 1)),
            Map.entry("HARVESTER", new Kit(Material.IRON_HOE, null, 0)),
            Map.entry("PYRO", new Kit(Material.BLAZE_ROD, Material.BLAZE_POWDER, 21)),
            Map.entry("KNIGHT", new Kit(Material.IRON_SWORD, Material.IRON_SWORD, 1)),
            Map.entry("ROSE", new Kit(Material.COPPER_SWORD, Material.COPPER_SWORD, 1)),
            Map.entry("UNDEAD", new Kit(Material.IRON_SWORD, Material.IRON_HORSE_ARMOR, 1)),
            Map.entry("BURST", new Kit(Material.REDSTONE, null, 0)),
            Map.entry("CHESHIRE", new Kit(Material.NETHERITE_HOE, null, 0)),
            Map.entry("BLAZE", new Kit(Material.SOUL_TORCH, Material.SOUL_SAND, 31)),
            Map.entry("BLUE", new Kit(Material.SOUL_LANTERN, Material.WITHER_ROSE, 1)),
            Map.entry("WARDEN", new Kit(Material.NETHERITE_AXE, null, 0)),
            Map.entry("APOCALYPSE", new Kit(Material.STICK, Material.WOODEN_SWORD, 1)),
            Map.entry("SCOUT", new Kit(Material.NETHERITE_HORSE_ARMOR, null, 0)),
            Map.entry("ADAM", new Kit(Material.IRON_SWORD, Material.IRON_CHAIN, 1)),
            Map.entry("CARPENTER", new Kit(Material.TRIPWIRE_HOOK, null, 0)),
            Map.entry("CHARLOTTE", new Kit(Material.PRISMARINE_CRYSTALS, Material.IRON_CHAIN, 1)),
            Map.entry("DARMES", new Kit(Material.MACE, Material.IRON_CHAIN, 1)),
            Map.entry("JESTER", new Kit(Material.EGG, null, 0)),
            Map.entry("LAVENDER", new Kit(Material.IRON_SWORD, Material.AMETHYST_SHARD, 1)),
            Map.entry("LUSTER", new Kit(Material.HEAVY_CORE, Material.IRON_INGOT, 19)),
            Map.entry("RESIDUE", new Kit(Material.IRON_SPEAR, Material.IRON_CHAIN, 1)),
            Map.entry("SWORDSMAN", new Kit(Material.IRON_SWORD, Material.BUNDLE, 1))
    );

    private static final Map<String, Material> REAGENTS = Map.of(
            "PYRO", Material.BLAZE_POWDER,
            "GLACIER", Material.BLUE_ICE,
            "BLAZE", Material.SOUL_SAND,
            "LUSTER", Material.IRON_INGOT,
            "BAMBOO", Material.IRON_NUGGET
    );

    private final JavaPlugin plugin;
    private final coreConfig config;
    private final LevelingManager level;
    private final NamespacedKey kitKey;
    private killSystem kill;
    private magnetField field;

    private final Map<UUID, Long> pendingExp = new HashMap<>();
    private final Set<UUID> leftDuringSurvival = new HashSet<>();
    private final Map<String, BossBar> bars = new HashMap<>();

    public phaseLoader(JavaPlugin plugin, coreConfig config, LevelingManager level) {
        this.plugin = plugin;
        this.config = config;
        this.level = level;
        this.kitKey = new NamespacedKey(plugin, "core_kit");
    }

    public void link(killSystem kill, magnetField field) {
        this.kill = kill;
        this.field = field;
    }

    public static Phase phase(Match match) {
        if (match.elapsed() < FARM_END) return Phase.FARMING;
        if (match.elapsed() < SURVIVE_END) return Phase.SURVIVAL;
        return Phase.BATTLE;
    }

    public static Material reagent(String core) {
        return REAGENTS.get(core);
    }

    public boolean isKit(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(kitKey, PersistentDataType.BYTE);
    }

    private ItemStack kitItem(Material material, int amount) {
        ItemStack item = new ItemStack(material, Math.max(1, Math.min(amount, material.getMaxStackSize())));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(kitKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void giveKit(Player player) {
        Kit kit = KITS.get(config.getPlayerCore(player));
        if (kit == null) return;
        PlayerInventory inventory = player.getInventory();
        inventory.setItemInMainHand(kitItem(kit.main(), 1));
        if (kit.off() != null) inventory.setItemInOffHand(kitItem(kit.off(), kit.offAmount()));
    }

    public void prepare(Match match, List<Player> players, List<Location> spawns) {
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            matchManager.restore(player);
            player.teleport(spawns.get(i));
            giveKit(player);
            pendingExp.remove(player.getUniqueId());
            leftDuringSurvival.remove(player.getUniqueId());
        }

        if (match.test()) {
            match.broadcast(Component.text("테스트 게임이 열렸습니다. /coregamerestart로 게임 진행을 시작합니다.", NamedTextColor.YELLOW));
        } else {
            announce(match, "게임 시작", "파밍 페이즈 · 3분간 무적");
        }
        updateBar(match);
    }

    public void tick(Match match) {
        long t = match.elapsed();
        if (t == FARM_END) {
            announce(match, "생존 페이즈", "PvE 사망은 부활, PvP 사망은 탈락");
            releaseExp(match);
        } else if (t == SURVIVE_END) {
            announce(match, "결전 페이즈", "이제부터 사망하면 탈락");
            for (UUID id : Set.copyOf(leftDuringSurvival)) {
                if (match.isPlayer(id)) {
                    leftDuringSurvival.remove(id);
                    matchManager.eliminate(match, id);
                }
            }
        } else if (t == FORCE_END) {
            matchManager.end(match, true);
        }
    }

    private void announce(Match match, String title, String subtitle) {
        Title message = Title.title(Component.text(title, NamedTextColor.GOLD), Component.text(subtitle, NamedTextColor.YELLOW));
        for (Player player : match.viewers()) {
            player.showTitle(message);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.2f);
        }
        match.broadcast(Component.text(title + " · " + subtitle, NamedTextColor.GOLD));
    }

    public boolean holdExp(Player player, long amount) {
        Match match = matchManager.matchOf(player.getUniqueId());
        if (match == null || !match.isAlive(player.getUniqueId())) return false;
        if (phase(match) != Phase.FARMING) return false;
        pendingExp.merge(player.getUniqueId(), amount, Long::sum);
        return true;
    }

    private void releaseExp(Match match) {
        for (UUID id : match.players()) {
            Long amount = pendingExp.remove(id);
            Player player = Bukkit.getPlayer(id);
            if (amount == null || player == null || !match.isAlive(id)) continue;
            level.addCoreExp(player, amount);
        }
    }

    public void updateBar(Match match) {
        BossBar bar = bars.computeIfAbsent(match.world().getName(),
                name -> BossBar.bossBar(Component.empty(), 1.0f, BossBar.Color.YELLOW, BossBar.Overlay.PROGRESS));
        long t = match.elapsed();
        Phase phase = phase(match);
        long start = phase == Phase.FARMING ? 0L : phase == Phase.SURVIVAL ? FARM_END : SURVIVE_END;
        long end = phase == Phase.FARMING ? FARM_END : phase == Phase.SURVIVAL ? SURVIVE_END : FORCE_END;
        String name = phase == Phase.FARMING ? "파밍 페이즈" : phase == Phase.SURVIVAL ? "생존 페이즈" : "결전 페이즈";

        String text;
        if (match.ended()) {
            text = "게임 종료";
        } else if (match.paused()) {
            text = name + " · 일시정지";
        } else {
            text = name + " · 남은 시간 " + clock(end - t) + " · 생존 " + match.onlineAlive().size() + "명";
        }
        bar.name(Component.text(text));
        bar.progress((float) Math.max(0.0, Math.min(1.0, (double) (end - t) / (end - start))));
        bar.color(match.paused() ? BossBar.Color.WHITE : phase == Phase.BATTLE ? BossBar.Color.RED : BossBar.Color.YELLOW);

        for (Player player : match.viewers()) {
            player.showBossBar(bar);
        }
    }

    private static String clock(long seconds) {
        long s = Math.max(0L, seconds);
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }

    public void clear(Match match) {
        BossBar bar = bars.remove(match.world().getName());
        if (bar != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.hideBossBar(bar);
            }
        }
        for (UUID id : match.players()) {
            pendingExp.remove(id);
            leftDuringSurvival.remove(id);
        }
    }

    private void dropInventory(Player player) {
        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() == Material.AIR || isKit(item)) continue;
            player.getWorld().dropItemNaturally(player.getLocation(), item);
            inventory.setItem(i, null);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        Match match = matchManager.get(player.getWorld());
        if (match == null || !match.isPlayer(player.getUniqueId())) return;
        if (match.isEliminated(player.getUniqueId()) || phase(match) == Phase.FARMING || match.ended()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamageSource().getCausingEntity() instanceof Player attacker)) return;
        Match match = matchManager.get(attacker.getWorld());
        if (match == null) return;
        if (match.isEliminated(attacker.getUniqueId())) event.setCancelled(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Match match = matchManager.get(player.getWorld());
        if (match == null || match.ended() || !match.isAlive(player.getUniqueId())) return;

        Phase phase = phase(match);
        if (phase == Phase.FARMING) return;

        dropInventory(player);
        kill.forget(player.getUniqueId());
        if (phase == Phase.SURVIVAL) {
            leftDuringSurvival.add(player.getUniqueId());
            match.broadcast(Component.text(player.getName() + "님이 게임에서 나가 사망 처리되었습니다.", NamedTextColor.GRAY));
        } else {
            match.broadcast(Component.text(player.getName() + "님이 게임에서 나가 탈락했습니다.", NamedTextColor.GRAY));
            matchManager.eliminate(match, player.getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            Match match = matchManager.get(player.getWorld());
            if (match == null || !match.isPlayer(player.getUniqueId())) return;

            UUID id = player.getUniqueId();
            if (match.isEliminated(id)) {
                kill.makeSpectator(player);
                return;
            }
            if (!leftDuringSurvival.remove(id)) return;

            if (phase(match) == Phase.SURVIVAL) {
                player.teleport(field.randomPoint(match));
                player.sendMessage(Component.text("생존 페이즈 안에 돌아와 부활했습니다.", NamedTextColor.YELLOW));
            } else {
                matchManager.eliminate(match, id);
                kill.makeSpectator(player);
                player.sendMessage(Component.text("생존 페이즈가 끝나 탈락 처리되었습니다.", NamedTextColor.GRAY));
            }
        }, 2L);
    }
}