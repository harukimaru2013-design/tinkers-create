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

/**
 * CreateのMechanicalPressBlockEntityを継承した、TiC modifier対応プレス。
 * パーツ構成に加え、TiC ToolStackのNBTを保持してmodifierの効果を設置後も維持する。
 */
public class AssembledPressBlockEntity extends MechanicalPressBlockEntity implements IAssembledMachine {

    private static final String TOOL_ITEM_DATA_KEY = "TCToolItemData";

    private final PartHolder holder = new PartHolder();
    /** 元のブロックアイテムのtag全体。TCPartsとTiCのmodifier/stat NBTを含む。 */
    private CompoundTag toolItemData = new CompoundTag();
    private TinkersModifierHelper.PressModifierStats modifierStats =
            TinkersModifierHelper.PressModifierStats.DEFAULT;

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
        this.setChanged();
        this.sendData();
    }

    @Override
    public void initFromStack(ItemStack stack) {
        IAssembledMachine.super.initFromStack(stack);
        toolItemData = stack.hasTag() ? stack.getTag().copy() : new CompoundTag();
        refreshModifierStats();
        this.setChanged();
        this.sendData();
    }

    @Override
    public void writeToStack(ItemStack stack) {
        if (!toolItemData.isEmpty()) {
            stack.setTag(toolItemData.copy());
        }
        // ブロックエンティティの現在値を優先してパーツNBTを書き戻す。
        holder.get().writeToStack(stack);
    }

    @Override
    public float getKineticSpeed() {
        // super.getKineticSpeed() is the real Create RPM. Use it for the 128 RPM threshold
        // before applying FRAME/CORE and modifier multipliers.
        float rawRpm = super.getKineticSpeed();
        float modifierMultiplier = modifierStats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= TinkersModifierHelper.LIGHTWEIGHT_RPM_THRESHOLD
                && modifierStats.lightweightLevel() > 0) {
            modifierMultiplier *= 1.0f + TinkersModifierHelper.LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL
                    * modifierStats.lightweightLevel();
        }
        return rawRpm * holder.get().speedPerRpm() * modifierMultiplier;
    }

    private float getCurrentModifierSpeedMultiplier() {
        float rawRpm = super.getKineticSpeed();
        float multiplier = modifierStats.miningSpeedMultiplier();
        if (Math.abs(rawRpm) >= TinkersModifierHelper.LIGHTWEIGHT_RPM_THRESHOLD
                && modifierStats.lightweightLevel() > 0) {
            multiplier *= 1.0f + TinkersModifierHelper.LIGHTWEIGHT_PRESS_SPEED_PER_LEVEL
                    * modifierStats.lightweightLevel();
        }
        return multiplier;
    }

    private ItemStack createToolItemStack() {
        ItemStack stack = new ItemStack(TCItems.ASSEMBLED_PRESS_ITEM.get());
        if (!toolItemData.isEmpty()) stack.setTag(toolItemData.copy());
        return stack;
    }

    public int getEffectiveFortuneLevel() {
        return Math.max(holder.get().fortuneLevel(), modifierStats.fortuneLevel());
    }

    private boolean hasOutputModifiers() {
        return getEffectiveFortuneLevel() > 0 || modifierStats.autosmeltLevel() > 0;
    }

    private List<ItemStack> applyMachineOutputModifiers(List<ItemStack> outputs) {
        if (!hasOutputModifiers()) return outputs;
        return TinkersModifierHelper.applyOutputModifiers(
                level, outputs, getEffectiveFortuneLevel(), modifierStats.autosmeltLevel());
    }

    private void spawnExtraOutput(ItemEntity origin, ItemStack stack) {
        ItemEntity created = new ItemEntity(level, origin.getX(), origin.getY(), origin.getZ(), stack);
        created.setDefaultPickUpDelay();
        created.setDeltaMovement(VecHelper.offsetRandomly(Vec3.ZERO, level.random, 0.05f));
        level.addFreshEntity(created);
    }

    /**
     * Create's normal item-on-ground pressing path, with Fortune/Autosmelt applied to the
     * rolled outputs before they replace/spawn the item entities.
     */
    @Override
    public boolean tryProcessInWorld(ItemEntity itemEntity, boolean simulate) {
        ItemStack input = itemEntity.getItem();
        Optional<PressingRecipe> recipe = getRecipe(input);
        if (recipe.isEmpty()) return false;
        if (simulate) return true;
        if (level == null || level.isClientSide) return false;

        pressingBehaviour.particleItems.add(input.copy());
        if (canProcessInBulk() || input.getCount() == 1) {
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
        } else {
            List<ItemStack> outputs = RecipeApplier.applyRecipeOn(
                    level, ItemHandlerHelper.copyStackWithSize(input, 1), recipe.get(), true);
            outputs = applyMachineOutputModifiers(outputs);
            ItemStack advancementOutput = outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0).copy();
            for (ItemStack output : outputs) spawnExtraOutput(itemEntity, output);
            input.shrink(1);
            if (input.isEmpty()) {
                itemEntity.discard();
            } else {
                itemEntity.setItem(input);
            }
            if (!advancementOutput.isEmpty()) onItemPressed(advancementOutput);
        }
        return true;
    }

    /** Apply Fortune/Autosmelt to recipes processed on Create belts as well. */
    @Override
    public boolean tryProcessOnBelt(TransportedItemStack input, List<ItemStack> outputList, boolean simulate) {
        Optional<PressingRecipe> recipe = getRecipe(input.stack);
        if (recipe.isEmpty()) return false;
        if (simulate) return true;

        pressingBehaviour.particleItems.add(input.stack.copy());
        List<ItemStack> outputs = RecipeApplier.applyRecipeOn(level,
                canProcessInBulk() ? input.stack : ItemHandlerHelper.copyStackWithSize(input.stack, 1),
                recipe.get(), true);
        outputs = applyMachineOutputModifiers(outputs);
        for (ItemStack created : outputs) {
            if (!created.isEmpty()) {
                onItemPressed(created.copy());
                break;
            }
        }
        outputList.addAll(outputs);
        return true;
    }

    /**
     * For a standard downward-facing Create Basin, transform newly created item outputs after
     * Create has consumed ingredients. Side-facing basins use Create's private overflow buffer;
     * that path needs a dedicated mixin and is intentionally not modified here.
     */
    @Override
    protected void applyBasinRecipe() {
        if (level == null || level.isClientSide || !hasOutputModifiers()) {
            super.applyBasinRecipe();
            return;
        }

        Optional<BasinBlockEntity> basinOptional = getBasin();
        if (basinOptional.isEmpty()) {
            super.applyBasinRecipe();
            return;
        }
        BasinBlockEntity basin = basinOptional.get();
        if (basin.getBlockState().getValue(BasinBlock.FACING) != Direction.DOWN) {
            super.applyBasinRecipe();
            return;
        }

        SmartInventory outputInventory = basin.getOutputInventory();
        ItemStack[] before = new ItemStack[outputInventory.getSlots()];
        for (int slot = 0; slot < before.length; slot++) {
            before[slot] = outputInventory.getStackInSlot(slot).copy();
        }

        super.applyBasinRecipe();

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

        // Restore old basin contents, then insert the transformed new outputs without losing overflow.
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

    /**
     * Createの「インパクト」(SU/RPM)を返す。
     * FRAME/DRIVETRAINの素材倍率に、TiCの耐久値由来Stress Impact倍率を適用する。
     * Createのネットワーク側が |RPM| を掛けて合計SUを計算するため、ここではRPMを掛けない。
     */
    @Override
    public float calculateStressApplied() {
        float impact = holder.get().stressPerRpm(MachineTypes.PRESS)
                * modifierStats.stressImpactMultiplier();
        this.lastStressApplied = impact;
        return impact;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.empty());
        MachineTooltips.addAssemblyInfo(tooltip, holder.get(), MachineTypes.PRESS, getCurrentModifierSpeedMultiplier());
        // 設置済みブロックでも、アイテム時と同じプレス専用 modifier 効果を表示する。
        tinkers_create.machine.PressModifierTooltips.add(tooltip, createToolItemStack());
        return true;
    }

    @Override
    protected void write(CompoundTag compound, boolean clientPacket) {
        super.write(compound, clientPacket);
        holder.write(compound);
        compound.put(TOOL_ITEM_DATA_KEY, toolItemData.copy());
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        super.read(compound, clientPacket);
        boolean changed = holder.read(compound);
        toolItemData = compound.contains(TOOL_ITEM_DATA_KEY)
                ? compound.getCompound(TOOL_ITEM_DATA_KEY).copy()
                : new CompoundTag();
        refreshModifierStats();
        // クライアントでパーツが変わったときだけチャンクを再描画する(BlockColorの再計算のため)
        if (changed && clientPacket && level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    /** Cache TiC stat and modifier values from the stack NBT saved on the block entity. */
    private void refreshModifierStats() {
        modifierStats = TinkersModifierHelper.getPressModifierStats(createToolItemStack());
    }

}
