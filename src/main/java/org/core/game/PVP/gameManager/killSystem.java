package org.core.game.PVP.gameManager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.core.game.PVP.gameManager.gameFlow.magnetField;
import org.core.game.PVP.gameManager.gameFlow.matchManager;
import org.core.game.PVP.gameManager.gameFlow.matchManager.Match;
import org.core.game.PVP.gameManager.gameFlow.phaseLoader;
import org.core.game.PVP.gameManager.gameFlow.phaseLoader.Phase;
import org.core.game.PVP.gameRule.alliesSystem;
import org.core.main.coreConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class killSystem implements Listener {

    public static final long ASSIST_WINDOW = 10_000L;
    public static final int PLAYER_REWARD = 32;
    public static final int MOB_REWARD = 1;
    private static final double[] ALLY_KILL_HEAL = {0.0, 0.25, 0.18, 0.12};

    private final JavaPlugin plugin;
    private final coreConfig config;
    private final phaseLoader phase;
    private final magnetField field;
    private final scoreManager score;
    private final alliesSystem allies;
    private final NamespacedKey leaveKey;
    private final NamespacedKey mobLevelKey;

    private final Map<UUID, Map<UUID, Long>> hits = new HashMap<>();
    private final Set<UUID> environmentDeaths = new HashSet<>();
    private final Map<UUID, List<ItemStack>> keptItems = new HashMap<>();
    private final Set<UUID> pendingSpectator = new HashSet<>();

    public killSystem(JavaPlugin plugin, coreConfig config, phaseLoader phase, magnetField field,
                      scoreManager score, alliesSystem allies) {
        this.plugin = plugin;
        this.config = config;
        this.phase = phase;
        this.field = field;
        this.score = score;
        this.allies = allies;
        this.leaveKey = new NamespacedKey(plugin, "core_leave");
        this.mobLevelKey = new NamespacedKey(plugin, "entity_level");
    }

    public void markEnvironmentDeath(UUID id) {
        environmentDeaths.add(id);
    }

    public void forget(UUID id) {
        hits.remove(id);
    }

    public void clear(Match match) {
        for (UUID id : match.players()) {
            hits.remove(id);
            environmentDeaths.remove(id);
            keptItems.remove(id);
            pendingSpectator.remove(id);
        }
    }

    private UUID lastAttacker(UUID victim) {
        Map<UUID, Long> record = hits.get(victim);
        if (record == null) return null;
        long now = System.currentTimeMillis();
        UUID last = null;
        long lastTime = 0L;
        for (Map.Entry<UUID, Long> entry : record.entrySet()) {
            if (now - entry.getValue() > ASSIST_WINDOW) continue;
            if (entry.getValue() > lastTime) {
                last = entry.getKey();
                lastTime = entry.getValue();
            }
        }
        return last;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!(event.getDamageSource().getCausingEntity() instanceof Player attacker)) return;
        if (attacker.equals(victim)) return;
        Match match = matchManager.get(victim.getWorld());
        if (match == null || !match.isAlive(victim.getUniqueId()) || !match.isAlive(attacker.getUniqueId())) return;
        hits.computeIfAbsent(victim.getUniqueId(), id -> new HashMap<>()).put(attacker.getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        UUID id = victim.getUniqueId();
        Match match = matchManager.get(victim.getWorld());
        if (match == null || match.ended() || !match.isAlive(id)) return;

        boolean environment = environmentDeaths.remove(id) || !(event.getDamageSource().getCausingEntity() instanceof Player);
        UUID killer = environment ? lastAttacker(id) : event.getDamageSource().getCausingEntity().getUniqueId();
        Phase current = phaseLoader.phase(match);

        boolean eliminate;
        boolean credit;
        if (current == Phase.FARMING) {
            eliminate = false;
            credit = false;
        } else if (current == Phase.SURVIVAL) {
            eliminate = !environment;
            credit = !environment;
        } else {
            eliminate = true;
            credit = killer != null;
        }

        List<ItemStack> kit = new ArrayList<>();
        event.getDrops().removeIf(item -> {
            if (!phase.isKit(item)) return false;
            kit.add(item.clone());
            return true;
        });
        if (!eliminate) keptItems.put(id, kit);

        Player killerPlayer = killer == null ? null : Bukkit.getPlayer(killer);
        if (credit && killerPlayer != null && !killer.equals(id)) {
            score.addKill(match, killer);
            long now = System.currentTimeMillis();
            for (Map.Entry<UUID, Long> entry : hits.getOrDefault(id, Map.of()).entrySet()) {
                UUID helper = entry.getKey();
                if (helper.equals(killer) || now - entry.getValue() > ASSIST_WINDOW) continue;
                if (allies.sameTeam(match, helper, killer)) score.addAssist(match, helper);
            }
            reward(killerPlayer, (int) matchManager.coreLevel(id) + PLAYER_REWARD);
            allyKillHeal(match, killer, id);
            event.deathMessage(Component.text(victim.getName() + "님이 " + killerPlayer.getName() + "님에게 처치되었습니다.", NamedTextColor.RED));
        } else {
            event.deathMessage(Component.text(victim.getName() + "님이 사망했습니다.", NamedTextColor.GRAY));
        }
        hits.remove(id);

        if (eliminate) {
            pendingSpectator.add(id);
            match.broadcast(Component.text(victim.getName() + "님이 탈락했습니다.", NamedTextColor.DARK_RED));
            matchManager.eliminate(match, id);
        }
    }

    private void allyKillHeal(Match match, UUID killer, UUID victim) {
        if (allies.team(match, victim).size() <= 1) return;
        Set<UUID> team = allies.team(match, killer);
        double rate = ALLY_KILL_HEAL[Math.min(team.size(), ALLY_KILL_HEAL.length - 1)];
        for (UUID member : team) {
            Player player = Bukkit.getPlayer(member);
            if (player == null || !match.isAlive(member) || player.isDead()) continue;
            AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
            if (maxHealth == null) continue;
            player.setHealth(Math.min(maxHealth.getValue(), player.getHealth() + maxHealth.getValue() * rate));
        }
    }

    private void reward(Player player, int amount) {
        Material reagent = phaseLoader.reagent(config.getPlayerCore(player));
        if (reagent == null || amount <= 0) return;
        int left = amount;
        while (left > 0) {
            int stack = Math.min(left, reagent.getMaxStackSize());
            for (ItemStack overflow : player.getInventory().addItem(new ItemStack(reagent, stack)).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), overflow);
            }
            left -= stack;
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        Match match = matchManager.matchOf(id);
        if (match == null || match.ended()) return;

        if (pendingSpectator.remove(id)) {
            event.setRespawnLocation(field.randomPoint(match));
            Bukkit.getScheduler().runTask(plugin, () -> makeSpectator(player));
            return;
        }

        event.setRespawnLocation(field.randomPoint(match));
        List<ItemStack> kit = keptItems.remove(id);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (kit == null || kit.isEmpty()) {
                phase.giveKit(player);
                return;
            }
            for (ItemStack item : kit) {
                for (ItemStack overflow : player.getInventory().addItem(item).values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), overflow);
                }
            }
        });
    }

    public void makeSpectator(Player player) {
        player.getInventory().clear();
        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setInvulnerable(true);
        player.setCanPickupItems(false);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, PotionEffect.INFINITE_DURATION, 0, false, false, false));

        ItemStack feather = new ItemStack(Material.FEATHER);
        ItemMeta meta = feather.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("로비로 돌아가기", NamedTextColor.YELLOW));
            meta.getPersistentDataContainer().set(leaveKey, PersistentDataType.BYTE, (byte) 1);
            feather.setItemMeta(meta);
        }
        player.getInventory().setItem(0, feather);
        player.getInventory().setHeldItemSlot(0);
        player.sendMessage(Component.text("관전 중입니다. 깃털을 우클릭하면 로비로 돌아갑니다.", NamedTextColor.GRAY));
    }

    private boolean isSpectating(Player player) {
        Match match = matchManager.get(player.getWorld());
        return match != null && match.isEliminated(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!isSpectating(player)) return;
        event.setCancelled(true);

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;
        if (!item.getItemMeta().getPersistentDataContainer().has(leaveKey, PersistentDataType.BYTE)) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        matchManager.leave(player);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (isSpectating(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (isSpectating(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (isSpectating(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onMobDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player) return;
        Player killer = entity.getKiller();
        if (killer == null) return;
        Match match = matchManager.get(killer.getWorld());
        if (match == null || match.ended() || !match.isAlive(killer.getUniqueId())) return;

        int mobLevel = entity.getPersistentDataContainer().getOrDefault(mobLevelKey, PersistentDataType.INTEGER, 0);
        reward(killer, mobLevel + MOB_REWARD);
    }
}