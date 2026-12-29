package tinkers_create.block.press;

import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.item.SmartInventory;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import tinkers_create.block.casing.MaterialCasingBlockEntity;
import net.minecraft.resources.ResourceLocation;
import tinkers_create.machine.IAssembledMachine;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.machine.MachineTypes;
import tinkers_create.machine.PartHolder;
import tinkers_create.machine.TinkersModifierHelper;
import tinkers_create.part.PartAssembly;
import tinkers_create.registry.TCItems;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AssembledPressBlockEntity extends MechanicalPressBlockEntity implements IAssembledMachine {

    private static final String TOOL_ITEM_DATA_KEY = "TCToolItemData";

    private final PartHolder holder = new PartHolder();
    private CompoundTag toolItemData = new CompoundTag();
    private TinkersModifierHelper.PressModifierStats modifierStats =
            TinkersModifierHelper.PressModifierStats.DEFAULT;
    private double pressCycleAccumulator = 0.0;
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

    public AssembledPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    @Override
    public float getKineticSpeed() {
        float rawRpm = super.getKineticSpeed();
        float modifierMultiplier = modifierStats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= TinkersModifierHelper.LIGHTWEIGHT_RPM_THRESHOLD
                && modifierStats.lightweightLevel() > 0) {
            modifierMultiplier *= 1.0f + TinkersModifierHelper.LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL
                    * modifierStats.lightweightLevel();
        }
        return rawRpm * holder.get().speedPerRpm() * modifierMultiplier * getTraitMultipliers().rpmMultiplier();
    }

    private float getCurrentModifierSpeedMultiplier() {
        float rawRpm = super.getKineticSpeed();
        float multiplier = modifierStats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= TinkersModifierHelper.LIGHTWEIGHT_RPM_THRESHOLD
                && modifierStats.lightweightLevel() > 0) {
            multiplier *= 1.0f + TinkersModifierHelper.LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL
                    * modifierStats.lightweightLevel();
        }
        return multiplier * getTraitMultipliers().rpmMultiplier();
    }

    private ItemStack createToolItemStack() {
        ItemStack stack = new ItemStack(TCItems.ASSEMBLED_PRESS_ITEM.get());
        if (!toolItemData.isEmpty()) stack.setTag(toolItemData.copy());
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

    private List<ItemStack> applyMachineOutputModifiers(List<ItemStack> outputs) {
        if (!hasOutputModifiers()) return outputs;
        return TinkersModifierHelper.applyOutputModifiers(
                level, outputs, getEffectiveFortuneLevel(), modifierStats.autosmeltLevel());
    }

    private void spawnExtraOutput(ItemEntity origin, ItemStack stack) {
        if (level == null) return;
        ItemEntity created = new ItemEntity(level, origin.getX(), origin.getY(), origin.getZ(), stack);
        created.setDefaultPickUpDelay();
        created.setDeltaMovement(VecHelper.offsetRandomly(Vec3.ZERO, level.random, 0.05f));
        level.addFreshEntity(created);
    }

    @Override
    public boolean tryProcessInWorld(ItemEntity itemEntity, boolean simulate) {
        if (traitState.isBroken() && !tinkers_create.machine.MachineTraitEffects.isUnbreakable(cachedTraits)) return false;
        ItemStack input = itemEntity.getItem();
        Optional<PressingRecipe> recipe = getRecipe(input);
        if (recipe.isEmpty()) return false;
        if (simulate) return true;
        if (level == null || level.isClientSide) return false;

        pressingBehaviour.particleItems.add(input.copy());
        if (canProcessInBulk() || input.getCount() == 1) {
            int processedCount = Math.max(1, input.getCount());
            List<ItemStack> outputs = RecipeApplier.applyRecipeOn(level, input.copy(), recipe.get(), true);
            outputs = applyMachineOutputModifiers(outputs);
            if (outputs.isEmpty()) {
                itemEntity.discard();
                return true;
            }

            ItemStack mainOutput = outputs.remove(0);
            ItemStack advancementOutput = mainOutput.copy();
            itemEntity.setItem(mainOutput);
            for (ItemStack extra : outputs) spawnExtraOutput(itemEntity, extra);
            onItemPressed(advancementOutput);
            tinkers_create.machine.MachineTraitRuntime.onProcessFinished(
                    level, worldPosition, holder.get(), cachedTraits, traitState, getTraitMultipliers(), processedCount);
        } else {
            var traitEff = getTraitMultipliers();
            int toProcess = Math.min(input.getCount(), rollTotalProcesses(traitEff));
            List<ItemStack> outputs = RecipeApplier.applyRecipeOn(
                    level, ItemHandlerHelper.copyStackWithSize(input, toProcess), recipe.get(), true);
            outputs = applyMachineOutputModifiers(outputs);
            ItemStack advancementOutput = outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0).copy();
            for (ItemStack output : outputs) spawnExtraOutput(itemEntity, output);
            input.shrink(toProcess);
            if (input.isEmpty()) {
                itemEntity.discard();
            } else {
                itemEntity.setItem(input);
            }
            if (!advancementOutput.isEmpty()) onItemPressed(advancementOutput);
            tinkers_create.machine.MachineTraitRuntime.onProcessFinished(
                    level, worldPosition, holder.get(), cachedTraits, traitState, traitEff, toProcess);
        }
        return true;
    }

    @Override
    public boolean tryProcessOnBelt(TransportedItemStack input, List<ItemStack> outputList, boolean simulate) {
        if (traitState.isBroken() && !tinkers_create.machine.MachineTraitEffects.isUnbreakable(cachedTraits)) return false;
        Optional<PressingRecipe> recipe = getRecipe(input.stack);
        if (recipe.isEmpty()) return false;
        if (simulate) return true;

        boolean bulk = canProcessInBulk();
        var traitEff = (level != null && !level.isClientSide) ? getTraitMultipliers() : null;
        int beltProcessedCount = bulk
                ? Math.max(1, input.stack.getCount())
                : (traitEff != null ? Math.min(Math.max(1, input.stack.getCount()), rollTotalProcesses(traitEff)) : 1);
        pressingBehaviour.particleItems.add(input.stack.copy());
        List<ItemStack> outputs = RecipeApplier.applyRecipeOn(level,
                bulk ? input.stack : ItemHandlerHelper.copyStackWithSize(input.stack, beltProcessedCount),
                recipe.get(), true);
        if (!bulk && beltProcessedCount > 1) {
            input.stack.shrink(beltProcessedCount - 1);
        }
        outputs = applyMachineOutputModifiers(outputs);
        for (ItemStack created : outputs) {
            if (!created.isEmpty()) {
                onItemPressed(created.copy());
                break;
            }
        }
        if (level != null && !level.isClientSide && traitEff != null) {
            tinkers_create.machine.MachineTraitRuntime.onProcessFinished(
                    level, worldPosition, holder.get(), cachedTraits, traitState, traitEff, beltProcessedCount);
            if (traitEff.deflection()) {
                processAdjacentDepots(traitEff);
            }
        }
        outputList.addAll(outputs);
        return true;
    }

    private void processAdjacentDepots(tinkers_create.machine.MachineTraitEffects.EffectiveMultipliers traitEff) {
        if (level == null || level.isClientSide) return;
        boolean unbreakable = tinkers_create.machine.MachineTraitEffects.isUnbreakable(cachedTraits);
        boolean bulk = canProcessInBulk();
        BlockPos center = worldPosition.below(2);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (traitState.isBroken() && !unbreakable) break;
            BlockPos adjPos = center.relative(dir);
            if (!level.isLoaded(adjPos)) continue;
            if (!(level.getBlockEntity(adjPos) instanceof com.simibubi.create.content.logistics.depot.DepotBlockEntity depot)) {
                continue;
            }
            ItemStack held = depot.getHeldItem();
            if (held.isEmpty()) continue;
            Optional<PressingRecipe> adjRecipe = getRecipe(held);
            if (adjRecipe.isEmpty()) continue;

            int toProcess = bulk
                    ? Math.max(1, held.getCount())
                    : Math.min(Math.max(1, held.getCount()), rollTotalProcesses(traitEff));
            List<ItemStack> adjOutputs = RecipeApplier.applyRecipeOn(
                    level, ItemHandlerHelper.copyStackWithSize(held, toProcess), adjRecipe.get(), true);
            adjOutputs = applyMachineOutputModifiers(adjOutputs);
            for (ItemStack created : adjOutputs) {
                if (!created.isEmpty()) {
                    onItemPressed(created.copy());
                    break;
                }
            }

            held.shrink(toProcess);
            if (held.isEmpty() && !adjOutputs.isEmpty()) {
                depot.setHeldItem(adjOutputs.remove(0));
            }
            for (ItemStack extra : adjOutputs) {
                net.minecraft.world.entity.item.ItemEntity ie = new net.minecraft.world.entity.item.ItemEntity(
                        level, adjPos.getX() + 0.5, adjPos.getY() + 1.0, adjPos.getZ() + 0.5, extra);
                ie.setDefaultPickUpDelay();
                level.addFreshEntity(ie);
            }
            depot.notifyUpdate();

            tinkers_create.machine.MachineTraitRuntime.onProcessFinished(
                    level, adjPos.above(2), holder.get(), cachedTraits, traitState, traitEff, toProcess);
        }
    }

    @Override
    protected void applyBasinRecipe() {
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
        if (addedOutputs.isEmpty()) return;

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
        float baseImpact = holder.get().stressPerRpm(MachineTypes.PRESS)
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

    private int rollTotalProcesses(tinkers_create.machine.MachineTraitEffects.EffectiveMultipliers traitEff) {
        if (level == null) {
            return 1;
        }
        int total = traitEff.rollProcessCount(level.random);
        if (traitEff.extraProcessChance() > 0.0f && level.random.nextFloat() < traitEff.extraProcessChance()) {
            total += 1;
        }
        return Math.max(1, total);
    }
    private void tryExtraBasinProcess() {
        if (level == null || level.isClientSide || currentRecipe == null) {
            return;
        }
        var traitEff = getTraitMultipliers();
        int totalProcesses = rollTotalProcesses(traitEff);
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
        float impact = holder.get().stressPerRpm(MachineTypes.PRESS)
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
        MachineTooltips.addAssemblyInfo(tooltip, holder.get(), MachineTypes.PRESS, getCurrentModifierSpeedMultiplier());
        tinkers_create.machine.MachineTraitRuntime.appendDurabilityLine(tooltip, holder.get(), cachedTraits, traitState);
        tinkers_create.machine.PressModifierTooltips.add(tooltip, createToolItemStack());
        tinkers_create.machine.MachineTraitRuntime.appendStatusTooltip(tooltip, holder.get(), cachedTraits, traitState, getTraitMultipliers());
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null) {
            return;
        }
        if (!level.isClientSide) {
            traitState.tickReset(level.getGameTime());
            if (level.getGameTime() % 20 == 0) {
                if (cachedTraits.isEmpty()) cachedTraits = tinkers_create.machine.MachineTraitEffects.collectTraits(holder.get());
                int maxDur = tinkers_create.machine.MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits);
                traitState.tickPassive(level, worldPosition, cachedTraits,
                        tinkers_create.machine.MachineTraitEffects.computeMaxOverslime(maxDur, cachedTraits), level.random);
            }
        }
        if (level.isClientSide) {
            float absSpeed = Math.abs(getKineticSpeed());
            if (pressingBehaviour.running && absSpeed > 512.0f) {
                float pitch = Math.min(2.0f, 0.75f + (absSpeed / 512.0f) * 0.25f);
                level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        com.simibubi.create.AllSoundEvents.MECHANICAL_PRESS_ACTIVATION.getMainEvent(),
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.25f, pitch, false);
            }
            return;
        }
        if (!pressingBehaviour.running) {
            pressCycleAccumulator = 0.0;
            return;
        }
        float absSpeed = Math.abs(getKineticSpeed());
        if (absSpeed <= 512.0f) {
            pressCycleAccumulator = 0.0;
            return;
        }
        int cycle = com.simibubi.create.content.kinetics.press.PressingBehaviour.CYCLE;
        int halfCycle = cycle / 2;

        double cyclesPerTick = (absSpeed / 512.0 * 60.0) / cycle;
        pressCycleAccumulator += cyclesPerTick;
        int cycles = (int) Math.floor(pressCycleAccumulator);
        if (cycles >= 1) {
            pressCycleAccumulator -= cycles;
            int extraCycles = Math.min(cycles - 1, 256);
            if (extraCycles > 0) {
                boolean processedAny = runExtraPressCycles(extraCycles);
                if (!processedAny) {
                    pressCycleAccumulator = 0.0;
                }
            }
        }

        if (pressingBehaviour.runningTicks < halfCycle) {
            pressingBehaviour.prevRunningTicks = halfCycle - 1;
            pressingBehaviour.runningTicks = halfCycle;
        } else if (pressingBehaviour.runningTicks > halfCycle && pressingBehaviour.runningTicks < cycle) {
            pressingBehaviour.runningTicks = cycle;
        }
    }

    private boolean runExtraPressCycles(int maxCycles) {
        if (level == null || level.isClientSide) {
            return false;
        }
        com.simibubi.create.content.kinetics.press.PressingBehaviour.Mode mode = pressingBehaviour.mode;
        if (mode == com.simibubi.create.content.kinetics.press.PressingBehaviour.Mode.BASIN) {
            int done = 0;
            for (int i = 0; i < maxCycles; i++) {
                if (currentRecipe == null || !matchBasinRecipe(currentRecipe)) {
                    break;
                }
                applyBasinRecipe();
                done++;
            }
            return done > 0;
        }
        if (mode == com.simibubi.create.content.kinetics.press.PressingBehaviour.Mode.WORLD) {
            net.minecraft.world.phys.AABB bb = new net.minecraft.world.phys.AABB(worldPosition.below(2));
            int done = 0;
            for (int i = 0; i < maxCycles; i++) {
                boolean didOne = false;
                for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, bb)) {
                    if (itemEntity.isAlive() && !itemEntity.getItem().isEmpty()
                            && tryProcessInWorld(itemEntity, false)) {
                        didOne = true;
                        done++;
                        break;
                    }
                }
                if (!didOne) {
                    break;
                }
            }
            return done > 0;
        }
        return false;
    }

    @Override
    protected void write(CompoundTag compound, boolean clientPacket) {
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
