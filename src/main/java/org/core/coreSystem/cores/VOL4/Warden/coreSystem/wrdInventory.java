package org.core.coreSystem.cores.VOL4.Warden.coreSystem;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.core.coreSystem.absInventorySystem.InventoryWrapper;
import org.core.coreSystem.absInventorySystem.absInventory;
import org.core.main.Core;
import org.core.main.coreConfig;

import java.util.ArrayList;
import java.util.List;

public class wrdInventory extends absInventory {

    private final Core plugin;

    public wrdInventory(Core plugin, coreConfig config) {
        super(config);

        this.plugin = plugin;
    }

    @Override
    protected Plugin getPlugin() {
        return this.plugin;
    }

    @Override
    protected boolean contains(Player player) {
        return tag.Warden.contains(player);
    }

    @Override
    protected Material getMainTotem(Player player) {
        return Warden.WEAPON;
    }

    @Override
    protected Component getName(Player player, String skill) {
        return switch (skill) {
            case "main" -> Component.text("WARDEN");
            case "R", "Q", "F" -> Component.text("???");
            default -> Component.text("???");
        };
    }

    @Override
    protected Material getTotem(Player player, String skill) {
        return Material.BARRIER;
    }

    @Override
    protected List<Component> getTotemLore(Player player, String skill) {
        List<Component> lore = new ArrayList<>();

        if (skill.equals("main")) {
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("타입 : 탱커").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("장착 : 메인핸드에 네더라이트 도끼 장착, 오프핸드는 장착 금지.").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("철면피 : 머리에 귀속된 가면. 쓰고 있는 동안 시야가 좁아지는 대신 받는 피해가 35% 감소하고 넉백 저항을 얻는다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("받은 피해가 쌓일수록 감소율은 25%까지 약해지고, 주는 피해는 최대 20% 증가한다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("최대 체력의 50%만큼 피해가 쌓이면 가면이 깨져 6초간 시야가 트이고 주는 피해가 1.5배가 된다. (받는 피해 감소 5%)").color(NamedTextColor.GREEN));
            lore.add(Component.text("4초 뒤 가면이 다시 씌워지고, 6초에 걸쳐 탱킹력이 회복된다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("신호 : 반경 6칸 안 다른 존재의 움직임과 소리를 감지해 신호가 차오르며, 신호가 높을수록 주는 피해(최대 25%)와 둔화가 강해진다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("공격이 적중하면 2초간 구속 III을 건다. (걸려 있는 동안은 갱신되지 않음)").color(NamedTextColor.GREEN));
            lore.add(Component.text("경험치 바 : 분노 게이지 / 레벨 숫자 : 신호 수치").color(NamedTextColor.GRAY));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            return lore;
        }

        lore.add(Component.text("------------").color(NamedTextColor.WHITE));
        lore.add(Component.text("아직 정해지지 않은 스킬입니다.").color(NamedTextColor.GRAY));
        lore.add(Component.text("------------").color(NamedTextColor.WHITE));
        return lore;
    }

    @Override
    protected Long getSkillLevel(Player player, String skill) {
        if (skill.equals("main")) return 0L;
        return player.getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, skill), PersistentDataType.LONG, 0L);
    }

    @Override
    protected void reinforceSkill(Player player, String skill, Long skillLevel, Inventory customInv) {
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_PLACE, 1.5f, 1);
        player.sendMessage(Component.text("아직 정해지지 않은 스킬입니다.").color(NamedTextColor.RED));
    }

    @Override
    protected InventoryWrapper getInventoryWrapper() {
        return new InventoryWrapper() {

        };
    }
}