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
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import tinkers_create.TinkersCreate;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.machine.MachineTypes;
import tinkers_create.machine.TinkersModifierHelper;
import tinkers_create.part.PartAssembly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 組み立て式プレスのブロックアイテム。
 * TiCのIModifiableDisplayを実装し、Tinker Station / Tinkers' Anvilでmodifierを追加できるようにする。
 * また、tconstruct:modifiableタグへの登録により、Modifier Worktableの対応レシピでも扱える。
 * (Modifier WorktableはTiC標準の抽出・解除・並べ替え等のレシピ用で、通常のmodifier追加台ではない。)
 * フレーム/コア/ドライブトレインの情報とTiCのmodifier NBTを同じItemStackに保持する。
 */
public class AssembledPressBlockItem extends BlockItem implements IModifiableDisplay {

    private static final ToolDefinition TOOL_DEFINITION = ToolDefinition.create(
            ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "assembled_mechanical_press"));

    private ItemStack renderStack;

    public AssembledPressBlockItem(Block block, Properties properties) {
        super(block, properties.stacksTo(1));
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return TOOL_DEFINITION;
    }

    /** TiCの作業台プレビューでも、組み立て済みプレス自身を表示する。 */
    @Override
    public ItemStack getRenderTool() {
        if (renderStack == null) {
            renderStack = new ItemStack(this);
        }
        return renderStack;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        // 素材構成やmodifierごとにNBTが異なるので、完成品はスタックさせない。
        return 1;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);

        // TiC標準のmodifier名・ステータス表示。
        TooltipUtil.addInformation(this, stack, level, tooltip, SafeClientAccess.getTooltipKey(), flag);
        // プレス独自に変更した modifier 効果は専用セクションで説明する。
        tinkers_create.machine.PressModifierTooltips.add(tooltip, stack);

        PartAssembly parts = PartAssembly.readFromStack(stack);
        if (parts == null) {
            tooltip.add(Component.translatable("tooltip.tinkers_create.press.unassembled")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        MachineTooltips.addAssemblyInfo(tooltip, parts, MachineTypes.PRESS,
                TinkersModifierHelper.getMiningSpeedMultiplier(stack));
    }
}
