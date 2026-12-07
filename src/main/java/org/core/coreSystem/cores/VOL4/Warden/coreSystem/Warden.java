package org.core.coreSystem.cores.VOL4.Warden.coreSystem;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.boss.BossBar;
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
    public static final List<Long> HEALTH_BONUS = List.of(2L, 2L, 2L);
    public static final List<Double> SKILL_AMP = List.of(0.0, 0.0, 0.0);

    public static final Material WEAPON = Material.NETHERITE_AXE;
    public static final Material MASK = Material.WITHER_SKELETON_SKULL;

    //basic
    public long basic_Attack_Cool = 1250;
    public long basic_Attack_Cool_Min = 600;
    public double basic_Damage = 8;
    public double basic_Reach = 4.4;
    public double basic_Trail_Inner = 2.2;
    public double basic_Height = 1.0;
    public double basic_Angle_Min = 120;
    public double basic_Angle_Max = 360;
    public double basic_Tilt = 18;
    public double basic_Tilt_Jitter = 7;
    public double basic_Thickness = 1.0;
    public double basic_Swing_Speed = 40;
    public double basic_Swing_Speed_Max = 90;
    public int basic_Windup = 3;
    public int basic_Windup_Min = 1;
    public double basic_Ease = 1.8;
    public double basic_Self_Slow = 0.35;
    public double basic_Knockback = 0.3;
    public double basic_Lunge_Range = 8;
    public double basic_Lunge_Speed = 1.2;
    public double basic_Aim_Width = 0.3;
    public HashSet<UUID> basic_Descend = new HashSet<>();
    public HashMap<UUID, Double> basic_Tilt_Last = new HashMap<>();

    //R
    public long r_Skill_Cool = 13000;
    public double r_Radius = 4;
    public double r_Dash_Speed = 1.2;
    public double r_Pitch_Min = -0.2;
    public double r_Pitch_Max = 0.6;
    public double r_Guard = 1.0;
    public int r_Guard_Hold = 0;
    public int r_Guard_Ticks = 120;
    public int r_Dash_Ticks = 4;
    public double r_Push_Tolerance = 0.5;
    public HashMap<UUID, Integer> r_Guard_Start = new HashMap<>();
    public HashMap<UUID, Double> r_Guard_Saved = new HashMap<>();

    //Q
    public long q_Skill_Cool = 16000;
    public int q_Duration = 120;
    public double q_Range_Bonus = 0.6;
    public double q_Threshold = 20;
    public long q_Stun = 1000;
    public HashMap<UUID, Integer> q_Start = new HashMap<>();
    public HashMap<UUID, HashMap<UUID, Double>> q_Heard = new HashMap<>();

    //F
    public long f_Skill_Cool = 40000;
    public int f_Window = 80;
    public long f_Stun = 2000;
    public long f_Stun_Berserk = 3000;
    public int f_Chops = 4;
    public int f_Chops_Berserk = 6;
    public int f_Chop_Interval = 8;
    public int f_Raise_Frames = 2;
    public int f_Swing_Frames = 3;
    public double f_Raise_Angle = 115;
    public double f_Strike_Angle = -45;
    public double f_Swing_Ease = 1.8;
    public double f_Roll = 14;
    public double f_Chop_Damage = 5;
    public double f_Dash_Speed = 1.6;
    public int f_Dash_Ticks = 10;
    public double f_Reach_Distance = 2.6;
    public double f_Hold_Distance = 4.0;
    public HashMap<UUID, Integer> f_Empower = new HashMap<>();

    //mask
    public double mask_Guard_Max = 0.9;
    public double mask_Guard_Min = 0.66;
    public double broken_Taken = 0.4;
    public double mask_Knockback = 0.5;

    public double rage_Threshold = 0.44;
    public double rage_Damage_Max = 0.2;
    public double rage_Crack = 0.8;
    public int rage_Decay_Delay = 160;
    public double rage_Decay_Rate = 0.05;

    public int berserk_Ticks = 120;
    public double berserk_Power = 0.5;
    public double berserk_Speed = 0.3;
    public int bare_Ticks = 80;
    public double bare_Heal = 1.0;

    //signal
    public double signal_Max = 100;
    public double signal_Radius = 6;
    public double signal_Min_Factor = 0.2;
    public int signal_Quiet = 30;
    public double signal_Fade = 8;
    public double signal_Curve = 0.6;
    public double signal_Damage_Max = 0.3;
    public double signal_Speed_Max = 0.25;
    public int signal_Move_Interval = 10;
    public int signal_Air_Ticks = 4;
    public double walk_Distance = 0.4;
    public double run_Distance = 2.5;
    public int signal_Ring_Interval = 5;
    public int signal_Ring_Points = 48;
    public int signal_Vibe_Gap = 4;
    public double signal_Vibe_Loud = 5;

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
    public HashMap<UUID, Double> signal = new HashMap<>();
    public HashMap<UUID, Integer> signal_Last = new HashMap<>();
    public HashMap<UUID, Integer> signal_Vibe = new HashMap<>();
    public HashMap<UUID, Integer> signal_Tier = new HashMap<>();
    public HashMap<UUID, Map<UUID, Location>> trace_Spot = new HashMap<>();
    public HashMap<UUID, Map<UUID, Integer>> trace_Air = new HashMap<>();
    public HashMap<UUID, Integer> slowed_Until = new HashMap<>();
    public HashMap<UUID, BossBar> rage_Bar = new HashMap<>();

    public void variableReset(Player player) {
        UUID uuid = player.getUniqueId();

        R_COOLDOWN.remove(uuid);
        Q_COOLDOWN.remove(uuid);
        F_COOLDOWN.remove(uuid);

        rage.remove(uuid);
        rage_Hurt.remove(uuid);
        phase.remove(uuid);
        phase_Start.remove(uuid);
        signal.remove(uuid);
        signal_Last.remove(uuid);
        r_Guard_Start.remove(uuid);
        r_Guard_Saved.remove(uuid);
        f_Empower.remove(uuid);
        q_Start.remove(uuid);
        q_Heard.remove(uuid);
        basic_Descend.remove(uuid);
        basic_Tilt_Last.remove(uuid);
        signal_Vibe.remove(uuid);
        signal_Tier.remove(uuid);
        trace_Spot.remove(uuid);
        trace_Air.remove(uuid);
    }
}