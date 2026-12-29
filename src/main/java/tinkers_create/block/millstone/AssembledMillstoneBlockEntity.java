package tinkers_create.block.millstone;

import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import tinkers_create.block.casing.MaterialCasingBlockEntity;
import net.minecraft.resources.ResourceLocation;
import tinkers_create.machine.IAssembledMachine;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.machine.MachineTypes;
import tinkers_create.machine.PartHolder;
import tinkers_create.machine.PressModifierTooltips;
import tinkers_create.machine.TinkersModifierHelper;
import tinkers_create.part.PartAssembly;
import tinkers_create.registry.TCItems;

import java.util.ArrayList;
import java.util.List;

public class AssembledMillstoneBlockEntity extends MillstoneBlockEntity implements IAssembledMachine {

    private static final String TOOL_ITEM_DATA_KEY = "TCToolItemData";

    private final PartHolder holder = new PartHolder();
    private CompoundTag toolItemData = new CompoundTag();
    private TinkersModifierHelper.PressModifierStats modifierStats =
            TinkersModifierHelper.PressModifierStats.DEFAULT;
    @Override
    public java.util.Map<ResourceLocation, Integer> getCachedTraits() {
        return cachedTraits;
    }

    public tinkers_create.machine.MachineTraitEffects.TraitState getTraitState() {
        return traitState;
    }

    private final tinkers_create.machine.MachineTraitEffects.TraitState traitState =
            new tinkers_create.machine.MachineTraitEffects.TraitState();
    private java.util.Map<ResourceLocation, Integer> cachedTraits = java.util.Collections.emptyMap();
    private double millProgressAccumulator = 0.0;
    private int millCycleDurationTicks = 0;

    public AssembledMillstoneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public PartAssembly getParts() {
        return holder.get();
    }

    @Override
    public void setParts(PartAssembly parts) {
        holder.set(parts);
        if (level != null && level.isClientSide()) {
            requestModelDataUpdate();
        }
        this.setChanged();
        this.sendData();
    }

    @Override
    public @NotNull ModelData getModelData() {
        boolean inf = ResourceLocation.fromNamespaceAndPath("ticex", "infinity").equals(holder.get().frame().materialId());
        return ModelData.builder().with(MaterialCasingBlockEntity.IS_INFINITY, inf).build();
    }

    @Override
    public void initFromStack(ItemStack stack) {
        IAssembledMachine.super.initFromStack(stack);
        CompoundTag tag = stack.getTag();
        toolItemData = tag != null ? tag.copy() : new CompoundTag();
        refreshModifierStats();
        tinkers_create.machine.MachineTraitRuntime.syncOverslimeFromStack(stack, holder.get(), cachedTraits, traitState);
        this.setChanged();
        this.sendData();
    }

    @Override
    public void writeToStack(ItemStack stack) {
        if (!toolItemData.isEmpty()) {
            stack.setTag(toolItemData.copy());
        }
        holder.get().writeToStack(stack);
        tinkers_create.machine.MachineTraitRuntime.writeOverslimeToStack(stack, traitState);
    }

    public float getEffectiveSpeedMultiplier() {
        return holder.get().speedPerRpm() * getCurrentModifierSpeedMultiplier();
    }

    @Override
    public int getProcessingSpeed() {
        float base = Math.abs(getSpeed() / 16f) * getEffectiveSpeedMultiplier();
        return Math.max(1, Math.round(base));
    }

    @Override
    public void tickAudio() {
        super.tickAudio();
        if (level == null || !level.isClientSide || inputInv.getStackInSlot(0).isEmpty()) {
            return;
        }
        float absSpeed = Math.abs(getSpeed() * getEffectiveSpeedMultiplier());
        if (absSpeed > 512.0f) {
            float pitch = Math.min(2.0f, 0.75f + (absSpeed / 512.0f) * 0.25f);
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    com.simibubi.create.AllSoundEvents.CRUSHING_1.getMainEvent(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.2f, pitch, false);
        }
    }

    @Override
    public void tick() {
        boolean isServer = level != null && !level.isClientSide;
        int prevTimer = timer;
        boolean shouldCheckOutput = isServer && hasOutputModifiers() && timer > 0;
        ItemStack[] before = null;
        if (shouldCheckOutput) {
            before = new ItemStack[outputInv.getSlots()];
            for (int i = 0; i < before.length; i++) {
                before[i] = outputInv.getStackInSlot(i).copy();
            }
        }

        super.tick();

        if (before != null) {
            applyOutputModifierDelta(before);
        }

        if (!isServer) {
            return;
        }
        traitState.tickReset(level.getGameTime());
        if (level.getGameTime() % 20 == 0) {
            if (cachedTraits.isEmpty()) cachedTraits = tinkers_create.machine.MachineTraitEffects.collectTraits(holder.get());
            int maxDur = tinkers_create.machine.MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits);
            traitState.tickPassive(level, worldPosition, cachedTraits,
                    tinkers_create.machine.MachineTraitEffects.computeMaxOverslime(maxDur, cachedTraits), level.random);
        }
        if (prevTimer > 0 && timer == 0) {
            var traitEff = getTraitMultipliers();
            int totalProcesses = traitEff.rollProcessCount(level.random);
            if (traitEff.extraProcessChance() > 0.0f && level.random.nextFloat() < traitEff.extraProcessChance()) {
                totalProcesses += 1;
            }
            int extraDone = (totalProcesses > 1) ? runExtraMillCycles(totalProcesses - 1) : 0;
            tinkers_create.machine.MachineTraitRuntime.onProcessFinished(
                    level, worldPosition, holder.get(), cachedTraits, traitState, traitEff, 1 + extraDone);
        }
        ItemStack input = inputInv.getStackInSlot(0);
        if (input.isEmpty() || getSpeed() == 0) {
            millProgressAccumulator = 0.0;
            millCycleDurationTicks = 0;
            return;
        }
        if (timer > prevTimer) {
            millCycleDurationTicks = timer;
        }

        double progressPerTick = Math.abs(getSpeed() / 16.0) * getEffectiveSpeedMultiplier();
        int vanillaStep = Math.max(1, getProcessingSpeed());
        if (progressPerTick <= vanillaStep && millCycleDurationTicks <= 0) {
            return;
        }
        if (millCycleDurationTicks <= 0) {
            net.minecraftforge.items.wrapper.RecipeWrapper inv =
                    new net.minecraftforge.items.wrapper.RecipeWrapper(inputInv);
            java.util.Optional<com.simibubi.create.content.kinetics.millstone.MillingRecipe> found =
                    com.simibubi.create.AllRecipeTypes.MILLING.find(inv, level);
            if (found.isEmpty()) {
                millProgressAccumulator = 0.0;
                return;
            }
            millCycleDurationTicks = Math.max(1, found.get().getProcessingDuration());
        }

        double extraProgress = Math.max(0.0, progressPerTick - vanillaStep);
        if (progressPerTick > millCycleDurationTicks) {
            extraProgress = progressPerTick - millCycleDurationTicks;
        }
        if (extraProgress <= 0.0) {
            return;
        }

        millProgressAccumulator += extraProgress;
        int extraCycles = (int) Math.floor(millProgressAccumulator / millCycleDurationTicks);
        if (extraCycles <= 0) {
            return;
        }
        millProgressAccumulator -= (double) extraCycles * millCycleDurationTicks;

        int processed = runExtraMillCycles(Math.min(extraCycles, 256));
        if (processed == 0) {
            millProgressAccumulator = 0.0;
        }
    }

    private int runExtraMillCycles(int maxCycles) {
        if (level == null || level.isClientSide || maxCycles <= 0) {
            return 0;
        }
        net.minecraftforge.items.wrapper.RecipeWrapper inv =
                new net.minecraftforge.items.wrapper.RecipeWrapper(inputInv);
        java.util.Optional<com.simibubi.create.content.kinetics.millstone.MillingRecipe> recipeOpt =
                com.simibubi.create.AllRecipeTypes.MILLING.find(inv, level);
        if (recipeOpt.isEmpty()) {
            return 0;
        }
        com.simibubi.create.content.kinetics.millstone.MillingRecipe recipe = recipeOpt.get();
        int done = 0;
        for (int i = 0; i < maxCycles; i++) {
            ItemStack in = inputInv.getStackInSlot(0);
            if (in.isEmpty()) {
                break;
            }
            List<ItemStack> results = new ArrayList<>();
            for (ItemStack rolled : recipe.rollResults()) {
                if (!rolled.isEmpty()) {
                    results.add(rolled.copy());
                }
            }
            if (hasOutputModifiers() && !results.isEmpty()) {
                results = TinkersModifierHelper.applyOutputModifiers(
                        level, results, getEffectiveFortuneLevel(), modifierStats.autosmeltLevel());
            }
            boolean canFit = true;
            for (ItemStack out : results) {
                ItemStack simRem = ItemHandlerHelper.insertItemStacked(outputInv, out.copy(), true);
                if (!simRem.isEmpty()) {
                    canFit = false;
                    break;
                }
            }
            if (!canFit) {
                break;
            }
            in.shrink(1);
            inputInv.setStackInSlot(0, in);
            for (ItemStack out : results) {
                ItemHandlerHelper.insertItemStacked(outputInv, out.copy(), false);
            }
            traitState.onProcessComplete(level.getGameTime());
            done++;
        }
        if (done > 0) {
            setChanged();
            sendData();
        }
        return done;
    }

    private void applyOutputModifierDelta(ItemStack[] before) {
        List<ItemStack> added = new ArrayList<>();
        for (int i = 0; i < before.length; i++) {
            ItemStack current = outputInv.getStackInSlot(i).copy();
            ItemStack previous = before[i];
            int addedCount = 0;
            if (previous.isEmpty()) {
                addedCount = current.getCount();
            } else if (ItemHandlerHelper.canItemStacksStack(previous, current)) {
                addedCount = Math.max(0, current.getCount() - previous.getCount());
            } else if (!current.isEmpty()) {
                addedCount = current.getCount();
            }
            if (addedCount > 0 && !current.isEmpty()) {
                current.setCount(addedCount);
                added.add(current);
            }
        }
        if (added.isEmpty()) {
            return;
        }
        for (int i = 0; i < before.length; i++) {
            outputInv.setStackInSlot(i, before[i].copy());
        }
        List<ItemStack> transformed = TinkersModifierHelper.applyOutputModifiers(
                level, added, getEffectiveFortuneLevel(), modifierStats.autosmeltLevel());
        for (ItemStack stack : transformed) {
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            if (!remainder.isEmpty()) {
                Block.popResource(level, worldPosition, remainder);
            }
        }
        setChanged();
        sendData();
    }

    private float getCurrentModifierSpeedMultiplier() {
        float rawRpm = getSpeed();
        float multiplier = modifierStats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= TinkersModifierHelper.LIGHTWEIGHT_RPM_THRESHOLD
                && modifierStats.lightweightLevel() > 0) {
            multiplier *= 1.0f + TinkersModifierHelper.LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL
                    * modifierStats.lightweightLevel();
        }
        return multiplier * getTraitMultipliers().rpmMultiplier();
    }

    private ItemStack createToolItemStack() {
        ItemStack stack = new ItemStack(TCItems.ASSEMBLED_MILLSTONE_ITEM.get());
        if (!toolItemData.isEmpty()) {
            stack.setTag(toolItemData.copy());
        }
        return stack;
    }

    public int getEffectiveFortuneLevel() {
        return Math.max(holder.get().fortuneLevel(), modifierStats.fortuneLevel())
                + cachedTraits.getOrDefault(tinkers_create.machine.MachineTraitEffects.LOOTING, 0)
                + getTraitMultipliers().bonusFortune();
    }

    private boolean hasOutputModifiers() {
        return getEffectiveFortuneLevel() > 0 || modifierStats.autosmeltLevel() > 0;
    }

    protected tinkers_create.machine.MachineTraitEffects.EffectiveMultipliers getTraitMultipliers() {
        if (cachedTraits.isEmpty()) {
            cachedTraits = tinkers_create.machine.MachineTraitRuntime.mergeToolModifiers(
                tinkers_create.machine.MachineTraitEffects.collectTraits(holder.get()), createToolItemStack());
        }
        float rawRpm = super.getSpeed();
        float baseImpact = holder.get().stressPerRpm(MachineTypes.MILLSTONE)
                * modifierStats.stressImpactMultiplier();
        float currentSu = Math.abs(rawRpm) * TinkersModifierHelper.baseRpmMultiplier(holder.get(), modifierStats, rawRpm) * baseImpact;
        ItemStack in = inputInv.getStackInSlot(0);
        return tinkers_create.machine.MachineTraitEffects.evaluate(
                cachedTraits,
                new tinkers_create.machine.MachineTraitEffects.RuntimeContext(
                        level, worldPosition, rawRpm, currentSu,
                        false, false,
                        tinkers_create.machine.MachineTraitEffects.isMetalStack(in),
                        in.getCount(),
                        traitState,
                        tinkers_create.machine.MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits)));
    }

    @Override
    public boolean shouldEmitSpectralLight() {
        if (cachedTraits.isEmpty()) {
            cachedTraits = tinkers_create.machine.MachineTraitEffects.collectTraits(holder.get());
        }
        return cachedTraits.getOrDefault(tinkers_create.machine.MachineTraitEffects.SPECTRAL, 0) > 0
                && Math.abs(super.getSpeed()) > 0.01f;
    }

    @Override
    public float calculateStressApplied() {
        float rawRpm = super.getSpeed();
        var traitEff = getTraitMultipliers();
        float effectiveRpmMult = TinkersModifierHelper.baseRpmMultiplier(holder.get(), modifierStats, rawRpm) * traitEff.rpmMultiplier();
        float impact = holder.get().stressPerRpm(MachineTypes.MILLSTONE)
                * modifierStats.stressImpactMultiplier()
                * traitEff.stressCostFactor()
                * effectiveRpmMult;
        this.lastStressApplied = impact;
        return impact;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.empty());
        MachineTooltips.addAssemblyInfo(tooltip, holder.get(), MachineTypes.MILLSTONE, getCurrentModifierSpeedMultiplier());
        tinkers_create.machine.MachineTraitRuntime.appendDurabilityLine(tooltip, holder.get(), cachedTraits, traitState);
        PressModifierTooltips.add(tooltip, createToolItemStack());
        tinkers_create.machine.MachineTraitRuntime.appendStatusTooltip(tooltip, holder.get(), cachedTraits, traitState, getTraitMultipliers());
        return true;
    }

    @Override
    public void write(CompoundTag compound, boolean clientPacket) {
        super.write(compound, clientPacket);
        holder.write(compound);
        compound.put(TOOL_ITEM_DATA_KEY, toolItemData.copy());
        traitState.write(compound);
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        super.read(compound, clientPacket);
        boolean changed = holder.read(compound);
        toolItemData = compound.contains(TOOL_ITEM_DATA_KEY)
                ? compound.getCompound(TOOL_ITEM_DATA_KEY).copy()
                : new CompoundTag();
        traitState.read(compound);
        refreshModifierStats();
        if (changed && clientPacket && level != null) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    private void refreshModifierStats() {
        modifierStats = TinkersModifierHelper.getPressModifierStats(createToolItemStack());
        cachedTraits = tinkers_create.machine.MachineTraitRuntime.mergeToolModifiers(tinkers_create.machine.MachineTraitEffects.collectTraits(holder.get()), createToolItemStack());
    }
}
