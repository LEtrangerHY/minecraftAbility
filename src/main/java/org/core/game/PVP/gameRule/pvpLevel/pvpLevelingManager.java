package org.core.game.PVP.gameRule.pvpLevel;

import java.util.List;
import java.util.Map;

public class pvpLevelingManager {

    private static final List<Long> EARLY_EXP = List.of(50L, 130L, 240L, 390L, 650L, 990L, 1480L, 2250L, 3300L, 4730L);
    private static final List<Long> STANDARD_EXP = List.of(60L, 150L, 280L, 460L, 720L, 1060L, 1550L, 2250L, 3200L, 4500L);
    private static final List<Long> LATE_EXP = List.of(70L, 160L, 310L, 510L, 770L, 1110L, 1600L, 2230L, 3080L, 4250L);

    public enum CoreClass {
        BRUISER(EARLY_EXP),
        RESTRAINER(EARLY_EXP),
        ASSASSIN(STANDARD_EXP),
        TANK(STANDARD_EXP),
        CONTROLLER(STANDARD_EXP),
        MAGE(LATE_EXP),
        MARKSMAN(LATE_EXP);

        private final List<Long> requireExp;

        CoreClass(List<Long> requireExp) {
            this.requireExp = requireExp;
        }

        public List<Long> requireExp() {
            return requireExp;
        }
    }

    private static final Map<String, CoreClass> CORE_CLASS = Map.ofEntries(
            Map.entry("BENZENE", CoreClass.BRUISER),
            Map.entry("PLAYER", CoreClass.BRUISER),
            Map.entry("ROSE", CoreClass.BRUISER),
            Map.entry("UNDEAD", CoreClass.BRUISER),
            Map.entry("BURST", CoreClass.BRUISER),
            Map.entry("APOCALYPSE", CoreClass.BRUISER),
            Map.entry("SWORDSMAN", CoreClass.BRUISER),
            Map.entry("ADAM", CoreClass.RESTRAINER),
            Map.entry("CHARLOTTE", CoreClass.RESTRAINER),
            Map.entry("DARMES", CoreClass.RESTRAINER),
            Map.entry("JESTER", CoreClass.RESTRAINER),
            Map.entry("RESIDUE", CoreClass.RESTRAINER),
            Map.entry("NIGHTEL", CoreClass.ASSASSIN),
            Map.entry("BAMBOO", CoreClass.ASSASSIN),
            Map.entry("CHESHIRE", CoreClass.ASSASSIN),
            Map.entry("DAGGER", CoreClass.ASSASSIN),
            Map.entry("HARVESTER", CoreClass.ASSASSIN),
            Map.entry("LAVENDER", CoreClass.ASSASSIN),
            Map.entry("WARDEN", CoreClass.TANK),
            Map.entry("CARPENTER", CoreClass.TANK),
            Map.entry("COMMANDER", CoreClass.CONTROLLER),
            Map.entry("GLACIER", CoreClass.CONTROLLER),
            Map.entry("PYRO", CoreClass.MAGE),
            Map.entry("LUSTER", CoreClass.MAGE),
            Map.entry("BLAZE", CoreClass.MAGE),
            Map.entry("BLUE", CoreClass.MAGE),
            Map.entry("KNIGHT", CoreClass.MAGE),
            Map.entry("BLOSSOM", CoreClass.MAGE),
            Map.entry("SCOUT", CoreClass.MARKSMAN)
    );

    public static CoreClass coreClass(String core) {
        return CORE_CLASS.get(core);
    }

    public static List<Long> requireExp(String core) {
        CoreClass coreClass = CORE_CLASS.get(core);
        return coreClass == null ? null : coreClass.requireExp();
    }
}