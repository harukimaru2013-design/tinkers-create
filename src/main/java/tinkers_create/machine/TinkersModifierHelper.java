package tinkers_create.machine;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import com.simibubi.create.foundation.recipe.DummyCraftingContainer;
import net.createmod.catnip.data.Iterate;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import tinkers_create.part.PartAssembly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public final class TinkersModifierHelper {
    public static final float BASE_MINING_SPEED = 6.0f;
    public static final float BASE_DURABILITY = 1000.0f;
    public static final float LIGHTWEIGHT_VANILLA_SPEED_PER_LEVEL = 0.08f;
    public static final float LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL = 0.25f;
    public static final float LIGHTWEIGHT_RPM_THRESHOLD = 128.0f;
    public static final float REINFORCED_DURABILITY_PER_LEVEL = 250.0f;

    public static float baseRpmMultiplier(PartAssembly parts, PressModifierStats stats, float rawRpm) {
        float multiplier = parts.speedPerRpm() * stats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= LIGHTWEIGHT_RPM_THRESHOLD && stats.lightweightLevel() > 0) {
            multiplier *= 1.0f + LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL * stats.lightweightLevel();
        }
        return multiplier;
    }
    private static final ModifierId LIGHTWEIGHT = new ModifierId("tconstruct:lightweight");
    private static final ModifierId REINFORCED = new ModifierId("tconstruct:reinforced");
    private static final ModifierId LUCK = new ModifierId("tconstruct:luck");
    private static final ModifierId FORTUNE_TRAIT = new ModifierId("tconstruct:fortune");
    private static final ModifierId AUTOSMELT = new ModifierId("tconstruct:autosmelt");
    private static final ModifierId UNBREAKABLE = new ModifierId("tconstruct:unbreakable");
    private static final ModifierId ETERNAL = new ModifierId("ticex:eternal");

    private TinkersModifierHelper() {}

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

            float miningSpeed = tool.getStats().get(ToolStats.MINING_SPEED);
            miningSpeed -= BASE_MINING_SPEED * LIGHTWEIGHT_VANILLA_SPEED_PER_LEVEL * lightweightLevel;
            float speedMultiplier = Math.max(0.05f, miningSpeed / BASE_MINING_SPEED);

            float durability = Math.max(100.0f, tool.getStats().get(ToolStats.DURABILITY)
                    + REINFORCED_DURABILITY_PER_LEVEL * reinforcedLevel);
            boolean unbreakable = tool.getModifierLevel(UNBREAKABLE) > 0
                    || tool.getModifierLevel(ETERNAL) > 0;
            float stressImpactMultiplier = unbreakable
                    ? 0.0f
                    : (BASE_DURABILITY / durability);

            return new PressModifierStats(speedMultiplier, lightweightLevel, reinforcedLevel,
                    fortuneLevel, autosmeltLevel, stressImpactMultiplier);
        } catch (RuntimeException exception) {
            return PressModifierStats.DEFAULT;
        }
    }

    public static float getMiningSpeedMultiplier(ItemStack stack, float rawRpm) {
        PressModifierStats stats = getPressModifierStats(stack);
        float multiplier = stats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= LIGHTWEIGHT_RPM_THRESHOLD && stats.lightweightLevel() > 0) {
            multiplier *= 1.0f + LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL * stats.lightweightLevel();
        }
        return multiplier;
    }

    public static float getMiningSpeedMultiplier(ItemStack stack) {
        return getMiningSpeedMultiplier(stack, 0.0f);
    }

    public static HeatLevel getAutosmeltHeatLevel(int autosmeltLevel) {
        if (autosmeltLevel >= 2) {
            return HeatLevel.SEETHING;
        }
        if (autosmeltLevel >= 1) {
            return HeatLevel.KINDLED;
        }
        return HeatLevel.NONE;
    }

    public static HeatLevel getEffectiveHeatLevel(BasinBlockEntity basin, int autosmeltLevel) {
        HeatLevel actual = HeatLevel.NONE;
        Level level = basin.getLevel();
        if (level != null) {
            actual = BasinBlockEntity.getHeatLevelOf(level.getBlockState(basin.getBlockPos().below()));
        }
        HeatLevel bonus = getAutosmeltHeatLevel(autosmeltLevel);
        return bonus.isAtLeast(actual) ? bonus : actual;
    }

    public static boolean canSatisfyHeat(HeatCondition requiredHeat, int autosmeltLevel) {
        return requiredHeat.testBlazeBurner(getAutosmeltHeatLevel(autosmeltLevel));
    }

    public static boolean matchBasinRecipeWithAutosmelt(BasinBlockEntity basin, Recipe<?> recipe, int autosmeltLevel) {
        if (autosmeltLevel <= 0) {
            return BasinRecipe.match(basin, recipe);
        }
        FilteringBehaviour filter = basin.getFilter();
        if (filter == null || basin.getLevel() == null) {
            return false;
        }

        boolean filterTest = filter.test(recipe.getResultItem(basin.getLevel().registryAccess()));
        if (recipe instanceof BasinRecipe basinRecipe
                && basinRecipe.getRollableResults().isEmpty()
                && !basinRecipe.getFluidResults().isEmpty()) {
            filterTest = filter.test(basinRecipe.getFluidResults().get(0));
        }
        if (!filterTest) {
            return false;
        }

        return applyBasinRecipeInternal(basin, recipe, autosmeltLevel, true);
    }

    public static boolean applyBasinRecipeWithAutosmelt(BasinBlockEntity basin, Recipe<?> recipe, int autosmeltLevel) {
        if (autosmeltLevel <= 0) {
            return BasinRecipe.apply(basin, recipe);
        }
        return applyBasinRecipeInternal(basin, recipe, autosmeltLevel, false);
    }

    private static boolean applyBasinRecipeInternal(BasinBlockEntity basin, Recipe<?> recipe,
                                                    int autosmeltLevel, boolean test) {
        boolean isBasinRecipe = recipe instanceof BasinRecipe;
        IItemHandler availableItems = basin.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        IFluidHandler availableFluids = basin.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
        if (availableItems == null || availableFluids == null || basin.getLevel() == null) {
            return false;
        }

        HeatLevel heat = getEffectiveHeatLevel(basin, autosmeltLevel);
        if (isBasinRecipe && !((BasinRecipe) recipe).getRequiredHeat().testBlazeBurner(heat)) {
            return false;
        }

        List<ItemStack> recipeOutputItems = new ArrayList<>();
        List<FluidStack> recipeOutputFluids = new ArrayList<>();
        List<Ingredient> ingredients = new LinkedList<>(recipe.getIngredients());
        List<FluidIngredient> fluidIngredients = isBasinRecipe
                ? ((BasinRecipe) recipe).getFluidIngredients()
                : Collections.emptyList();

        for (boolean simulate : Iterate.trueAndFalse) {
            if (!simulate && test) {
                return true;
            }

            int[] extractedItemsFromSlot = new int[availableItems.getSlots()];
            int[] extractedFluidsFromTank = new int[availableFluids.getTanks()];

            Ingredients:
            for (Ingredient ingredient : ingredients) {
                for (int slot = 0; slot < availableItems.getSlots(); slot++) {
                    if (simulate && availableItems.getStackInSlot(slot).getCount() <= extractedItemsFromSlot[slot]) {
                        continue;
                    }
                    ItemStack extracted = availableItems.extractItem(slot, 1, true);
                    if (!ingredient.test(extracted)) {
                        continue;
                    }
                    if (!simulate) {
                        availableItems.extractItem(slot, 1, false);
                    }
                    extractedItemsFromSlot[slot]++;
                    continue Ingredients;
                }
                return false;
            }

            boolean fluidsAffected = false;
            FluidIngredients:
            for (FluidIngredient fluidIngredient : fluidIngredients) {
                int amountRequired = fluidIngredient.getRequiredAmount();
                for (int tank = 0; tank < availableFluids.getTanks(); tank++) {
                    FluidStack fluidStack = availableFluids.getFluidInTank(tank);
                    if (simulate && fluidStack.getAmount() <= extractedFluidsFromTank[tank]) {
                        continue;
                    }
                    if (!fluidIngredient.test(fluidStack)) {
                        continue;
                    }
                    int drainedAmount = Math.min(amountRequired, fluidStack.getAmount());
                    if (!simulate) {
                        fluidStack.shrink(drainedAmount);
                        fluidsAffected = true;
                    }
                    amountRequired -= drainedAmount;
                    if (amountRequired != 0) {
                        continue;
                    }
                    extractedFluidsFromTank[tank] += drainedAmount;
                    continue FluidIngredients;
                }
                return false;
            }

            if (fluidsAffected) {
                basin.getBehaviour(SmartFluidTankBehaviour.INPUT).forEach(TankSegment::onFluidStackChanged);
                basin.getBehaviour(SmartFluidTankBehaviour.OUTPUT).forEach(TankSegment::onFluidStackChanged);
            }

            if (simulate) {
                CraftingContainer remainderContainer = new DummyCraftingContainer(availableItems, extractedItemsFromSlot);
                if (recipe instanceof BasinRecipe basinRecipe) {
                    recipeOutputItems.addAll(basinRecipe.rollResults());
                    for (FluidStack fluidStack : basinRecipe.getFluidResults()) {
                        if (!fluidStack.isEmpty()) {
                            recipeOutputFluids.add(fluidStack);
                        }
                    }
                    for (ItemStack stack : basinRecipe.getRemainingItems(remainderContainer)) {
                        if (!stack.isEmpty()) {
                            recipeOutputItems.add(stack);
                        }
                    }
                } else {
                    recipeOutputItems.add(recipe.getResultItem(basin.getLevel().registryAccess()));
                    if (recipe instanceof CraftingRecipe craftingRecipe) {
                        for (ItemStack stack : craftingRecipe.getRemainingItems(remainderContainer)) {
                            if (!stack.isEmpty()) {
                                recipeOutputItems.add(stack);
                            }
                        }
                    }
                }
            }

            if (!basin.acceptOutputs(recipeOutputItems, recipeOutputFluids, simulate)) {
                return false;
            }
        }

        return true;
    }

    public static List<ItemStack> applyOutputModifiers(Level level, List<ItemStack> outputs,
                                                        int fortuneLevel, int autosmeltLevel) {
        List<ItemStack> processed = new ArrayList<>();
        if (level == null || level.isClientSide) {
            outputs.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).forEach(processed::add);
            return processed;
        }

        int effectiveLevel = Math.max(0, fortuneLevel);
        for (ItemStack original : outputs) {
            if (original.isEmpty()) continue;

            int multiplier = 1;
            if (effectiveLevel > 0) {
                int bonus = level.random.nextInt(effectiveLevel + 2) - 1;
                if (bonus > 0) {
                    multiplier += bonus;
                }
            }
            ItemStack result = original.copy();
            result.setCount(original.getCount() * multiplier);
            appendSplitStacks(processed, result);
        }
        return processed;
    }

    public static int getFortuneMaxMultiplier(int fortuneLevel) {
        return Math.max(0, fortuneLevel) + 1;
    }

    private static void appendSplitStacks(List<ItemStack> destination, ItemStack stack) {
        while (!stack.isEmpty()) {
            int amount = Math.min(stack.getCount(), stack.getMaxStackSize());
            if (amount <= 0) return;
            destination.add(stack.split(amount));
        }
    }
}
