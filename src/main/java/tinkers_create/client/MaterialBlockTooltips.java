package tinkers_create.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.TinkersCreate;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.part.PartMaterials;
import tinkers_create.part.PartType;
import tinkers_create.part.TicMaterialBlockHelper;

import java.util.List;

@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MaterialBlockTooltips {

    private MaterialBlockTooltips() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem) || stack.getItem() instanceof IMaterialItem) {
            return;
        }
        Level level = event.getEntity() != null ? event.getEntity().level() : Minecraft.getInstance().level;
        ResourceLocation matId = TicMaterialBlockHelper.resolve(level, stack);
        if (matId == null) {
            return;
        }

        List<Component> tooltip = event.getToolTip();
        TooltipKey key = SafeClientAccess.getTooltipKey();
        if (key == TooltipKey.SHIFT) {
            MachineTooltips.addPartShiftStats(tooltip, PartMaterials.getOrDefault(matId), PartType.CORE);
            return;
        }
        if (key == TooltipKey.CONTROL) {
            if (!MachineTooltips.addPartMaterialTraits(tooltip, new MaterialId(matId), true)) {
                tooltip.add(Component.translatable("tooltip.tinkers_create.part.special.none")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            return;
        }
        tooltip.add(TooltipUtil.TOOLTIP_HOLD_SHIFT);
        tooltip.add(TooltipUtil.TOOLTIP_HOLD_CTRL);
    }
}
