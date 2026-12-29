package tinkers_create.block.deployer;

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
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

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class AssembledDeployerBlockEntity extends DeployerBlockEntity implements IAssembledMachine {

    private static final String TOOL_ITEM_DATA_KEY = "ToolItemData";

    private final PartHolder holder = new PartHolder();
    private final MachineTraitEffects.TraitState traitState = new MachineTraitEffects.TraitState();
    private CompoundTag toolItemData = new CompoundTag();
    private TinkersModifierHelper.PressModifierStats modifierStats = TinkersModifierHelper.PressModifierStats.DEFAULT;
    private Map<ResourceLocation, Integer> cachedTraits = Collections.emptyMap();

    public AssembledDeployerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        tinkers_create.machine.MachineTraitRuntime.syncOverslimeFromStack(stack, holder.get(), cachedTraits, traitState);
    }

    @Override
    public void writeToStack(ItemStack stack) {
        if (!toolItemData.isEmpty()) {
            stack.setTag(toolItemData.copy());
        }
        IAssembledMachine.super.writeToStack(stack);
        tinkers_create.machine.MachineTraitRuntime.writeOverslimeToStack(stack, traitState);
    }

    private ItemStack createToolItemStack() {
        ItemStack stack = new ItemStack(TCItems.ASSEMBLED_DEPLOYER_ITEM.get());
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

    protected MachineTraitEffects.EffectiveMultipliers getTraitMultipliers() {
        if (cachedTraits.isEmpty()) {
            cachedTraits = MachineTraitRuntime.mergeToolModifiers(
                MachineTraitEffects.collectTraits(holder.get()), createToolItemStack());
        }
        float rawRpm = super.getSpeed();
        float baseImpact = holder.get().stressPerRpm(MachineTypes.DEPLOYER)
                * modifierStats.stressImpactMultiplier();
        float currentSu = Math.abs(rawRpm)
                * TinkersModifierHelper.baseRpmMultiplier(holder.get(), modifierStats, rawRpm)
                * baseImpact;
        boolean hasFilter = filtering != null && !filtering.getFilter().isEmpty();
        int maxDur = MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits);
        return MachineTraitEffects.evaluate(
                cachedTraits,
                new MachineTraitEffects.RuntimeContext(
                        level, worldPosition, rawRpm, currentSu,
                        hasFilter, false, MachineTraitEffects.isMetalStack(heldItem),
                        heldItem.getCount(), traitState, maxDur));
    }

    @Override
    protected int getTimerSpeed() {
        int base = super.getTimerSpeed();
        if (base <= 0) {
            return base;
        }
        float rawRpm = super.getSpeed();
        var traitEff = getTraitMultipliers();
        float mult = TinkersModifierHelper.baseRpmMultiplier(holder.get(), modifierStats, rawRpm)
                * traitEff.rpmMultiplier();
        return Math.max(1, Math.round(base * mult));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        traitState.tickReset(level.getGameTime());
        if (level.getGameTime() % 20 == 0) {
            if (cachedTraits.isEmpty()) {
                cachedTraits = MachineTraitEffects.collectTraits(holder.get());
            }
            int maxDur = MachineTraitEffects.computeMaxDurability(holder.get(), cachedTraits);
            traitState.tickPassive(level, worldPosition, cachedTraits,
                    MachineTraitEffects.computeMaxOverslime(maxDur, cachedTraits), level.random);
        }
    }

    @Override
    protected void activate() {
        if (traitState.isBroken() && !MachineTraitEffects.isUnbreakable(cachedTraits)) {
            return;
        }
        super.activate();
        if (level != null && !level.isClientSide) {
            var traitEff = getTraitMultipliers();
            MachineTraitRuntime.onProcessFinished(
                    level, worldPosition, holder.get(), cachedTraits, traitState, traitEff, 1);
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
        float impact = holder.get().stressPerRpm(MachineTypes.DEPLOYER)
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
        MachineTooltips.addAssemblyInfo(tooltip, holder.get(), MachineTypes.DEPLOYER, getCurrentModifierSpeedMultiplier());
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
        cachedTraits = MachineTraitRuntime.mergeToolModifiers(MachineTraitEffects.collectTraits(holder.get()), createToolItemStack());
    }
}
