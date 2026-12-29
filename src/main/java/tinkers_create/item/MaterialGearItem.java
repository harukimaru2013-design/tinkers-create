package tinkers_create.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.part.PartMaterials;
import tinkers_create.part.PartType;

import javax.annotation.Nullable;
import java.util.List;

public class MaterialGearItem extends BlockItem implements IMaterialItem {

    public MaterialGearItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public MaterialVariantId getMaterial(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return MaterialId.UNKNOWN;
        }
        String raw = tag.getString(IMaterialItem.MATERIAL_TAG);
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
        return Component.translatable("item.tinkers_create.material_gear.named", materialName);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        MaterialVariantId matId = getMaterial(stack);
        if (MaterialId.UNKNOWN.equals(matId)) {
            return;
        }
        TooltipKey key = SafeClientAccess.getTooltipKey();
        if (key == TooltipKey.SHIFT) {
            MachineTooltips.addPartShiftStats(tooltip, PartMaterials.getOrDefault(matId.getId()), PartType.DRIVETRAIN, PartType.CORE);
            return;
        }
        if (key == TooltipKey.CONTROL) {
            if (!MachineTooltips.addPartMaterialTraits(tooltip, matId.getId(), true)) {
                tooltip.add(Component.translatable("tooltip.tinkers_create.part.special.none")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            return;
        }
        MachineTooltips.addPartMaterialTraits(tooltip, matId.getId(), false);
        tooltip.add(TooltipUtil.TOOLTIP_HOLD_SHIFT);
        tooltip.add(TooltipUtil.TOOLTIP_HOLD_CTRL);
    }
}
