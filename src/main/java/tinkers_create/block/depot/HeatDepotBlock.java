package tinkers_create.block.depot;

import com.simibubi.create.content.logistics.depot.DepotBlock;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import tinkers_create.registry.TCBlockEntities;

public class HeatDepotBlock extends DepotBlock {

    public record ThermalState(boolean hasHeatDepot, boolean hasBasin, HeatLevel heatLevel, int burnerLevel, int coldPower) {
        public static final ThermalState NONE = new ThermalState(false, false, HeatLevel.NONE, 0, 0);

        public boolean isBurning() {
            return burnerLevel >= 1;
        }

        public boolean hasHeatForModifier() {
            return (hasHeatDepot || hasBasin) && burnerLevel >= 1;
        }

        public boolean hasColdForModifier() {
            return hasHeatDepot && coldPower > 0;
        }
    }

    public HeatDepotBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends DepotBlockEntity> getBlockEntityType() {
        return TCBlockEntities.HEAT_DEPOT.get();
    }

    public static HeatLevel getHeatLevelBelow(Level level, BlockPos depotPos) {
        return BlazeBurnerBlock.getHeatLevelOf(level.getBlockState(depotPos.below()));
    }

    public static int toBurnerLevel(HeatLevel heatLevel) {
        return switch (heatLevel) {
            case SEETHING -> 2;
            case KINDLED, FADING -> 1;
            default -> 0;
        };
    }

    public static int getColdPowerBelow(Level level, BlockPos depotPos) {
        Block block = level.getBlockState(depotPos.below()).getBlock();
        if (block == Blocks.BLUE_ICE) {
            return 3;
        }
        if (block == Blocks.PACKED_ICE) {
            return 2;
        }
        if (block == Blocks.ICE || block == Blocks.SNOW_BLOCK || block == Blocks.POWDER_SNOW) {
            return 1;
        }
        return 0;
    }

    public static ThermalState getThermalStateBelowMachine(Level level, BlockPos machinePos) {
        BlockPos targetPos = machinePos.below(2);
        if (!level.isLoaded(targetPos)) {
            return ThermalState.NONE;
        }
        BlockState state = level.getBlockState(targetPos);
        if (state.getBlock() instanceof HeatDepotBlock) {
            HeatLevel heat = getHeatLevelBelow(level, targetPos);
            int burnerLv = toBurnerLevel(heat);
            int cold = getColdPowerBelow(level, targetPos);
            return new ThermalState(true, false, heat, burnerLv, cold);
        }
        if (state.getBlock() instanceof BasinBlock) {
            HeatLevel heat = getHeatLevelBelow(level, targetPos);
            int burnerLv = toBurnerLevel(heat);
            return new ThermalState(false, true, heat, burnerLv, 0);
        }
        return ThermalState.NONE;
    }
}
