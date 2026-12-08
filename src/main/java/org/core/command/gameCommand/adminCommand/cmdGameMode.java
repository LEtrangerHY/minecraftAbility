package org.core.command.gameCommand.adminCommand;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.core.game.PVP.gameManager.gameFlow.matchManager;
import org.core.game.PVP.gameManager.worldGenerator;
import org.core.main.Core;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class cmdGameMode implements CommandExecutor, TabCompleter {

    private static final List<String> MODES = List.of("pvp", "pve");

    private final Core plugin;
    private final worldGenerator generator;

    public cmdGameMode(Core plugin) {
        this.plugin = plugin;
        this.generator = new worldGenerator();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length < 1 || args.length > 2 || !MODES.contains(args[0].toLowerCase())) {
            sender.sendMessage("§c사용법: /coregamestart <pvp|pve> [인원 수(" + worldGenerator.MIN_PLAYERS + "~" + worldGenerator.MAX_PLAYERS + ")]");
            return true;
        }

        int players = worldGenerator.DEFAULT_PLAYERS;
        if (args.length == 2) {
            try {
                players = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                sender.sendMessage("§c인원 수는 정수로 입력해야 합니다.");
                return true;
            }
            if (players < worldGenerator.MIN_PLAYERS || players > worldGenerator.MAX_PLAYERS) {
                sender.sendMessage("§c인원 수는 " + worldGenerator.MIN_PLAYERS + "~" + worldGenerator.MAX_PLAYERS + "명이어야 합니다.");
                return true;
            }
        }

        boolean pvp = args[0].equalsIgnoreCase("pvp");
        sender.sendMessage("§e" + (pvp ? "PvP" : "PvE") + " 월드를 생성하는 중입니다. (" + players + "명)");

        worldGenerator.GameMap map = pvp ? generator.createPvp(players) : generator.createPve(players);
        if (map == null) {
            sender.sendMessage("§c월드 생성에 실패했습니다.");
            return true;
        }

        if (pvp) {
            String biomes = map.biomes().stream().map(this::biomeName).collect(Collectors.joining(", "));
            sender.sendMessage("§a월드 생성 완료: " + map.world().getName());
            sender.sendMessage("§a바이옴 " + map.biomes().size() + "개: " + biomes);
            sender.sendMessage("§a시작 지름: " + (int) map.diameter() + "블록");
        } else {
            sender.sendMessage("§a월드 생성 완료: " + map.world().getName());
        }

        List<Player> participants = participants(map.world(), players);
        Map<UUID, Location> returnPoints = new HashMap<>();
        if (sender instanceof Player admin) {
            returnPoints.put(admin.getUniqueId(), admin.getLocation());
        }
        for (Player player : participants) {
            returnPoints.putIfAbsent(player.getUniqueId(), player.getLocation());
        }
        matchManager.register(map.world(), returnPoints);

        for (int i = 0; i < participants.size(); i++) {
            Location spawn = map.spawns().get(i);
            Player player = participants.get(i);
            player.teleportAsync(spawn).thenAccept(done -> {
                if (done) player.sendMessage("§e게임 월드로 이동했습니다.");
            });
        }

        if (participants.size() < players) {
            sender.sendMessage("§7접속 인원이 " + participants.size() + "명이라 나머지 " + (players - participants.size()) + "자리는 비워 둡니다.");
        }
        return true;
    }

    private List<Player> participants(World gameWorld, int players) {
        World lobby = Bukkit.getWorlds().get(0);
        List<Player> list = new ArrayList<>();
        for (Player player : lobby.getPlayers()) {
            if (list.size() >= players) break;
            if (player.getWorld().equals(gameWorld)) continue;
            list.add(player);
        }
        return list;
    }

    private String biomeName(Biome biome) {
        return biome.getKey().getKey();
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return MODES.stream().filter(mode -> mode.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2) {
            List<String> counts = new ArrayList<>();
            for (int i = worldGenerator.MIN_PLAYERS; i <= worldGenerator.MAX_PLAYERS; i++) {
                if (String.valueOf(i).startsWith(args[1])) counts.add(String.valueOf(i));
            }
            return counts;
        }
        return List.of();
    }
}