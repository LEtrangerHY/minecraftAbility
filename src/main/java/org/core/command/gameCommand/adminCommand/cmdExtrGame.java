package org.core.command.gameCommand.adminCommand;

import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.core.game.PVP.gameManager.gameFlow.matchManager;
import org.core.main.Core;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class cmdExtrGame implements CommandExecutor, TabCompleter {

    private final Core plugin;

    public cmdExtrGame(Core plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§c게임 월드 안에 있는 플레이어만 사용할 수 있습니다.");
            return true;
        }

        World world = player.getWorld();
        if (!matchManager.isGameWorld(world)) {
            sender.sendMessage("§c지금 있는 월드는 게임 월드가 아닙니다.");
            return true;
        }

        String name = world.getName();
        if (!matchManager.finish(plugin, world)) {
            sender.sendMessage("§c로비 월드는 삭제할 수 없습니다.");
            return true;
        }

        sender.sendMessage("§e게임을 강제 종료했습니다. 월드 " + name + "을(를) 삭제합니다.");
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return List.of();
    }
}