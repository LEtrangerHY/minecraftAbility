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
            lore.add(Component.text("철면피 : 머리에 귀속된 가면. 쓰고 있는 동안 시야가 좁아지는 대신 받는 피해가 90% 감소하고 넉백 저항을 얻는다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("감소된 피해가 쌓일수록 공격력이 최대 20% 증가하며, 최대 체력의 44%만큼 쌓이면 가면이 깨진다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("광폭(6초) : 시야가 트이고 받는 피해가 40% 증가하는 대신, 공격력 50%, 이동 속도 30%가 증가한다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("광폭이 끝나면 4초간 맨얼굴로 지내며 받는 피해 증가가 서서히 사라지고, 최대 체력의 44%만큼 체력이 서서히 차오른다. 가면이 다시 씌워지는 즉시 90% 감소가 돌아온다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("신호 : 반경 6칸 안 다른 존재의 움직임과 소리를 감지해 신호가 쌓이며, 신호가 강할수록 공격력(최대 30%)과 이동 속도(최대 25%)가 증가한다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("새 신호가 1.5초간 없으면 신호가 서서히 줄어든다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("공격이 적중하면 구속을 건다. 신호가 강할수록 구속이 강하고 길어진다. (걸려 있는 동안은 갱신되지 않음)").color(NamedTextColor.GREEN));
            lore.add(Component.text("증가·감소 효과는 모두 합연산으로 적용된다.").color(NamedTextColor.GRAY));
            lore.add(Component.text("보스바 : Iron Mask (분노) / 경험치 바 : 신호").color(NamedTextColor.GRAY));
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