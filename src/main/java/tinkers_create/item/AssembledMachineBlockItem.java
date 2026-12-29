package tinkers_create.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import tinkers_create.TinkersCreate;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.machine.PressModifierTooltips;
import tinkers_create.machine.TinkersModifierHelper;
import tinkers_create.part.PartAssembly;

import javax.annotation.Nullable;
import java.util.List;

public class AssembledMachineBlockItem extends BlockItem implements IModifiableDisplay {

    private final ToolDefinition toolDefinition;
    private ItemStack renderStack;

    public AssembledMachineBlockItem(Block block, Properties properties, String toolDefinitionPath) {
        super(block, properties.stacksTo(1));
        this.toolDefinition = ToolDefinition.create(
                ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, toolDefinitionPath));
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return toolDefinition;
    }

    @Override
    public ItemStack getRenderTool() {
        if (renderStack == null) {
            renderStack = new ItemStack(this);
        }
        return renderStack;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);

        TooltipKey key = SafeClientAccess.getTooltipKey();
        TooltipUtil.addInformation(this, stack, level, tooltip, key, flag);

        if (key == TooltipKey.CONTROL) {
            if (!PressModifierTooltips.add(tooltip, stack)) {
                tooltip.add(Component.translatable("tooltip.tinkers_create.modifier.none")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            return;
        }
        if (key == TooltipKey.SHIFT) {
            PartAssembly parts = PartAssembly.readFromStack(stack);
            if (parts == null) {
                tooltip.add(Component.translatable("tooltip.tinkers_create.press.unassembled")
                        .withStyle(ChatFormatting.DARK_GRAY));
                return;
            }
            MachineTooltips.addAssemblyStats(tooltip, parts, TinkersModifierHelper.getPressModifierStats(stack));
            return;
        }
        if (!tooltip.contains(TooltipUtil.TOOLTIP_HOLD_SHIFT)) {
            tooltip.add(TooltipUtil.TOOLTIP_HOLD_SHIFT);
        }
        if (!tooltip.contains(TooltipUtil.TOOLTIP_HOLD_CTRL)) {
            tooltip.add(TooltipUtil.TOOLTIP_HOLD_CTRL);
        }
    }
}
