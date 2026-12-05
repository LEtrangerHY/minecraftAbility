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
            case "R" -> Component.text("Juggernaut");
            case "F" -> Component.text("비명");
            case "Q" -> Component.text("정적");
            default -> Component.text("???");
        };
    }

    @Override
    protected Material getTotem(Player player, String skill) {
        return switch (skill) {
            case "R" -> Material.HEAVY_CORE;
            case "Q" -> Material.SCULK_SENSOR;
            case "F" -> Material.SCULK_SHRIEKER;
            default -> Material.BARRIER;
        };
    }

    @Override
    protected List<Component> getTotemLore(Player player, String skill) {
        List<Component> lore = new ArrayList<>();

        if (skill.equals("main")) {
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("타입 : 탱커").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("장착 : 메인핸드에 네더라이트 도끼 장착, 오프핸드는 장착 금지.").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("패시브 : 머리에 철면피(위더 스켈레톤 해골)가 귀속되어 벗을 수 없으며, 쓰고 있는 동안 시야가 좁아진다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("철면피 : 받는 피해가 90% 감소하고 넉백 저항을 50% 얻는다. 분노가 쌓여 가면에 금이 갈수록 피해 감소량이 줄어든다. (최소 66%)").color(NamedTextColor.GREEN));
            lore.add(Component.text("감소된 피해가 누적될수록 공격력이 최대 20% 증가하며, 최대 체력의 44%만큼 누적되면 가면이 깨진다. (8초간 피격되지 않으면 누적량이 서서히 줄어듦)").color(NamedTextColor.GREEN));
            lore.add(Component.text("광폭 : 가면이 깨지면 6초간 받는 피해가 40% 증가하는 대신, 공격력이 50%, 이동 속도가 30% 증가한다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("광폭이 끝나면 4초간 맨얼굴로 숨을 고르며, 받는 피해 증가가 서서히 사라지고 최대 체력의 44%만큼 체력이 서서히 차오른다. 이후 다시 철면피를 쓴다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("신호 : 반경 6블록 안 다른 존재의 이동, 착지, 투사체 발사, 스킬 사용, 피격을 감지해 신호가 쌓인다. (가까울수록, 행동이 클수록 많이 쌓이며, 웅크린 대상은 감지 불가)").color(NamedTextColor.GREEN));
            lore.add(Component.text("신호가 강할수록 공격력이 최대 30%, 이동 속도가 최대 25% 증가하며, 1.5초간 새 신호가 없으면 서서히 줄어든다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("일반 공격 : 도끼를 낮게 올려 휘두르기와 같은 사선으로 내려 휘두르기를 번갈아 하며, 전방 120° 부채꼴(반경 4.4블록) 안의 모든 대상에게 피해 8을 가하고 살짝 밀쳐낸다. (1.25초마다)").color(NamedTextColor.GREEN));
            lore.add(Component.text("내려 휘두를 때 8블록 안의 적을 조준하고 있었다면, 선딜레이가 끝나는 순간 바라보는 방향으로 짧게 돌진한다. (무적 없음)").color(NamedTextColor.GREEN));
            lore.add(Component.text("신호가 강할수록 휘두르는 각도가 넓어져 최대 360°까지 확장되며, 궤적이 스컬크 빛으로 물든다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("신호가 강할수록 휘두르는 동작이 빨라지고 공격 간격이 짧아지며, 광폭 중에는 최대로 빨라진다. (최대 0.6초마다)").color(NamedTextColor.GREEN));
            lore.add(Component.text("공격 적중 시 신호 세기에 따라 구속 III(2초) / IV(3초) / V(4초)를 건다. (걸려 있는 동안은 갱신되지 않음)").color(NamedTextColor.GREEN));
            lore.add(Component.text("분노 누적량은 보스바, 신호는 경험치 바에 표시되며, 모든 증가·감소 효과는 합연산으로 적용된다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text(""));
            lore.add(Component.text("메뉴북 아이템 없어도 인벤토리 화면에서 네더라이트 도끼를 우클릭해서 메뉴 화면 진입 가능").color(NamedTextColor.AQUA));
            return lore;
        }

        if (skill.equals("R")) {
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("타입 : 이동").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("시스템 : 강화").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("대상 : 자신/적 오브젝트").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("바라보는 방향으로 돌진하며, 돌진하는 동안 주위 4블록 안에 들어온 적들을 함께 끌고 간다. (충돌 피해 없음)").color(NamedTextColor.GREEN));
            lore.add(Component.text("돌진 중에도 피해와 군중 제어를 받으며, 기절·경직·고정되거나 밀려나면 돌진이 끊긴다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("시전 순간의 피해 감소량을 기억한 뒤 100%로 상승시키고, 6초에 걸쳐 기억한 수치로 서서히 돌아온다. 효과 동안은 금이 가도 감소량이 줄지 않는다. (가면을 쓰고 있을 때만 적용, 무적은 아님)").color(NamedTextColor.GREEN));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            return lore;
        }

        if (skill.equals("Q")) {
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("타입 : 제어").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("시스템 : 감지").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("대상 : 적 오브젝트").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("6초간 신호 감지 범위가 60% 넓어진다. (6블록 → 9.6블록)").color(NamedTextColor.GREEN));
            lore.add(Component.text("효과 동안 범위 안의 적이 일으킨 신호를 적마다 따로 누적하며, 누적이 20에 닿을 때마다 그 적을 1초간 기절시키고 누적을 0으로 되돌린다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            return lore;
        }

        if (skill.equals("F")) {
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("타입 : 강화").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("시스템 : 제어").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("대상 : 적 오브젝트").color(NamedTextColor.LIGHT_PURPLE));
            lore.add(Component.text("------------").color(NamedTextColor.WHITE));
            lore.add(Component.text("4초 동안 2타(내려 휘두르기)가 강화된다. 1타 차례였다면 1타를 친 다음의 2타가 강화된다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("강화된 내려 휘두르기로 8블록 안의 적을 조준하면, 클릭한 순간 그 적을 2초간 기절시키고 돌진한 뒤 도끼로 4번 내려친다. (1회당 피해 5)").color(NamedTextColor.GREEN));
            lore.add(Component.text("광폭 중에는 기절 시간이 3초, 내려치는 횟수가 6번으로 늘어난다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("조준한 적이 없으면 일반 내려 휘두르기가 나가며, 남은 강화 시간은 그대로 흘러간다.").color(NamedTextColor.GREEN));
            lore.add(Component.text("연타 중에는 대상을 바라본 채 경직되며, 방해 효과에 면역이 되지만 피해는 그대로 받는다.").color(NamedTextColor.GREEN));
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