package tinkers_create.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;
import java.util.Locale;

public final class PressModifierTooltips {
    private static final ModifierId LIGHTWEIGHT = new ModifierId("tconstruct:lightweight");
    private static final ModifierId REINFORCED = new ModifierId("tconstruct:reinforced");
    private static final ModifierId LUCK = new ModifierId("tconstruct:luck");
    private static final ModifierId FORTUNE = new ModifierId("tconstruct:fortune");
    private static final ModifierId AUTOSMELT = new ModifierId("tconstruct:autosmelt");
    private static final ModifierId DIAMOND = new ModifierId("tconstruct:diamond");

    private PressModifierTooltips() {}

    public static boolean add(List<Component> tooltip, ItemStack source) {
        if (source.isEmpty() || !(source.getItem() instanceof IModifiable modifiable)) {
            return false;
        }

        final ToolStack tool;
        try {
            ItemStack working = source.copy();
            ToolStack.ensureInitialized(working, modifiable.getToolDefinition());
            tool = ToolStack.from(working);
        } catch (RuntimeException exception) {
            return false;
        }

        int lightweightLevel = level(tool, LIGHTWEIGHT);
        int reinforcedLevel = level(tool, REINFORCED);
        int luckLevel = level(tool, LUCK);
        int fortuneLevel = Math.max(luckLevel, level(tool, FORTUNE));
        int autosmeltLevel = level(tool, AUTOSMELT);
        int diamondLevel = level(tool, DIAMOND);

        TinkersModifierHelper.PressModifierStats stats =
                TinkersModifierHelper.getPressModifierStats(source);
        boolean hasStressImpactEffect = Math.abs(stats.stressImpactMultiplier() - 1.0f) > 0.001f;

        if (lightweightLevel == 0 && reinforcedLevel == 0 && fortuneLevel == 0
                && autosmeltLevel == 0 && diamondLevel == 0
                && !hasStressImpactEffect) {
            return false;
        }

        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.tinkers_create.modifier.header")
                .withStyle(ChatFormatting.LIGHT_PURPLE));

        if (hasStressImpactEffect) {
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.stress_impact_stat",
                    String.format(Locale.ROOT, "%.2f", stats.stressImpactMultiplier()))
                    .withStyle(ChatFormatting.GREEN));
        }

        if (lightweightLevel > 0) {
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.lightweight", lightweightLevel)
                    .withStyle(ChatFormatting.AQUA));
        }
        if (reinforcedLevel > 0) {
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.reinforced", reinforcedLevel,
                    (int) TinkersModifierHelper.REINFORCED_DURABILITY_PER_LEVEL)
                    .withStyle(ChatFormatting.GREEN));
        }
        if (fortuneLevel > 0) {
            int maxMult = TinkersModifierHelper.getFortuneMaxMultiplier(fortuneLevel);
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.fortune", fortuneLevel, "×" + maxMult)
                    .withStyle(ChatFormatting.GOLD));
        }
        if (autosmeltLevel > 0) {
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.autosmelt", autosmeltLevel)
                    .withStyle(ChatFormatting.GOLD));
        }
        if (diamondLevel > 0) {
            String rpmBonus = String.format(Locale.ROOT, "+%.2f", (2.0f * diamondLevel) / TinkersModifierHelper.BASE_MINING_SPEED);
            String durBonus = "+" + (500 * diamondLevel);
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.diamond", diamondLevel, rpmBonus, durBonus)
                    .withStyle(ChatFormatting.BLUE));
        }
        return true;
    }

    private static int level(ToolStack tool, ModifierId id) {
        return Math.max(0, tool.getModifierLevel(id));
    }
}
