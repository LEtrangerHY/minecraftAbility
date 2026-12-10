package org.core.game.PVP.gameManager.gameFlow;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitTask;
import org.core.game.PVP.gameManager.killSystem;
import org.core.game.PVP.gameManager.scoreManager;
import org.core.game.PVP.gameRule.alliesSystem;
import org.core.game.level.LevelingManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

public class matchManager {

    public static final List<String> WORLD_PREFIXES = List.of("core_pvp_", "core_pve_");

    private static final long END_DELAY_TICKS = 300L;

    public static final class Match {
        private final World world;
        private final boolean test;
        private final double diameter;
        private final int groundY;
        private final Set<UUID> players = new LinkedHashSet<>();
        private final Set<UUID> eliminated = new HashSet<>();
        private final List<UUID> eliminationOrder = new ArrayList<>();
        private final Map<UUID, Location> returnPoints = new HashMap<>();
        private long elapsed;
        private boolean paused;
        private boolean ended;
        private BukkitTask task;

        private Match(World world, boolean test, double diameter, int groundY) {
            this.world = world;
            this.test = test;
            this.diameter = diameter;
            this.groundY = groundY;
        }

        public World world() {
            return world;
        }

        public boolean test() {
            return test;
        }

        public double diameter() {
            return diameter;
        }

        public int groundY() {
            return groundY;
        }

        public long elapsed() {
            return elapsed;
        }

        public boolean paused() {
            return paused;
        }

        public boolean ended() {
            return ended;
        }

        public Set<UUID> players() {
            return Collections.unmodifiableSet(players);
        }

        public boolean isPlayer(UUID id) {
            return players.contains(id);
        }

        public boolean isAlive(UUID id) {
            return players.contains(id) && !eliminated.contains(id);
        }

        public boolean isEliminated(UUID id) {
            return eliminated.contains(id);
        }

        public List<Player> onlineAlive() {
            List<Player> list = new ArrayList<>();
            for (UUID id : players) {
                Player player = Bukkit.getPlayer(id);
                if (player != null && isAlive(id) && player.getWorld().equals(world)) list.add(player);
            }
            return list;
        }

        public List<Player> viewers() {
            return new ArrayList<>(world.getPlayers());
        }

        public void broadcast(Component message) {
            for (Player player : world.getPlayers()) {
                player.sendMessage(message);
            }
        }
    }

    private static final Map<String, Match> MATCHES = new HashMap<>();

    private static JavaPlugin plugin;
    private static LevelingManager level;
    private static phaseLoader phase;
    private static magnetField field;
    private static killSystem kill;
    private static scoreManager score;
    private static alliesSystem allies;

    public static void init(JavaPlugin plugin, LevelingManager level, phaseLoader phase, magnetField field,
                            killSystem kill, scoreManager score, alliesSystem allies) {
        matchManager.plugin = plugin;
        matchManager.level = level;
        matchManager.phase = phase;
        matchManager.field = field;
        matchManager.kill = kill;
        matchManager.score = score;
        matchManager.allies = allies;
    }

    public static Match create(World world, boolean test, double diameter, Map<UUID, Location> returnPoints,
                               List<Player> participants, List<Location> spawns) {
        Match match = new Match(world, test, diameter, world.getHighestBlockYAt(0, 0));
        match.returnPoints.putAll(returnPoints);
        for (Player player : participants) {
            match.players.add(player.getUniqueId());
        }
        match.paused = test;
        MATCHES.put(world.getName(), match);

        field.prepare(match);
        phase.prepare(match, participants, spawns);
        match.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> tick(match), 20L, 20L);
        return match;
    }

    private static void tick(Match match) {
        if (match.ended) return;
        if (!match.paused) {
            match.elapsed++;
            phase.tick(match);
            field.tick(match);
        }
        phase.updateBar(match);
    }

    public static Match get(World world) {
        return MATCHES.get(world.getName());
    }

    public static Match matchOf(UUID id) {
        for (Match match : MATCHES.values()) {
            if (match.isPlayer(id)) return match;
        }
        return null;
    }

    public static List<Match> matches() {
        return new ArrayList<>(MATCHES.values());
    }

    public static boolean holdExp(Player player, long amount) {
        return phase != null && phase.holdExp(player, amount);
    }

    public static boolean pause(Match match) {
        if (match.ended || match.paused) return false;
        match.paused = true;
        phase.updateBar(match);
        return true;
    }

    public static boolean resume(Match match) {
        if (match.ended || !match.paused) return false;
        match.paused = false;
        phase.updateBar(match);
        return true;
    }

    public static void eliminate(Match match, UUID id) {
        if (!match.isAlive(id)) return;
        match.eliminated.add(id);
        match.eliminationOrder.add(id);
        Bukkit.getScheduler().runTask(plugin, () -> checkVictory(match));
    }

    public static void checkVictory(Match match) {
        if (match.ended) return;
        if (aliveTeams(match).size() <= 1) end(match, false);
    }

    private static List<Set<UUID>> aliveTeams(Match match) {
        List<Set<UUID>> teams = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for (UUID id : match.players) {
            if (!match.isAlive(id) || seen.contains(id)) continue;
            Set<UUID> team = new LinkedHashSet<>();
            for (UUID member : allies.team(match, id)) {
                if (match.isAlive(member)) team.add(member);
            }
            seen.addAll(team);
            teams.add(team);
        }
        return teams;
    }

    public static void end(Match match, boolean forced) {
        if (match.ended) return;
        match.ended = true;
        if (match.task != null) match.task.cancel();

        List<Set<UUID>> ranking = ranking(match, forced);
        match.broadcast(Component.text(forced ? "50분이 지나 게임이 강제 종료되었습니다." : "게임이 종료되었습니다.", NamedTextColor.GOLD));
        score.report(match, ranking);
        phase.updateBar(match);
        match.broadcast(Component.text("15초 뒤 로비로 돌아갑니다.", NamedTextColor.GRAY));

        Bukkit.getScheduler().runTaskLater(plugin, () -> finish(plugin, match.world), END_DELAY_TICKS);
    }

    private static List<Set<UUID>> ranking(Match match, boolean forced) {
        List<Set<UUID>> ranking = new ArrayList<>(aliveTeams(match));
        if (forced) {
            ranking.sort(Comparator
                    .comparingInt((Set<UUID> team) -> allies.team(match, team.iterator().next()).size() > 1 ? 1 : 0)
                    .thenComparingInt(team -> allies.team(match, team.iterator().next()).size())
                    .thenComparingLong(matchManager::levelSum)
                    .thenComparingDouble(matchManager::healthSum)
                    .reversed());
        }

        Set<UUID> placed = new HashSet<>();
        for (Set<UUID> team : ranking) placed.addAll(team);
        for (int i = match.eliminationOrder.size() - 1; i >= 0; i--) {
            UUID id = match.eliminationOrder.get(i);
            if (placed.contains(id)) continue;
            Set<UUID> team = new LinkedHashSet<>();
            for (UUID member : allies.team(match, id)) {
                if (match.isPlayer(member) && !placed.contains(member)) team.add(member);
            }
            placed.addAll(team);
            ranking.add(team);
        }
        return ranking;
    }

    public static long coreLevel(UUID id) {
        Player player = Bukkit.getPlayer(id);
        if (player == null) return 0L;
        return player.getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, "level"), PersistentDataType.LONG, 0L);
    }

    private static long levelSum(Set<UUID> team) {
        long sum = 0;
        for (UUID id : team) sum += coreLevel(id);
        return sum;
    }

    private static double healthSum(Set<UUID> team) {
        double sum = 0;
        for (UUID id : team) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) sum += player.getHealth();
        }
        return sum;
    }

    public static boolean isGameWorld(World world) {
        if (MATCHES.containsKey(world.getName())) return true;
        for (String prefix : WORLD_PREFIXES) {
            if (world.getName().startsWith(prefix)) return true;
        }
        return false;
    }

    public static World lobby() {
        return Bukkit.getWorlds().get(0);
    }

    public static Location returnPoint(World world, Player player) {
        Match match = MATCHES.get(world.getName());
        Location point = match == null ? null : match.returnPoints.get(player.getUniqueId());
        if (point == null || point.getWorld() == null || !point.getWorld().equals(lobby())) {
            return lobby().getSpawnLocation();
        }
        return point;
    }

    public static void leave(Player player) {
        Match match = matchOf(player.getUniqueId());
        World world = match == null ? player.getWorld() : match.world;
        player.teleport(returnPoint(world, player));
        restore(player);
    }

    public static void restore(Player player) {
        player.getInventory().clear();
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
        player.setGameMode(GameMode.SURVIVAL);
        player.setFlying(false);
        player.setAllowFlight(false);
        player.setInvulnerable(false);
        player.setCanPickupItems(true);
        player.setFireTicks(0);
        player.setLevel(0);
        player.setExp(0);
        player.setFoodLevel(20);
        if (level != null) level.resetLevel(player);
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null) player.setHealth(maxHealth.getValue());
    }

    public static boolean finish(JavaPlugin plugin, World world) {
        if (world.equals(lobby())) return false;

        Match match = MATCHES.remove(world.getName());
        if (match != null) {
            match.ended = true;
            if (match.task != null) match.task.cancel();
        }

        for (Player player : List.copyOf(world.getPlayers())) {
            Location point = match == null ? lobby().getSpawnLocation() : match.returnPoints.get(player.getUniqueId());
            if (point == null || point.getWorld() == null || !point.getWorld().equals(lobby())) point = lobby().getSpawnLocation();
            player.teleport(point);
            if (match != null && match.isPlayer(player.getUniqueId())) restore(player);
        }

        if (match != null) {
            phase.clear(match);
            field.clear(match);
            kill.clear(match);
            score.clear(match);
            allies.clear(match);
        }

        Path folder = world.getWorldFolder().toPath();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!Bukkit.unloadWorld(world, false)) {
                plugin.getLogger().warning("월드 언로드 실패: " + world.getName());
                return;
            }
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> deleteFolder(plugin, folder));
        });
        return true;
    }

    private static void deleteFolder(JavaPlugin plugin, Path folder) {
        if (!Files.exists(folder)) return;
        try (Stream<Path> paths = Files.walk(folder)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    plugin.getLogger().warning("파일 삭제 실패: " + path);
                }
            });
        } catch (IOException e) {
            plugin.getLogger().warning("월드 폴더 삭제 실패: " + folder);
        }
    }
}