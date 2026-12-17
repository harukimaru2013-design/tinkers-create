package tinkers_create.machine;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.ArrayList;
import java.util.List;

/**
 * Bridges Tinkers' Construct modifier stats to the assembled Create press.
 * Lightweight's vanilla +8% mining-speed-per-level contribution is removed from
 * the normal speed stat and replaced by the press-specific 128 RPM threshold bonus.
 * TiC mining speed maps to processing speed; TiC durability maps to Create Stress Impact.
 */
public final class TinkersModifierHelper {
    public static final float BASE_MINING_SPEED = 6.0f;
    public static final float BASE_DURABILITY = 1000.0f;
    public static final float LIGHTWEIGHT_VANILLA_SPEED_PER_LEVEL = 0.08f;
    public static final float LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL = 0.25f;
    public static final float LIGHTWEIGHT_RPM_THRESHOLD = 128.0f;
    public static final float REINFORCED_DURABILITY_PER_LEVEL = 250.0f;
    public static final float FORTUNE_CHANCE_PER_LEVEL = 0.20f;

    private static final ModifierId LIGHTWEIGHT = new ModifierId("tconstruct:lightweight");
    private static final ModifierId REINFORCED = new ModifierId("tconstruct:reinforced");
    // TConstruct's normal Fortune-style upgrade is tconstruct:luck; tconstruct:fortune
    // is also checked to support materials/traits that expose that modifier ID.
    private static final ModifierId LUCK = new ModifierId("tconstruct:luck");
    private static final ModifierId FORTUNE_TRAIT = new ModifierId("tconstruct:fortune");
    private static final ModifierId AUTOSMELT = new ModifierId("tconstruct:autosmelt");

    private TinkersModifierHelper() {}

    /** Cached, already-calculated data needed by the placed press. */
    public record PressModifierStats(
            float miningSpeedMultiplier,
            int lightweightLevel,
            int reinforcedLevel,
            int fortuneLevel,
            int autosmeltLevel,
            float stressImpactMultiplier
    ) {
        public static final PressModifierStats DEFAULT =
                new PressModifierStats(1.0f, 0, 0, 0, 0, 1.0f);
    }

    public static PressModifierStats getPressModifierStats(ItemStack source) {
        if (source.isEmpty() || !(source.getItem() instanceof IModifiable modifiable)) {
            return PressModifierStats.DEFAULT;
        }

        try {
            ItemStack working = source.copy();
            ToolStack.ensureInitialized(working, modifiable.getToolDefinition());
            ToolStack tool = ToolStack.from(working);

            int lightweightLevel = Math.max(0, tool.getModifierLevel(LIGHTWEIGHT));
            int reinforcedLevel = Math.max(0, tool.getModifierLevel(REINFORCED));
            int luckLevel = Math.max(0, tool.getModifierLevel(LUCK));
            int fortuneTraitLevel = Math.max(0, tool.getModifierLevel(FORTUNE_TRAIT));
            int fortuneLevel = Math.max(luckLevel, fortuneTraitLevel);
            int autosmeltLevel = Math.max(0, tool.getModifierLevel(AUTOSMELT));

            // Remove Lightweight's normal +8% base-stat contribution; it is applied conditionally by RPM instead.
            float miningSpeed = tool.getStats().get(ToolStats.MINING_SPEED);
            miningSpeed -= BASE_MINING_SPEED * LIGHTWEIGHT_VANILLA_SPEED_PER_LEVEL * lightweightLevel;
            float speedMultiplier = Math.max(0.05f, miningSpeed / BASE_MINING_SPEED);

            // Durability is a machine efficiency stat: higher durability means lower Create Stress Impact (energy saving).
            // The tool definition baseline is 1000 durability. Diamond's normal +500 becomes x0.67 impact (~33% saving).
            // Reinforced adds a custom +250 effective durability per level, also reducing impact.
            float durability = Math.max(100.0f, tool.getStats().get(ToolStats.DURABILITY)
                    + REINFORCED_DURABILITY_PER_LEVEL * reinforcedLevel);
            float stressImpactMultiplier = Math.max(0.2f, BASE_DURABILITY / durability);

            return new PressModifierStats(speedMultiplier, lightweightLevel, reinforcedLevel,
                    fortuneLevel, autosmeltLevel, stressImpactMultiplier);
        } catch (RuntimeException exception) {
            return PressModifierStats.DEFAULT;
        }
    }

    /** Returns the mining-speed multiplier at a specific raw Create RPM. */
    public static float getMiningSpeedMultiplier(ItemStack stack, float rawRpm) {
        PressModifierStats stats = getPressModifierStats(stack);
        float multiplier = stats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= LIGHTWEIGHT_RPM_THRESHOLD && stats.lightweightLevel() > 0) {
            multiplier *= 1.0f + LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL * stats.lightweightLevel();
        }
        return multiplier;
    }

    /** For item tooltips, where a running RPM is not available. Lightweight's bonus is therefore inactive. */
    public static float getMiningSpeedMultiplier(ItemStack stack) {
        return getMiningSpeedMultiplier(stack, 0.0f);
    }

    /**
     * Applies custom press-output behavior after Create has rolled a recipe's results.
     * Fortune doubles the entire result stack on a 20% x level roll (capped at 100%).
     * Autosmelt replaces each output with its vanilla furnace-smelting result, if one exists.
     */
    public static List<ItemStack> applyOutputModifiers(Level level, List<ItemStack> outputs,
                                                        int fortuneLevel, int autosmeltLevel) {
        List<ItemStack> processed = new ArrayList<>();
        if (level == null || level.isClientSide) {
            outputs.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).forEach(processed::add);
            return processed;
        }

        float fortuneChance = Math.min(1.0f, FORTUNE_CHANCE_PER_LEVEL * Math.max(0, fortuneLevel));
        for (ItemStack original : outputs) {
            if (original.isEmpty()) continue;

            ItemStack result = autosmeltLevel > 0 ? autoSmelt(level, original) : original.copy();
            boolean doubled = fortuneChance > 0.0f && level.random.nextFloat() < fortuneChance;

            appendSplitStacks(processed, result.copy());
            if (doubled) {
                appendSplitStacks(processed, result.copy());
            }
        }
        return processed;
    }

    private static ItemStack autoSmelt(Level level, ItemStack input) {
        ItemStack singleInput = input.copy();
        int inputCount = singleInput.getCount();
        singleInput.setCount(1);
        SimpleContainer container = new SimpleContainer(singleInput);

        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, container, level);
        if (recipe.isEmpty()) return input.copy();

        ItemStack oneResult = recipe.get().getResultItem(level.registryAccess()).copy();
        if (oneResult.isEmpty()) return input.copy();

        long total = (long) oneResult.getCount() * inputCount;
        oneResult.setCount((int) Math.min(Integer.MAX_VALUE, total));
        return oneResult;
    }

    private static void appendSplitStacks(List<ItemStack> destination, ItemStack stack) {
        while (!stack.isEmpty()) {
            int amount = Math.min(stack.getCount(), stack.getMaxStackSize());
            if (amount <= 0) return;
            destination.add(stack.split(amount));
        }
    }
}
