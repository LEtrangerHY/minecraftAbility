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
    private static final String TEST = "test";

    private final Core plugin;
    private final worldGenerator generator;

    public cmdGameMode(Core plugin) {
        this.plugin = plugin;
        this.generator = new worldGenerator();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length < 1 || args.length > 3 || !MODES.contains(args[0].toLowerCase())) {
            usage(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("pve")) {
            sender.sendMessage("§c아직 구현되지 않은 게임 모드입니다.");
            return true;
        }

        int players = worldGenerator.DEFAULT_PLAYERS;
        boolean test = false;
        for (int i = 1; i < args.length; i++) {
            if (args[i].equalsIgnoreCase(TEST)) {
                test = true;
                continue;
            }
            try {
                players = Integer.parseInt(args[i]);
            } catch (NumberFormatException e) {
                usage(sender);
                return true;
            }
            if (players < worldGenerator.MIN_PLAYERS || players > worldGenerator.MAX_PLAYERS) {
                sender.sendMessage("§c인원 수는 " + worldGenerator.MIN_PLAYERS + "~" + worldGenerator.MAX_PLAYERS + "명이어야 합니다.");
                return true;
            }
        }

        sender.sendMessage("§ePvP 월드를 생성하는 중입니다. (" + players + "명" + (test ? ", 테스트" : "") + ")");

        worldGenerator.GameMap map = generator.createPvp(players);
        if (map == null) {
            sender.sendMessage("§c월드 생성에 실패했습니다.");
            return true;
        }

        String biomes = map.biomes().stream().map(this::biomeName).collect(Collectors.joining(", "));
        sender.sendMessage("§a월드 생성 완료: " + map.world().getName());
        sender.sendMessage("§a바이옴 " + map.biomes().size() + "개: " + biomes);
        sender.sendMessage("§a시작 지름: " + (int) map.diameter() + "블록");

        List<Player> participants = participants(map.world(), players);
        Map<UUID, Location> returnPoints = new HashMap<>();
        if (sender instanceof Player admin) {
            returnPoints.put(admin.getUniqueId(), admin.getLocation());
        }
        for (Player player : participants) {
            returnPoints.putIfAbsent(player.getUniqueId(), player.getLocation());
        }

        matchManager.create(map.world(), test, map.diameter(), returnPoints, participants, map.spawns());

        if (participants.size() < players) {
            sender.sendMessage("§7접속 인원이 " + participants.size() + "명이라 나머지 " + (players - participants.size()) + "자리는 비워 둡니다.");
        }
        if (test) {
            sender.sendMessage("§e테스트 게임은 정지 상태로 열립니다. /coregamerestart로 진행을 시작합니다.");
        }
        return true;
    }

    private void usage(CommandSender sender) {
        sender.sendMessage("§c사용법: /coregamestart <pvp|pve> [인원 수(" + worldGenerator.MIN_PLAYERS + "~" + worldGenerator.MAX_PLAYERS + ")] [test]");
    }

    private List<Player> participants(World gameWorld, int players) {
        World lobby = matchManager.lobby();
        List<Player> list = new ArrayList<>();
        for (Player player : lobby.getPlayers()) {
            if (list.size() >= players) break;
            if (player.getWorld().equals(gameWorld)) continue;
            if (matchManager.matchOf(player.getUniqueId()) != null) continue;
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
        if (args.length == 2 || args.length == 3) {
            List<String> options = new ArrayList<>();
            if (TEST.startsWith(args[args.length - 1].toLowerCase())) options.add(TEST);
            if (args.length == 2) {
                for (int i = worldGenerator.MIN_PLAYERS; i <= worldGenerator.MAX_PLAYERS; i++) {
                    if (String.valueOf(i).startsWith(args[1])) options.add(String.valueOf(i));
                }
            }
            return options;
        }
        return List.of();
    }
}