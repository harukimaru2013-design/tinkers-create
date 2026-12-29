package tinkers_create.block.basin;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.alloying.AlloyRecipe;
import slimeknights.tconstruct.library.recipe.alloying.IMutableAlloyTank;
import slimeknights.tconstruct.library.recipe.melting.IMeltingContainer;
import slimeknights.tconstruct.library.recipe.melting.IMeltingRecipe;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.block.mixer.AssembledMixerBlockEntity;
import tinkers_create.recipe.AlloyTemperatureRules;
import tinkers_create.recipe.SearedAlloyRecipe;
import tinkers_create.registry.TCItems;
import tinkers_create.registry.TCRecipeTypes;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class SearedBasinBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int TANK_CAPACITY = 4000;
    public static final int MAX_TEMP_KINDLED = AlloyTemperatureRules.MAX_TEMP_KINDLED;
    public static final int MAX_TEMP_SEETHING = AlloyTemperatureRules.MAX_TEMP_SEETHING;

    private final ItemStackHandler itemHandler = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            sync();
        }
    };

    private final MultiFluidTank fluidTank = new MultiFluidTank(TANK_CAPACITY);

    private final LazyOptional<IItemHandler> itemCap = LazyOptional.of(() -> itemHandler);
    private final LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> fluidTank);

    private int meltTimer = 0;
    private int meltDuration = 0;
    private int activeSlot = -1;

    public SearedBasinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public MultiFluidTank getFluidTank() {
        return fluidTank;
    }

    public HeatLevel getHeatLevel() {
        if (level == null) {
            return HeatLevel.NONE;
        }
        return BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.below()));
    }

    public int getMaxTemperature() {
        return AlloyTemperatureRules.getBurnerMaxTemperature(getHeatLevel());
    }

    private int getMixerMaxAlloyTemperature() {
        if (level == null) {
            return 0;
        }
        BlockEntity above = level.getBlockEntity(worldPosition.above(2));
        if (!(above instanceof MechanicalMixerBlockEntity mixer)) {
            return 0;
        }
        if (Math.abs(mixer.getSpeed()) <= 0.01f) {
            return 0;
        }
        if (mixer instanceof AssembledMixerBlockEntity assembled) {
            MaterialId headMat = new MaterialId(assembled.getParts().drivetrain().materialId());
            if (headMat == null || MaterialId.UNKNOWN.equals(headMat)) {
                return AlloyTemperatureRules.VANILLA_MIXER_MAX_TEMP;
            }
            ItemStack headStack = IMaterialItem.withMaterial(
                    new ItemStack(TCItems.MATERIAL_MIXER_HEAD.get()), headMat);
            MeltingSlotContainer container = new MeltingSlotContainer(headStack);
            Optional<IMeltingRecipe> opt = level.getRecipeManager()
                    .getRecipeFor(TinkerRecipeTypes.MELTING.get(), container, level);
            if (opt.isEmpty()) {
                return AlloyTemperatureRules.VANILLA_MIXER_MAX_TEMP;
            }
            return AlloyTemperatureRules.getAlloyTempCapForHeadMeltingTemp(opt.get().getTemperature(container));
        }
        return AlloyTemperatureRules.VANILLA_MIXER_MAX_TEMP;
    }

    public int getEffectiveAlloyTemperature() {
        int burnerTemp = getMaxTemperature();
        if (burnerTemp <= 0) {
            return 0;
        }
        int mixerTemp = getMixerMaxAlloyTemperature();
        if (mixerTemp <= 0) {
            return 0;
        }
        return Math.min(burnerTemp, mixerTemp);
    }

    public ItemStack insertItem(ItemStack stack) {
        return ItemHandlerHelper.insertItemStacked(itemHandler, stack, false);
    }

    public ItemStack extractLastItem() {
        for (int i = itemHandler.getSlots() - 1; i >= 0; i--) {
            ItemStack inSlot = itemHandler.getStackInSlot(i);
            if (!inSlot.isEmpty()) {
                return itemHandler.extractItem(i, inSlot.getCount(), false);
            }
        }
        return ItemStack.EMPTY;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        HeatLevel heat = getHeatLevel();
        int maxTemp = getMaxTemperature();
        if (maxTemp <= 0) {
            if (meltTimer != 0 || activeSlot != -1) {
                meltTimer = 0;
                meltDuration = 0;
                activeSlot = -1;
                sync();
            }
            return;
        }

        int foundSlot = -1;
        IMeltingRecipe foundRecipe = null;
        MeltingSlotContainer foundContainer = null;
        FluidStack foundOutput = FluidStack.EMPTY;
        int foundTemp = 0;

        for (int i = 0; i < itemHandler.getSlots(); i++) {
            ItemStack stack = itemHandler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            MeltingSlotContainer container = new MeltingSlotContainer(stack);
            Optional<IMeltingRecipe> opt = level.getRecipeManager()
                    .getRecipeFor(TinkerRecipeTypes.MELTING.get(), container, level);
            if (opt.isEmpty()) {
                continue;
            }
            IMeltingRecipe recipe = opt.get();
            int temp = recipe.getTemperature(container);
            if (temp > maxTemp) {
                continue;
            }
            FluidStack output = recipe.getOutput(container);
            if (output.isEmpty()) {
                continue;
            }
            if (fluidTank.fill(output, IFluidHandler.FluidAction.SIMULATE) < output.getAmount()) {
                continue;
            }
            foundSlot = i;
            foundRecipe = recipe;
            foundContainer = container;
            foundOutput = output;
            foundTemp = temp;
            break;
        }

        if (foundSlot < 0 || foundRecipe == null) {
            if (meltTimer != 0 || activeSlot != -1) {
                meltTimer = 0;
                meltDuration = 0;
                activeSlot = -1;
                sync();
            }
        } else {
            if (activeSlot != foundSlot) {
                activeSlot = foundSlot;
                meltTimer = 0;
                meltDuration = Math.max(10, foundRecipe.getTime(foundContainer));
                sync();
            } else if (meltDuration <= 0) {
                meltDuration = Math.max(10, foundRecipe.getTime(foundContainer));
            }

            int step = AlloyTemperatureRules.getMeltingStep(heat, foundTemp);
            meltTimer += step;

            if (meltTimer >= meltDuration) {
                fluidTank.fill(foundOutput.copy(), IFluidHandler.FluidAction.EXECUTE);
                foundRecipe.handleByproducts(foundContainer, fluidTank);
                itemHandler.extractItem(foundSlot, 1, false);
                meltTimer = 0;
                meltDuration = 0;
                activeSlot = -1;
                sync();
            } else if (level.getGameTime() % 5 == 0) {
                sync();
            }
        }

        if (fluidTank.getFluidCount() >= 2) {
            int alloyTemp = getEffectiveAlloyTemperature();
            if (alloyTemp > 0) {
                fluidTank.setCurrentAlloyTemp(alloyTemp);
                boolean performed = false;
                for (SearedAlloyRecipe recipe : level.getRecipeManager().getAllRecipesFor(TCRecipeTypes.SEARED_ALLOY.get())) {
                    if (level.getGameTime() % recipe.getDuration() == 0
                            && recipe.matches(fluidTank, level)
                            && recipe.canPerform(fluidTank)) {
                        recipe.performRecipe(fluidTank);
                        performed = true;
                        break;
                    }
                }
                if (!performed && level.getGameTime() % 4 == 0) {
                    for (AlloyRecipe recipe : level.getRecipeManager().getAllRecipesFor(TinkerRecipeTypes.ALLOYING.get())) {
                        if (recipe.getTemperature() <= alloyTemp
                                && recipe.matches(fluidTank, level)
                                && recipe.canPerform(fluidTank)) {
                            recipe.performRecipe(fluidTank);
                            performed = true;
                            break;
                        }
                    }
                }
                if (performed) {
                    triggerMixerAnimation();
                    sync();
                }
            }
        }
    }

    private void triggerMixerAnimation() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockEntity above = level.getBlockEntity(worldPosition.above(2));
        if (above instanceof MechanicalMixerBlockEntity mixer
                && Math.abs(mixer.getSpeed()) > 0.01f
                && !mixer.running) {
            mixer.startProcessingBasin();
            mixer.sendData();
        }
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(
                Component.translatable("block.tinkers_create.seared_basin").withStyle(ChatFormatting.WHITE)));

        int maxTemp = getMaxTemperature();
        if (maxTemp >= MAX_TEMP_SEETHING) {
            tooltip.add(Component.literal("  加熱: 超加熱 (3000°C)").withStyle(ChatFormatting.AQUA));
        } else if (maxTemp >= MAX_TEMP_KINDLED) {
            tooltip.add(Component.literal("  加熱: 加熱 (1500°C)").withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.literal("  加熱: なし").withStyle(ChatFormatting.GRAY));
        }

        List<FluidStack> fluids = fluidTank.getFluids();
        if (fluids.isEmpty()) {
            tooltip.add(Component.literal(String.format("  液体: 空 0 / %d mB", TANK_CAPACITY))
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else if (fluids.size() == 1) {
            FluidStack fluid = fluids.get(0);
            tooltip.add(Component.literal("  液体: ")
                    .append(fluid.getDisplayName())
                    .append(String.format(" %d / %d mB", fluid.getAmount(), TANK_CAPACITY))
                    .withStyle(ChatFormatting.YELLOW));
        } else {
            tooltip.add(Component.literal(String.format("  液体: %d / %d mB", fluidTank.getTotalAmount(), TANK_CAPACITY))
                    .withStyle(ChatFormatting.YELLOW));
            for (FluidStack fluid : fluids) {
                tooltip.add(Component.literal("    ")
                        .append(fluid.getDisplayName())
                        .append(String.format(" %d mB", fluid.getAmount()))
                        .withStyle(ChatFormatting.GOLD));
            }
        }

        if (activeSlot >= 0 && meltDuration > 0) {
            ItemStack melting = itemHandler.getStackInSlot(activeSlot);
            int pct = Math.min(100, (int) ((meltTimer * 100L) / meltDuration));
            if (!melting.isEmpty()) {
                tooltip.add(Component.literal("  溶融中: ")
                        .append(melting.getHoverName())
                        .append(" " + pct + "%")
                        .withStyle(ChatFormatting.RED));
            }
        }
        return true;
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return fluidCap.cast();
        }
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return itemCap.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCap.invalidate();
        fluidCap.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Items", itemHandler.serializeNBT());
        tag.put("Fluids", fluidTank.writeToListTag());
        tag.putInt("MeltTimer", meltTimer);
        tag.putInt("MeltDuration", meltDuration);
        tag.putInt("ActiveSlot", activeSlot);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Items")) {
            itemHandler.deserializeNBT(tag.getCompound("Items"));
        }
        if (tag.contains("Fluids", Tag.TAG_LIST)) {
            fluidTank.readFromListTag(tag.getList("Fluids", Tag.TAG_COMPOUND));
        } else if (tag.contains("Tank", Tag.TAG_COMPOUND)) {
            fluidTank.readLegacyTank(tag.getCompound("Tank"));
        }
        meltTimer = tag.getInt("MeltTimer");
        meltDuration = tag.getInt("MeltDuration");
        activeSlot = tag.getInt("ActiveSlot");
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public class MultiFluidTank implements IFluidHandler, IMutableAlloyTank {

        private final int capacity;
        private final List<FluidStack> fluids = new ArrayList<>();
        private int currentAlloyTemp = 0;

        public MultiFluidTank(int capacity) {
            this.capacity = capacity;
        }

        public void setCurrentAlloyTemp(int temp) {
            this.currentAlloyTemp = temp;
        }

        public List<FluidStack> getFluids() {
            return Collections.unmodifiableList(fluids);
        }

        public int getFluidCount() {
            return fluids.size();
        }

        public int getTotalAmount() {
            int total = 0;
            for (FluidStack f : fluids) {
                total += f.getAmount();
            }
            return total;
        }

        public int getRemainingSpace() {
            return Math.max(0, capacity - getTotalAmount());
        }

        @Override
        public int getTemperature() {
            return currentAlloyTemp;
        }

        @Override
        public int getTanks() {
            return Math.max(1, fluids.size());
        }

        @Nonnull
        @Override
        public FluidStack getFluidInTank(int tank) {
            if (tank < 0 || tank >= fluids.size()) {
                return FluidStack.EMPTY;
            }
            return fluids.get(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            return capacity;
        }

        @Override
        public boolean isFluidValid(int tank, @Nonnull FluidStack stack) {
            return true;
        }

        @Override
        public boolean canFit(FluidStack fluid, int removed) {
            return getTotalAmount() - removed + fluid.getAmount() <= capacity;
        }

        @Override
        public int fill(FluidStack resource) {
            return fill(resource, FluidAction.EXECUTE);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }
            int toFill = Math.min(resource.getAmount(), getRemainingSpace());
            if (toFill <= 0) {
                return 0;
            }
            if (action.execute()) {
                boolean merged = false;
                for (FluidStack existing : fluids) {
                    if (existing.isFluidEqual(resource)) {
                        existing.grow(toFill);
                        merged = true;
                        break;
                    }
                }
                if (!merged) {
                    FluidStack copy = resource.copy();
                    copy.setAmount(toFill);
                    fluids.add(copy);
                }
                sync();
            }
            return toFill;
        }

        @Nonnull
        @Override
        public FluidStack drain(int maxDrain, FluidStack resource) {
            if (resource.isEmpty() || maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            FluidStack req = resource.copy();
            req.setAmount(maxDrain);
            return drain(req, FluidAction.EXECUTE);
        }

        @Nonnull
        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || resource.getAmount() <= 0) {
                return FluidStack.EMPTY;
            }
            for (int i = 0; i < fluids.size(); i++) {
                FluidStack existing = fluids.get(i);
                if (existing.isFluidEqual(resource)) {
                    int drained = Math.min(existing.getAmount(), resource.getAmount());
                    FluidStack out = existing.copy();
                    out.setAmount(drained);
                    if (action.execute()) {
                        existing.shrink(drained);
                        if (existing.isEmpty()) {
                            fluids.remove(i);
                        }
                        sync();
                    }
                    return out;
                }
            }
            return FluidStack.EMPTY;
        }

        @Nonnull
        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0 || fluids.isEmpty()) {
                return FluidStack.EMPTY;
            }
            FluidStack first = fluids.get(0);
            int drained = Math.min(first.getAmount(), maxDrain);
            FluidStack out = first.copy();
            out.setAmount(drained);
            if (action.execute()) {
                first.shrink(drained);
                if (first.isEmpty()) {
                    fluids.remove(0);
                }
                sync();
            }
            return out;
        }

        public ListTag writeToListTag() {
            ListTag list = new ListTag();
            for (FluidStack f : fluids) {
                if (!f.isEmpty()) {
                    list.add(f.writeToNBT(new CompoundTag()));
                }
            }
            return list;
        }

        public void readFromListTag(ListTag list) {
            fluids.clear();
            for (int i = 0; i < list.size(); i++) {
                FluidStack f = FluidStack.loadFluidStackFromNBT(list.getCompound(i));
                if (!f.isEmpty()) {
                    fluids.add(f);
                }
            }
        }

        public void readLegacyTank(CompoundTag tankTag) {
            fluids.clear();
            FluidStack f = FluidStack.loadFluidStackFromNBT(tankTag);
            if (!f.isEmpty()) {
                fluids.add(f);
            }
        }
    }

    private record MeltingSlotContainer(ItemStack stack) implements IMeltingContainer {
        @Override
        public ItemStack getStack() {
            return stack;
        }

        @Override
        public IOreRate getOreRate() {
            return (rate, amount) -> amount;
        }
    }
}
