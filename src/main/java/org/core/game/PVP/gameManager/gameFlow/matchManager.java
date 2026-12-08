package org.core.game.PVP.gameManager.gameFlow;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

public class matchManager {

    public static final List<String> WORLD_PREFIXES = List.of("core_pvp_", "core_pve_");

    private static final Map<String, Map<UUID, Location>> RETURN_POINTS = new HashMap<>();

    public static void register(World world, Map<UUID, Location> returnPoints) {
        RETURN_POINTS.put(world.getName(), new HashMap<>(returnPoints));
    }

    public static boolean isGameWorld(World world) {
        if (RETURN_POINTS.containsKey(world.getName())) return true;
        for (String prefix : WORLD_PREFIXES) {
            if (world.getName().startsWith(prefix)) return true;
        }
        return false;
    }

    public static World lobby() {
        return Bukkit.getWorlds().get(0);
    }

    public static Location returnPoint(World world, Player player) {
        Map<UUID, Location> points = RETURN_POINTS.get(world.getName());
        Location point = points == null ? null : points.get(player.getUniqueId());
        if (point == null || point.getWorld() == null || !point.getWorld().equals(lobby())) {
            return lobby().getSpawnLocation();
        }
        return point;
    }

    public static boolean finish(JavaPlugin plugin, World world) {
        if (world.equals(lobby())) return false;

        for (Player player : List.copyOf(world.getPlayers())) {
            player.teleport(returnPoint(world, player));
        }
        RETURN_POINTS.remove(world.getName());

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