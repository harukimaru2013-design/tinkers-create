package tinkers_create.block.mixer;

import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.item.SmartInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import java.util.Optional;

public class AssembledMixerBlockEntity extends MechanicalMixerBlockEntity implements IAssembledMachine {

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
    private double mixerProgressAccumulator = 0.0;
    private int mixerCycleDurationTicks = 0;

    public AssembledMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
    public float getRenderedHeadRotationSpeed(float partialTicks) {
        return super.getRenderedHeadRotationSpeed(partialTicks) * getEffectiveSpeedMultiplier();
    }

    @Override
    public void tickAudio() {
        super.tickAudio();
        if (level == null || !level.isClientSide || !running) {
            return;
        }
        float absSpeed = Math.abs(getSpeed() * getEffectiveSpeedMultiplier());
        if (absSpeed > 512.0f) {
            float pitch = Math.min(2.0f, 0.75f + (absSpeed / 512.0f) * 0.25f);
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    com.simibubi.create.AllSoundEvents.MIXING.getMainEvent(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.2f, pitch, false);
        }
    }

    @Override
    public void tick() {
        int prevTicks = processingTicks;
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        traitState.tickReset(level.getGameTime());
        if (level.getGameTime() % 20 == 0) {
            if (cachedTraits.isEmpty()) cachedTraits = tinkers_create.machine.MachineTraitEffects.collectTraits(holder.get());
            int maxDur = tinkers_create.machine.MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits);
            traitState.tickPassive(level, worldPosition, cachedTraits,
                    tinkers_create.machine.MachineTraitEffects.computeMaxOverslime(maxDur, cachedTraits), level.random);
        }
        if (!running) {
            mixerProgressAccumulator = 0.0;
            mixerCycleDurationTicks = 0;
            return;
        }
        if (processingTicks > prevTicks) {
            mixerCycleDurationTicks = processingTicks;
        }
        if (processingTicks <= 1) {
            return;
        }
        float mult = getEffectiveSpeedMultiplier();
        if (mult <= 1.0f) {
            mixerProgressAccumulator = 0.0;
            return;
        }

        mixerProgressAccumulator += (mult - 1.0);
        int extraTicks = (int) Math.floor(mixerProgressAccumulator);
        if (extraTicks <= 0) {
            return;
        }
        mixerProgressAccumulator -= extraTicks;

        int remainingToApply = processingTicks - 1;
        if (extraTicks < remainingToApply) {
            processingTicks -= extraTicks;
            return;
        }

        int leftover = extraTicks - remainingToApply;
        processingTicks = 1;
        if (mixerCycleDurationTicks > 0 && leftover >= mixerCycleDurationTicks) {
            int extraCycles = Math.min(leftover / mixerCycleDurationTicks, 256);
            int done = 0;
            for (int i = 0; i < extraCycles; i++) {
                if (currentRecipe == null || !matchBasinRecipe(currentRecipe)) {
                    mixerProgressAccumulator = 0.0;
                    break;
                }
                applyBasinRecipe();
                done++;
            }
            if (done > 0 && (currentRecipe == null || !matchBasinRecipe(currentRecipe))) {
                mixerProgressAccumulator = 0.0;
            }
        }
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
        ItemStack stack = new ItemStack(TCItems.ASSEMBLED_MIXER_ITEM.get());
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
        return getEffectiveFortuneLevel() > 0;
    }

    private boolean hasAutosmeltModifier() {
        return modifierStats.autosmeltLevel() > 0
                || cachedTraits.getOrDefault(tinkers_create.machine.MachineTraitEffects.AUTOSMELT, 0) > 0
                || cachedTraits.getOrDefault(tinkers_create.machine.MachineTraitEffects.FIERY, 0) > 0
                || cachedTraits.getOrDefault(tinkers_create.machine.MachineTraitEffects.BLAZING_FLAME, 0) > 0;
    }

    private List<ItemStack> applyMachineOutputModifiers(List<ItemStack> outputs) {
        if (!hasOutputModifiers()) {
            return outputs;
        }
        return TinkersModifierHelper.applyOutputModifiers(
                level, outputs, getEffectiveFortuneLevel(), modifierStats.autosmeltLevel());
    }

    @Override
    protected <C extends net.minecraft.world.Container> boolean matchBasinRecipe(net.minecraft.world.item.crafting.Recipe<C> recipe) {
        if (recipe == null) {
            return false;
        }
        Optional<BasinBlockEntity> basin = getBasin();
        if (basin.isEmpty()) {
            return false;
        }
        if (hasAutosmeltModifier()) {
            return TinkersModifierHelper.matchBasinRecipeWithAutosmelt(
                    basin.get(), recipe, modifierStats.autosmeltLevel());
        }
        return super.matchBasinRecipe(recipe);
    }

    private void invokeBaseApplyBasinRecipe() {
        if (!hasAutosmeltModifier()) {
            super.applyBasinRecipe();
            return;
        }
        if (currentRecipe == null) {
            return;
        }
        Optional<BasinBlockEntity> optionalBasin = getBasin();
        if (optionalBasin.isEmpty()) {
            return;
        }
        BasinBlockEntity basin = optionalBasin.get();
        boolean wasEmpty = basin.canContinueProcessing();
        if (!TinkersModifierHelper.applyBasinRecipeWithAutosmelt(
                basin, currentRecipe, modifierStats.autosmeltLevel())) {
            return;
        }
        getProcessedRecipeTrigger().ifPresent(this::award);
        basin.inputTank.sendDataImmediately();

        if (wasEmpty && matchBasinRecipe(currentRecipe)) {
            continueWithPreviousRecipe();
            sendData();
        }
        basin.notifyChangeOfContents();
    }

    @Override
    protected void applyBasinRecipe() {
        if (traitState.isBroken() && !tinkers_create.machine.MachineTraitEffects.isUnbreakable(cachedTraits)) return;
        if (level != null && !level.isClientSide) {
            traitState.onProcessComplete(level.getGameTime());
        }
        if (level == null || level.isClientSide || !hasOutputModifiers()) {
            invokeBaseApplyBasinRecipe();
            tryExtraBasinProcess();
            return;
        }

        Optional<BasinBlockEntity> basinOptional = getBasin();
        if (basinOptional.isEmpty()) {
            invokeBaseApplyBasinRecipe();
            return;
        }
        BasinBlockEntity basin = basinOptional.get();
        if (basin.getBlockState().getValue(BasinBlock.FACING) != Direction.DOWN) {
            invokeBaseApplyBasinRecipe();
            return;
        }

        SmartInventory outputInventory = basin.getOutputInventory();
        ItemStack[] before = new ItemStack[outputInventory.getSlots()];
        for (int slot = 0; slot < before.length; slot++) {
            before[slot] = outputInventory.getStackInSlot(slot).copy();
        }

        invokeBaseApplyBasinRecipe();
        tryExtraBasinProcess();

        List<ItemStack> addedOutputs = new ArrayList<>();
        for (int slot = 0; slot < before.length; slot++) {
            ItemStack current = outputInventory.getStackInSlot(slot).copy();
            ItemStack previous = before[slot];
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
                addedOutputs.add(current);
            }
        }
        if (addedOutputs.isEmpty()) {
            return;
        }

        outputInventory.allowInsertion();
        try {
            for (int slot = 0; slot < before.length; slot++) {
                outputInventory.setStackInSlot(slot, before[slot].copy());
            }
            List<ItemStack> transformed = applyMachineOutputModifiers(addedOutputs);
            for (ItemStack transformedStack : transformed) {
                ItemStack remainder = transformedStack;
                for (int slot = 0; slot < outputInventory.getSlots() && !remainder.isEmpty(); slot++) {
                    remainder = outputInventory.insertItem(slot, remainder, false);
                }
                if (!remainder.isEmpty()) {
                    Block.popResource(level, basin.getBlockPos(), remainder);
                }
            }
        } finally {
            outputInventory.forbidInsertion();
        }
        basin.notifyChangeOfContents();
        basin.notifyUpdate();
    }

    protected tinkers_create.machine.MachineTraitEffects.EffectiveMultipliers getTraitMultipliers() {
        if (cachedTraits.isEmpty()) {
            cachedTraits = tinkers_create.machine.MachineTraitRuntime.mergeToolModifiers(
                tinkers_create.machine.MachineTraitEffects.collectTraits(holder.get()), createToolItemStack());
        }
        float rawRpm = super.getSpeed();
        float baseImpact = holder.get().stressPerRpm(MachineTypes.MIXER)
                * modifierStats.stressImpactMultiplier();
        float currentSu = Math.abs(rawRpm) * TinkersModifierHelper.baseRpmMultiplier(holder.get(), modifierStats, rawRpm) * baseImpact;
        boolean hasFilter = false;
        boolean inputHasMetal = false;
        int inputCount = 0;
        Optional<BasinBlockEntity> basinOpt = getBasin();
        if (basinOpt.isPresent()) {
            BasinBlockEntity basin = basinOpt.get();
            hasFilter = basin.getFilter() != null && !basin.getFilter().getFilter().isEmpty();
            SmartInventory inv = basin.getInputInventory();
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty()) {
                    inputCount += s.getCount();
                    if (tinkers_create.machine.MachineTraitEffects.isMetalStack(s)) {
                        inputHasMetal = true;
                    }
                }
            }
        }
        boolean recipeNeedsBurner = currentRecipe instanceof com.simibubi.create.content.processing.recipe.ProcessingRecipe<?> pr
                && pr.getRequiredHeat() != com.simibubi.create.content.processing.recipe.HeatCondition.NONE;
        return tinkers_create.machine.MachineTraitEffects.evaluate(
                cachedTraits,
                new tinkers_create.machine.MachineTraitEffects.RuntimeContext(
                        level, worldPosition, rawRpm, currentSu,
                        hasFilter, recipeNeedsBurner, inputHasMetal, inputCount, traitState,
                        tinkers_create.machine.MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits)));
    }

    private void tryExtraBasinProcess() {
        if (level == null || level.isClientSide || currentRecipe == null) {
            return;
        }
        var traitEff = getTraitMultipliers();
        int totalProcesses = traitEff.rollProcessCount(level.random);
        if (traitEff.extraProcessChance() > 0.0f && level.random.nextFloat() < traitEff.extraProcessChance()) {
            totalProcesses += 1;
        }
        int executed = 1;
        for (int i = 0; i < totalProcesses - 1 && matchBasinRecipe(currentRecipe); i++) {
            invokeBaseApplyBasinRecipe();
            executed++;
        }
        int ingredientsPerRun = Math.max(1, currentRecipe.getIngredients().size());
        tinkers_create.machine.MachineTraitRuntime.onProcessFinished(
                level, worldPosition, holder.get(), cachedTraits, traitState, traitEff, executed * ingredientsPerRun);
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
        float impact = holder.get().stressPerRpm(MachineTypes.MIXER)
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
        MachineTooltips.addAssemblyInfo(tooltip, holder.get(), MachineTypes.MIXER, getCurrentModifierSpeedMultiplier());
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
