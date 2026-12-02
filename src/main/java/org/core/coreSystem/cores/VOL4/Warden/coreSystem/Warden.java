package org.core.coreSystem.cores.VOL4.Warden.coreSystem;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Warden {

    //CoolHashmap
    public HashMap<UUID, Long> R_COOLDOWN = new HashMap<>();
    public HashMap<UUID, Long> Q_COOLDOWN = new HashMap<>();
    public HashMap<UUID, Long> F_COOLDOWN = new HashMap<>();

    public long frozenCool = 10000;
    public static final List<Long> REQUIRE_EXP = List.of(77L, 120L, 240L, 480L, 960L, 1212L, 1712L, 2412L, 3612L, 4812L);
    public static final List<Long> HEALTH_BONUS = List.of(0L, 0L, 0L);

    public static final Material WEAPON = Material.NETHERITE_AXE;
    public static final Material MASK = Material.WITHER_SKELETON_SKULL;

    //mask
    public double mask_Guard_Max = 0.35;
    public double mask_Guard_Min = 0.25;
    public double broken_Guard = 0.05;
    public double mask_Knockback = 0.5;

    public double rage_Threshold = 0.5;
    public double rage_Damage_Max = 0.2;
    public int rage_Decay_Delay = 160;
    public double rage_Decay_Rate = 0.05;

    public int berserk_Ticks = 120;
    public double berserk_Multiplier = 1.5;
    public int bare_Ticks = 80;
    public int recover_Ticks = 120;

    //signal
    public double signal_Max = 100;
    public double signal_Radius = 6;
    public double signal_Min_Factor = 0.2;
    public double signal_Decay = 0.97;
    public double signal_Damage_Max = 0.25;
    public int signal_Move_Interval = 10;
    public int signal_Air_Ticks = 4;
    public double walk_Distance = 0.4;
    public double run_Distance = 2.5;

    public double gain_Walk = 1;
    public double gain_Land = 2;
    public double gain_Run = 3;
    public double gain_Projectile = 5;
    public double gain_Skill = 7;
    public double gain_Other_Hit = 9;
    public double gain_Self_Hit = 12;

    public List<Double> slow_Steps = List.of(0.0, 40.0, 75.0);
    public List<Integer> slow_Levels = List.of(2, 3, 4);
    public List<Integer> slow_Ticks = List.of(40, 60, 80);

    public HashSet<UUID> managed = new HashSet<>();
    public HashMap<UUID, Double> rage = new HashMap<>();
    public HashMap<UUID, Integer> rage_Hurt = new HashMap<>();
    public HashMap<UUID, Integer> phase = new HashMap<>();
    public HashMap<UUID, Integer> phase_Start = new HashMap<>();
    public HashMap<UUID, Integer> recover_Start = new HashMap<>();
    public HashMap<UUID, Double> signal = new HashMap<>();
    public HashMap<UUID, Map<UUID, Location>> trace_Spot = new HashMap<>();
    public HashMap<UUID, Map<UUID, Integer>> trace_Air = new HashMap<>();
    public HashMap<UUID, Integer> slowed_Until = new HashMap<>();

    public void variableReset(Player player) {
        UUID uuid = player.getUniqueId();

        R_COOLDOWN.remove(uuid);
        Q_COOLDOWN.remove(uuid);
        F_COOLDOWN.remove(uuid);

        rage.remove(uuid);
        rage_Hurt.remove(uuid);
        phase.remove(uuid);
        phase_Start.remove(uuid);
        recover_Start.remove(uuid);
        signal.remove(uuid);
        trace_Spot.remove(uuid);
        trace_Air.remove(uuid);
    }
}