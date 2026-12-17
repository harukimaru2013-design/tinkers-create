package tinkers_create.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;
import java.util.Locale;

/**
 * 組み立て済みプレス向けの TiC Modifier 専用ツールチップ。
 * TiC 標準の modifier 説明とは別に、この MOD 内で適用される効果を表示する。
 */
public final class PressModifierTooltips {
    private static final ModifierId LIGHTWEIGHT = new ModifierId("tconstruct:lightweight");
    private static final ModifierId REINFORCED = new ModifierId("tconstruct:reinforced");
    private static final ModifierId LUCK = new ModifierId("tconstruct:luck");
    private static final ModifierId FORTUNE = new ModifierId("tconstruct:fortune");
    private static final ModifierId AUTOSMELT = new ModifierId("tconstruct:autosmelt");
    private static final ModifierId DIAMOND = new ModifierId("tconstruct:diamond");

    private PressModifierTooltips() {}

    /**
     * アイテムのホバー、または設置済みプレスのゴーグル情報へプレス独自の効果を追加する。
     * 通常の TiC modifier tooltip は呼び出し側でそのまま維持する。
     */
    public static void add(List<Component> tooltip, ItemStack source) {
        if (source.isEmpty() || !(source.getItem() instanceof IModifiable modifiable)) {
            return;
        }

        final ToolStack tool;
        try {
            ItemStack working = source.copy();
            ToolStack.ensureInitialized(working, modifiable.getToolDefinition());
            tool = ToolStack.from(working);
        } catch (RuntimeException exception) {
            return;
        }

        int lightweightLevel = level(tool, LIGHTWEIGHT);
        int reinforcedLevel = level(tool, REINFORCED);
        int luckLevel = level(tool, LUCK);
        int fortuneLevel = Math.max(luckLevel, level(tool, FORTUNE));
        int autosmeltLevel = level(tool, AUTOSMELT);
        int diamondLevel = level(tool, DIAMOND);

        TinkersModifierHelper.PressModifierStats stats =
                TinkersModifierHelper.getPressModifierStats(source);
        boolean hasSpeedStatEffect = Math.abs(stats.miningSpeedMultiplier() - 1.0f) > 0.001f;
        boolean hasStressImpactEffect = Math.abs(stats.stressImpactMultiplier() - 1.0f) > 0.001f;

        if (lightweightLevel == 0 && reinforcedLevel == 0 && fortuneLevel == 0
                && autosmeltLevel == 0 && diamondLevel == 0
                && !hasSpeedStatEffect && !hasStressImpactEffect) {
            return;
        }

        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.tinkers_create.modifier.header")
                .withStyle(ChatFormatting.LIGHT_PURPLE));

        // Any TiC mining-speed stat increase is interpreted as increased processing speed.
        if (hasSpeedStatEffect) {
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.processing_speed_stat",
                    String.format(Locale.ROOT, "%.2f", stats.miningSpeedMultiplier()))
                    .withStyle(ChatFormatting.AQUA));
        }
        // Any TiC durability stat increase is interpreted as decreased stress impact (SU/RPM).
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
            int chance = Math.min(100, Math.round(
                    TinkersModifierHelper.FORTUNE_CHANCE_PER_LEVEL * fortuneLevel * 100.0f));
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.fortune", fortuneLevel, chance + "%")
                    .withStyle(ChatFormatting.GOLD));
        }
        if (autosmeltLevel > 0) {
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.autosmelt", autosmeltLevel)
                    .withStyle(ChatFormatting.GOLD));
        }
        if (diamondLevel > 0) {
            tooltip.add(Component.translatable(
                    "tooltip.tinkers_create.modifier.diamond", diamondLevel)
                    .withStyle(ChatFormatting.BLUE));
        }
    }

    private static int level(ToolStack tool, ModifierId id) {
        return Math.max(0, tool.getModifierLevel(id));
    }
}
