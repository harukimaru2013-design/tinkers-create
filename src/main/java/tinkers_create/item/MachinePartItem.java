package tinkers_create.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.part.MachinePart;
import tinkers_create.part.PartType;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 機械のパーツ。TiCの ToolPartItem を継承しているので、素材はTiCと同じ NBT("Material")に入り、
 * TiCの Part Builder・鋳造・素材レシピがそのまま使える。
 *  - ケーシング(FRAME)・加工プレート(CORE) … ヘッド用ステータスを持つ素材だけが使える
 *  - シャフト/ポール(DRIVETRAIN)            … バインド用の素材(トレイトを持つ素材)が使える
 */
public class MachinePartItem extends ToolPartItem {

    private final PartType type;

    public MachinePartItem(PartType type, MaterialStatsId statType, Properties properties) {
        super(properties, statType);
        this.type = type;
    }

    public PartType getPartType() {
        return type;
    }

    /** 素材が設定されていなければ null */
    @Nullable
    public MachinePart getPart(ItemStack stack) {
        MaterialVariantId material = getMaterial(stack);
        if (MaterialId.UNKNOWN.equals(material.getId())) {
            return null;
        }
        return new MachinePart(type, material.getId());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.tinkers_create.role." + type.serializedName())
                .withStyle(ChatFormatting.DARK_AQUA));

        MachinePart part = getPart(stack);
        if (part != null) {
            MachineTooltips.addPartStat(tooltip, type, part.material());
        }

        super.appendHoverText(stack, level, tooltip, flag); // 素材のステータス・トレイトはTiCの表示に任せる
    }
}
