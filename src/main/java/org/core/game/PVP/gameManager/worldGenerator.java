package org.core.game.PVP.gameManager;

import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameRules;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.WorldCreator;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class worldGenerator {

    public static final int DEFAULT_PLAYERS = 10;
    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 12;

    private static final double DIAMETER_PER_ROOT = 240.0;
    private static final double SPAWN_RADIUS_RATE = 0.55;
    private static final double SPAWN_SPREAD_RATE = 0.25;
    private static final double BORDER_WOBBLE = 0.22;
    private static final double BORDER_WAVE = 48.0;
    private static final int SPAWN_TRIES = 24;

    private static final List<Biome> FIXED_BIOMES = List.of(Biome.PLAINS, Biome.FOREST);
    private static final List<Biome> RANDOM_BIOMES = List.of(
            Biome.BADLANDS, Biome.BAMBOO_JUNGLE, Biome.BIRCH_FOREST, Biome.CHERRY_GROVE,
            Biome.DARK_FOREST, Biome.DESERT, Biome.ERODED_BADLANDS, Biome.FLOWER_FOREST,
            Biome.GROVE, Biome.ICE_SPIKES, Biome.JUNGLE, Biome.MANGROVE_SWAMP,
            Biome.MEADOW, Biome.OLD_GROWTH_BIRCH_FOREST, Biome.OLD_GROWTH_PINE_TAIGA, Biome.OLD_GROWTH_SPRUCE_TAIGA,
            Biome.PALE_GARDEN, Biome.SAVANNA, Biome.SAVANNA_PLATEAU, Biome.SNOWY_PLAINS,
            Biome.SNOWY_TAIGA, Biome.SPARSE_JUNGLE, Biome.SUNFLOWER_PLAINS, Biome.SWAMP,
            Biome.TAIGA, Biome.WINDSWEPT_FOREST, Biome.WINDSWEPT_HILLS, Biome.WINDSWEPT_SAVANNA,
            Biome.WOODED_BADLANDS
    );
    private static final Set<Material> UNSAFE_GROUND = Set.of(
            Material.WATER, Material.LAVA, Material.MAGMA_BLOCK, Material.CACTUS,
            Material.POWDER_SNOW, Material.SWEET_BERRY_BUSH, Material.POINTED_DRIPSTONE,
            Material.CAMPFIRE, Material.SOUL_CAMPFIRE, Material.FIRE, Material.BUBBLE_COLUMN
    );

    public record GameMap(World world, List<Biome> biomes, List<Location> spawns, double diameter) {
    }

    public static int biomeCount(int players) {
        return Math.max(FIXED_BIOMES.size(), players / 2);
    }

    public static double diameter(int players) {
        return Math.round(DIAMETER_PER_ROOT * Math.sqrt(players));
    }

    public GameMap createPvp(int players) {
        List<Biome> biomes = pickBiomes(biomeCount(players));
        double wavePhase = ThreadLocalRandom.current().nextDouble(Math.PI * 2);
        double startAngle = ThreadLocalRandom.current().nextDouble(Math.PI * 2);

        BiomeProvider provider = new BiomeProvider() {
            @Override
            public Biome getBiome(WorldInfo info, int x, int y, int z) {
                return biomes.get(sector(x, z, biomes.size(), startAngle, wavePhase));
            }

            @Override
            public List<Biome> getBiomes(WorldInfo info) {
                return biomes;
            }
        };

        World world = Bukkit.createWorld(new WorldCreator("core_pvp_" + System.currentTimeMillis())
                .seed(ThreadLocalRandom.current().nextLong())
                .environment(World.Environment.NORMAL)
                .biomeProvider(provider));
        if (world == null) return null;

        double diameter = diameter(players);
        setupWorld(world, diameter);
        world.setGameRule(GameRules.ALLOW_ENTERING_NETHER_USING_PORTALS, false);

        List<Location> spawns = new ArrayList<>();
        for (int slot : spawnSlots(players, biomes.size())) {
            spawns.add(findSpawn(world, slot, biomes.size(), diameter, startAngle, wavePhase));
        }
        Collections.shuffle(spawns);

        return new GameMap(world, biomes, spawns, diameter);
    }

    public GameMap createPve(int players) {
        World world = Bukkit.createWorld(new WorldCreator("core_pve_" + System.currentTimeMillis())
                .seed(ThreadLocalRandom.current().nextLong())
                .environment(World.Environment.NORMAL));
        if (world == null) return null;

        world.setDifficulty(Difficulty.HARD);
        Location spawn = world.getSpawnLocation();
        Block ground = world.getHighestBlockAt(spawn.getBlockX(), spawn.getBlockZ(), HeightMap.MOTION_BLOCKING_NO_LEAVES);
        Location point = ground.getLocation().add(0.5, 1, 0.5);

        List<Location> spawns = new ArrayList<>();
        for (int i = 0; i < players; i++) {
            spawns.add(point.clone());
        }
        return new GameMap(world, List.of(), spawns, 0);
    }

    private List<Biome> pickBiomes(int count) {
        List<Biome> pool = new ArrayList<>(RANDOM_BIOMES);
        Collections.shuffle(pool);

        List<Biome> picked = new ArrayList<>(FIXED_BIOMES);
        picked.addAll(pool.subList(0, Math.max(0, count - FIXED_BIOMES.size())));
        Collections.shuffle(picked);
        return List.copyOf(picked);
    }

    private static int sector(int x, int z, int count, double startAngle, double wavePhase) {
        double radius = Math.sqrt((double) x * x + (double) z * z);
        double angle = Math.atan2(z, x) - startAngle + BORDER_WOBBLE * Math.sin(radius / BORDER_WAVE + wavePhase);
        double turn = angle / (Math.PI * 2);
        turn -= Math.floor(turn);
        return Math.min(count - 1, (int) (turn * count));
    }

    private static List<Integer> spawnSlots(int players, int count) {
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < players; i++) {
            slots.add(i % count);
        }
        return slots;
    }

    private void setupWorld(World world, double diameter) {
        world.setDifficulty(Difficulty.HARD);
        world.setSpawnLocation(0, world.getHighestBlockYAt(0, 0) + 1, 0);

        WorldBorder border = world.getWorldBorder();
        border.setCenter(0, 0);
        border.setSize(diameter);
    }

    private Location findSpawn(World world, int slot, int count, double diameter, double startAngle, double wavePhase) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double radius = diameter / 2 * SPAWN_RADIUS_RATE;
        double sectorWidth = Math.PI * 2 / count;
        Location fallback = null;

        for (int i = 0; i < SPAWN_TRIES; i++) {
            double angle = startAngle + sectorWidth * (slot + 0.5) + random.nextDouble(-0.3, 0.3) * sectorWidth;
            double distance = radius * (1 + random.nextDouble(-SPAWN_SPREAD_RATE, SPAWN_SPREAD_RATE));
            int x = (int) Math.round(Math.cos(angle) * distance);
            int z = (int) Math.round(Math.sin(angle) * distance);
            if (sector(x, z, count, startAngle, wavePhase) != slot) continue;

            Block ground = world.getHighestBlockAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
            Location point = ground.getLocation().add(0.5, 1, 0.5);
            if (fallback == null) fallback = point;
            if (UNSAFE_GROUND.contains(ground.getType()) || ground.isLiquid()) continue;
            if (ground.getY() < world.getSeaLevel() - 1) continue;

            return point;
        }

        if (fallback != null) return fallback;
        return world.getSpawnLocation();
    }
}