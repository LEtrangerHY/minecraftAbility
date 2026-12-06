package org.core.coreSystem.cores.PRO.Glacier.coreSystem;

import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class Glacier {
    //CoolHashmap
    public HashMap<UUID, Long> R_COOLDOWN = new HashMap<>();
    public HashMap<UUID, Long> Q_COOLDOWN = new HashMap<>();
    public HashMap<UUID, Long> F_COOLDOWN = new HashMap<>();

    public long frozenCool = 10000;
    public static final List<Long> REQUIRE_EXP = List.of(77L, 144L, 288L, 488L, 788L, 1288L, 2388L, 3988L, 4844L, 5888L);
    public static final List<Long> HEALTH_BONUS = List.of(1L, 1L, 1L);

    //passive
    public HashMap<UUID, Boolean> collision = new HashMap<>();

    //R
    public HashMap<UUID, Boolean> Rcollision = new HashMap<>();
    public HashMap<UUID, Boolean> entityCollision = new HashMap<>();
    public long r_Skill_Cool = 600;
    public long r_Hit_Cool = 24000;
    public double r_Skill_amp = 0.2;

    //Q
    public long q_Skill_Cool = 10000;

    //F
    public long f_Skill_Cool = 33000;
    public double f_Skill_amp = 0.2;
    public HashMap<UUID, Boolean> F_collision = new HashMap<>();

    //ice
    public HashMap<Block, BlockData> ice_Origin = new HashMap<>();
    public long ice_Frost_Ticks = 60;
    public double ice_Frost_Damage = 4;
    public long ice_Blue_Ticks = 80;
    public double ice_Blue_Damage = 6;

    public void variableReset(Player player){

        R_COOLDOWN.remove(player.getUniqueId());
        Q_COOLDOWN.remove(player.getUniqueId());
        F_COOLDOWN.remove(player.getUniqueId());

        collision.remove(player.getUniqueId());

        Rcollision.remove(player.getUniqueId());
        entityCollision.remove(player.getUniqueId());

        F_collision.remove(player.getUniqueId());

    }
}