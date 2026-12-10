package org.core.command.gameCommand.adminCommand;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.core.game.PVP.gameManager.gameFlow.matchManager;
import org.core.game.PVP.gameManager.gameFlow.matchManager.Match;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class cmdGamePause implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        Match match = null;
        if (sender instanceof Player player) {
            match = matchManager.get(player.getWorld());
        } else if (matchManager.matches().size() == 1) {
            match = matchManager.matches().get(0);
        }

        if (match == null) {
            sender.sendMessage("§c진행 중인 게임을 찾을 수 없습니다. 게임 월드 안에서 입력해 주세요.");
            return true;
        }

        if (!matchManager.pause(match)) {
            sender.sendMessage("§c이미 정지 상태이거나 끝난 게임입니다.");
            return true;
        }

        match.broadcast(Component.text("게임 진행을 일시정지했습니다.", NamedTextColor.YELLOW));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return List.of();
    }
}