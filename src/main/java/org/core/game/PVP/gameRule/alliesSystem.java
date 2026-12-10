package org.core.game.PVP.gameRule;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.core.game.PVP.gameManager.gameFlow.matchManager;
import org.core.game.PVP.gameManager.gameFlow.matchManager.Match;
import org.core.game.PVP.gameManager.gameFlow.phaseLoader;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class alliesSystem implements Listener {

    public static final int MAX_TEAM = 3;
    private static final long REQUEST_MS = 30_000L;

    private final Map<String, Map<UUID, Set<UUID>>> teams = new HashMap<>();
    private final Map<UUID, Map<UUID, Long>> requests = new HashMap<>();

    public Set<UUID> team(Match match, UUID id) {
        Map<UUID, Set<UUID>> worldTeams = teams.get(match.world().getName());
        Set<UUID> team = worldTeams == null ? null : worldTeams.get(id);
        return team == null ? Set.of(id) : Collections.unmodifiableSet(team);
    }

    public boolean sameTeam(Match match, UUID a, UUID b) {
        return a.equals(b) || team(match, a).contains(b);
    }

    public void clear(Match match) {
        teams.remove(match.world().getName());
        for (UUID id : match.players()) {
            requests.remove(id);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onRequest(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof Player target)) return;
        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        Match match = matchManager.get(player.getWorld());
        if (match == null || match.ended()) return;
        if (!match.isAlive(player.getUniqueId()) || !match.isAlive(target.getUniqueId())) return;
        if (match.elapsed() >= phaseLoader.SURVIVE_END) {
            player.sendMessage(Component.text("동맹은 게임 시작 후 6분 안에만 맺을 수 있습니다.", NamedTextColor.RED));
            return;
        }
        if (sameTeam(match, player.getUniqueId(), target.getUniqueId())) return;

        long now = System.currentTimeMillis();
        Long asked = requests.getOrDefault(target.getUniqueId(), Map.of()).get(player.getUniqueId());
        if (asked != null && now - asked <= REQUEST_MS) {
            form(match, player, target);
            return;
        }

        if (team(match, player.getUniqueId()).size() + team(match, target.getUniqueId()).size() > MAX_TEAM) {
            player.sendMessage(Component.text("동맹은 최대 " + MAX_TEAM + "명까지 맺을 수 있습니다.", NamedTextColor.RED));
            return;
        }

        requests.computeIfAbsent(player.getUniqueId(), id -> new HashMap<>()).put(target.getUniqueId(), now);
        player.sendMessage(Component.text(target.getName() + "님에게 동맹을 신청했습니다.", NamedTextColor.YELLOW));
        target.sendMessage(Component.text(player.getName() + "님이 동맹을 신청했습니다. 30초 안에 웅크린 채 상대를 우클릭하면 동맹이 맺어집니다.", NamedTextColor.YELLOW));
        event.setCancelled(true);
    }

    private void form(Match match, Player player, Player target) {
        Set<UUID> merged = new LinkedHashSet<>(team(match, player.getUniqueId()));
        merged.addAll(team(match, target.getUniqueId()));
        if (merged.size() > MAX_TEAM) {
            player.sendMessage(Component.text("동맹은 최대 " + MAX_TEAM + "명까지 맺을 수 있습니다.", NamedTextColor.RED));
            return;
        }

        Map<UUID, Set<UUID>> worldTeams = teams.computeIfAbsent(match.world().getName(), name -> new HashMap<>());
        for (UUID id : merged) {
            worldTeams.put(id, merged);
            requests.remove(id);
        }

        StringBuilder names = new StringBuilder();
        for (UUID id : merged) {
            Player member = Bukkit.getPlayer(id);
            if (names.length() > 0) names.append(", ");
            names.append(member == null ? id.toString() : member.getName());
        }
        for (UUID id : merged) {
            Player member = Bukkit.getPlayer(id);
            if (member == null) continue;
            member.sendMessage(Component.text("동맹을 맺었습니다: " + names, NamedTextColor.GREEN));
            member.playSound(member.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.4f);
        }
    }
}