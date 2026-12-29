package tinkers_create.block.burner;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import tinkers_create.registry.TCFluids;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SearedBlazeBurnerBlockEntity extends BlazeBurnerBlockEntity {

    private static final int VIRTUAL_TANK_CAPACITY = 4000;
    private final LazyOptional<IFluidHandler> fuelTankCapability;

    public SearedBlazeBurnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.fuelTankCapability = LazyOptional.of(VirtualBurnerFuelHandler::new);
    }

    public float getHeadAngleValue(float partialTicks) {
        return headAngle.getValue(partialTicks);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return fuelTankCapability.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fuelTankCapability.invalidate();
    }

    private Fluid getVirtualFuelFluid() {
        HeatLevel heat = getHeatLevelFromBlock();
        if (heat == HeatLevel.SEETHING) {
            return TCFluids.SUPERHEATED_FUEL.get();
        }
        if (heat == HeatLevel.KINDLED || heat == HeatLevel.FADING) {
            return TCFluids.HEATED_FUEL.get();
        }
        return Fluids.EMPTY;
    }

    private final class VirtualBurnerFuelHandler implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tank) {
            if (tank != 0) {
                return FluidStack.EMPTY;
            }
            Fluid fluid = getVirtualFuelFluid();
            if (fluid == Fluids.EMPTY) {
                return FluidStack.EMPTY;
            }
            return new FluidStack(fluid, VIRTUAL_TANK_CAPACITY);
        }

        @Override
        public int getTankCapacity(int tank) {
            return VIRTUAL_TANK_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return FluidStack.EMPTY;
            }
            Fluid fluid = getVirtualFuelFluid();
            if (fluid == Fluids.EMPTY || !resource.getFluid().isSame(fluid)) {
                return FluidStack.EMPTY;
            }
            return new FluidStack(fluid, Math.min(resource.getAmount(), VIRTUAL_TANK_CAPACITY));
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            Fluid fluid = getVirtualFuelFluid();
            if (fluid == Fluids.EMPTY) {
                return FluidStack.EMPTY;
            }
            return new FluidStack(fluid, Math.min(maxDrain, VIRTUAL_TANK_CAPACITY));
        }
    }
}
