package tinkers_create.block.saw;

import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.items.ItemHandlerHelper;
import tinkers_create.block.casing.MaterialCasingBlockEntity;
import tinkers_create.machine.IAssembledMachine;
import tinkers_create.machine.MachineTooltips;
import tinkers_create.machine.MachineTraitEffects;
import tinkers_create.machine.MachineTraitRuntime;
import tinkers_create.machine.MachineTypes;
import tinkers_create.machine.PartHolder;
import tinkers_create.machine.PressModifierTooltips;
import tinkers_create.machine.TinkersModifierHelper;
import tinkers_create.part.PartAssembly;
import tinkers_create.registry.TCItems;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class AssembledSawBlockEntity extends SawBlockEntity implements IAssembledMachine {

    private static final String TOOL_ITEM_DATA_KEY = "ToolItemData";

    private final PartHolder holder = new PartHolder();
    private final MachineTraitEffects.TraitState traitState = new MachineTraitEffects.TraitState();
    private CompoundTag toolItemData = new CompoundTag();
    private TinkersModifierHelper.PressModifierStats modifierStats = TinkersModifierHelper.PressModifierStats.DEFAULT;
    private Map<ResourceLocation, Integer> cachedTraits = Collections.emptyMap();

    public AssembledSawBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public PartAssembly getParts() {
        return holder.get();
    }

    @Override
    public void setParts(PartAssembly parts) {
        holder.set(parts);
        refreshModifierStats();
        if (level != null && level.isClientSide()) {
            requestModelDataUpdate();
        }
        setChanged();
        sendData();
    }

    @Override
    public Map<ResourceLocation, Integer> getCachedTraits() {
        return cachedTraits;
    }

    public MachineTraitEffects.TraitState getTraitState() {
        return traitState;
    }

    @Override
    public void initFromStack(ItemStack stack) {
        IAssembledMachine.super.initFromStack(stack);
        CompoundTag tag = stack.getTag();
        toolItemData = tag != null ? tag.copy() : new CompoundTag();
        refreshModifierStats();
        MachineTraitRuntime.syncOverslimeFromStack(stack, holder.get(), cachedTraits, traitState);
        setChanged();
        sendData();
    }

    @Override
    public void writeToStack(ItemStack stack) {
        if (!toolItemData.isEmpty()) {
            stack.setTag(toolItemData.copy());
        }
        IAssembledMachine.super.writeToStack(stack);
        MachineTraitRuntime.writeOverslimeToStack(stack, traitState);
    }

    private ItemStack createToolItemStack() {
        ItemStack stack = new ItemStack(TCItems.ASSEMBLED_SAW_ITEM.get());
        if (!toolItemData.isEmpty()) {
            stack.setTag(toolItemData.copy());
        }
        return stack;
    }

    @Override
    public ModelData getModelData() {
        boolean inf = PartAssembly.isInfinityMaterial(holder.get().frame().materialId());
        return ModelData.builder().with(MaterialCasingBlockEntity.IS_INFINITY, inf).build();
    }

    public float getEffectiveSpeedMultiplier() {
        return holder.get().speedPerRpm() * getCurrentModifierSpeedMultiplier();
    }

    public int getEffectiveFortuneLevel() {
        return Math.max(holder.get().fortuneLevel(), modifierStats.fortuneLevel())
                + cachedTraits.getOrDefault(MachineTraitEffects.LOOTING, 0)
                + getTraitMultipliers().bonusFortune();
    }

    private boolean hasOutputModifiers() {
        return getEffectiveFortuneLevel() > 0 || modifierStats.autosmeltLevel() > 0;
    }

    protected MachineTraitEffects.EffectiveMultipliers getTraitMultipliers() {
        if (cachedTraits.isEmpty()) {
            cachedTraits = MachineTraitRuntime.mergeToolModifiers(
                    MachineTraitEffects.collectTraits(holder.get()), createToolItemStack());
        }
        float rawRpm = super.getSpeed();
        float baseImpact = holder.get().stressPerRpm(MachineTypes.SAW)
                * modifierStats.stressImpactMultiplier();
        float currentSu = Math.abs(rawRpm)
                * TinkersModifierHelper.baseRpmMultiplier(holder.get(), modifierStats, rawRpm)
                * baseImpact;
        FilteringBehaviour filtering = getBehaviour(FilteringBehaviour.TYPE);
        boolean hasFilter = filtering != null && !filtering.getFilter().isEmpty();
        ItemStack currentInput = inventory != null ? inventory.getStackInSlot(0) : ItemStack.EMPTY;
        int maxDur = MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits);
        return MachineTraitEffects.evaluate(
                cachedTraits,
                new MachineTraitEffects.RuntimeContext(
                        level, worldPosition, rawRpm, currentSu,
                        hasFilter, false, MachineTraitEffects.isMetalStack(currentInput),
                        currentInput.getCount(), traitState, maxDur));
    }

    @Override
    protected float getBreakSpeed() {
        return super.getBreakSpeed() * getEffectiveSpeedMultiplier();
    }

    @Override
    protected boolean shouldRun() {
        if (traitState.isBroken() && !MachineTraitEffects.isUnbreakable(cachedTraits)) {
            return false;
        }
        return super.shouldRun();
    }

    @Override
    protected boolean canProcess() {
        if (traitState.isBroken() && !MachineTraitEffects.isUnbreakable(cachedTraits)) {
            return false;
        }
        return super.canProcess();
    }

    @Override
    public void tick() {
        boolean isServer = level != null && !level.isClientSide;
        boolean prevApplied = inventory != null && inventory.appliedRecipe;
        boolean checkOutput = isServer && inventory != null && !prevApplied && hasOutputModifiers();
        ItemStack[] before = null;
        if (checkOutput) {
            before = new ItemStack[inventory.getSlots()];
            for (int i = 0; i < before.length; i++) {
                before[i] = inventory.getStackInSlot(i).copy();
            }
        }

        if (isServer && inventory != null && !inventory.appliedRecipe
                && inventory.remainingTime > 0 && super.getSpeed() != 0) {
            float speedMult = getEffectiveSpeedMultiplier();
            if (speedMult > 1.0f) {
                float extra = (Math.abs(super.getSpeed()) / 24.0f) * (speedMult - 1.0f);
                inventory.remainingTime = Math.max(0.0f, inventory.remainingTime - extra);
            }
        }

        super.tick();

        if (!isServer) {
            return;
        }

        traitState.tickReset(level.getGameTime());
        if (level.getGameTime() % 20 == 0) {
            if (cachedTraits.isEmpty()) {
                cachedTraits = MachineTraitRuntime.mergeToolModifiers(
                        MachineTraitEffects.collectTraits(holder.get()), createToolItemStack());
            }
            int maxDur = MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits);
            traitState.tickPassive(level, worldPosition, cachedTraits,
                    MachineTraitEffects.computeMaxOverslime(maxDur, cachedTraits), level.random);
        }

        if (inventory != null && !prevApplied && inventory.appliedRecipe) {
            if (before != null) {
                applyOutputModifierDelta(before);
            }
            var traitEff = getTraitMultipliers();
            MachineTraitRuntime.onProcessFinished(
                    level, worldPosition, holder.get(), cachedTraits, traitState, traitEff, 1);
            traitState.onProcessComplete(level.getGameTime());
        }
    }

    private void applyOutputModifierDelta(ItemStack[] before) {
        List<ItemStack> added = new ArrayList<>();
        for (int i = 1; i < before.length; i++) {
            ItemStack current = inventory.getStackInSlot(i).copy();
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
        for (int i = 1; i < before.length; i++) {
            inventory.setStackInSlot(i, before[i].copy());
        }
        List<ItemStack> transformed = TinkersModifierHelper.applyOutputModifiers(
                level, added, getEffectiveFortuneLevel(), modifierStats.autosmeltLevel());
        for (ItemStack stack : transformed) {
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory, stack, false);
            if (!remainder.isEmpty()) {
                Block.popResource(level, worldPosition, remainder);
            }
        }
        setChanged();
        sendData();
    }

    @Override
    public void dropItemFromCutTree(BlockPos pos, ItemStack stack) {
        if (level == null || level.isClientSide || stack.isEmpty()) {
            super.dropItemFromCutTree(pos, stack);
            return;
        }
        if (hasOutputModifiers()) {
            List<ItemStack> modified = TinkersModifierHelper.applyOutputModifiers(
                    level, List.of(stack), getEffectiveFortuneLevel(), modifierStats.autosmeltLevel());
            for (ItemStack out : modified) {
                super.dropItemFromCutTree(pos, out);
            }
            return;
        }
        super.dropItemFromCutTree(pos, stack);
    }

    @Override
    public void onBlockBroken(BlockState stateToBreak) {
        super.onBlockBroken(stateToBreak);
        if (level != null && !level.isClientSide) {
            var traitEff = getTraitMultipliers();
            MachineTraitRuntime.onProcessFinished(
                    level, worldPosition, holder.get(), cachedTraits, traitState, traitEff, 1);
            traitState.onProcessComplete(level.getGameTime());
        }
    }

    @Override
    public boolean shouldEmitSpectralLight() {
        if (cachedTraits.isEmpty()) {
            cachedTraits = MachineTraitEffects.collectTraits(holder.get());
        }
        return cachedTraits.getOrDefault(MachineTraitEffects.SPECTRAL, 0) > 0
                && Math.abs(super.getSpeed()) > 0.01f;
    }

    @Override
    public float calculateStressApplied() {
        float rawRpm = super.getSpeed();
        var traitEff = getTraitMultipliers();
        float effectiveRpmMult = TinkersModifierHelper.baseRpmMultiplier(holder.get(), modifierStats, rawRpm)
                * traitEff.rpmMultiplier();
        float impact = holder.get().stressPerRpm(MachineTypes.SAW)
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
        MachineTooltips.addAssemblyInfo(tooltip, holder.get(), MachineTypes.SAW, getCurrentModifierSpeedMultiplier());
        MachineTraitRuntime.appendDurabilityLine(tooltip, holder.get(), cachedTraits, traitState);
        PressModifierTooltips.add(tooltip, createToolItemStack());
        MachineTraitRuntime.appendStatusTooltip(tooltip, holder.get(), cachedTraits, traitState, getTraitMultipliers());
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

    private float getCurrentModifierSpeedMultiplier() {
        float rawRpm = super.getSpeed();
        float multiplier = modifierStats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= TinkersModifierHelper.LIGHTWEIGHT_RPM_THRESHOLD
                && modifierStats.lightweightLevel() > 0) {
            multiplier *= 1.0f + TinkersModifierHelper.LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL
                    * modifierStats.lightweightLevel();
        }
        return multiplier * getTraitMultipliers().rpmMultiplier();
    }

    private void refreshModifierStats() {
        modifierStats = TinkersModifierHelper.getPressModifierStats(createToolItemStack());
        cachedTraits = MachineTraitRuntime.mergeToolModifiers(
                MachineTraitEffects.collectTraits(holder.get()), createToolItemStack());
    }
}
