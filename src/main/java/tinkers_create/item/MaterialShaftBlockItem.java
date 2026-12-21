package tinkers_create.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.part.PartMaterials;
import tinkers_create.part.PartType;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 素材別シャフトのブロックアイテム。
 * IMaterialItem を実装しているため、TiC の basin_casting_material で全溶融金属に自動対応する。
 */
public class MaterialShaftBlockItem extends BlockItem implements IMaterialItem {

    public MaterialShaftBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public MaterialVariantId getMaterial(ItemStack stack) {
        if (!stack.hasTag()) {
            return MaterialId.UNKNOWN;
        }
        String raw = stack.getTag().getString(IMaterialItem.MATERIAL_TAG);
        if (raw.isEmpty()) {
            return MaterialId.UNKNOWN;
        }
        MaterialVariantId parsed = MaterialVariantId.tryParse(raw);
        return parsed != null ? parsed : MaterialId.UNKNOWN;
    }

    @Override
    public boolean canUseMaterial(MaterialId mat) {
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        MaterialVariantId mat = getMaterial(stack);
        if (MaterialId.UNKNOWN.equals(mat)) {
            return super.getName(stack);
        }
        MaterialId id = mat.getId();
        Component materialName = Component.translatable(
                "material." + id.getNamespace() + "." + id.getPath().replace('/', '.'));
        return Component.translatable("block.tinkers_create.material_shaft.named", materialName);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.tinkers_create.material_shaft.desc")
                .withStyle(ChatFormatting.GRAY));
        MaterialVariantId mat = getMaterial(stack);
        if (!MaterialId.UNKNOWN.equals(mat)) {
            tooltip.add(Component.translatable("tooltip.tinkers_create.role.drivetrain")
                    .withStyle(ChatFormatting.DARK_AQUA));
            MachineTooltips.addPartStat(tooltip, PartType.DRIVETRAIN, PartMaterials.getOrDefault(mat.getId()));
        }
    }
}
