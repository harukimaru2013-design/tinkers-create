package tinkers_create.block.depot;

import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class HeatDepotBlockEntity extends DepotBlockEntity {

    public HeatDepotBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public HeatLevel getHeatLevelBelow() {
        if (level == null) {
            return HeatLevel.NONE;
        }
        return HeatDepotBlock.getHeatLevelBelow(level, worldPosition);
    }

    public int getBurnerLevelBelow() {
        return HeatDepotBlock.toBurnerLevel(getHeatLevelBelow());
    }

    public int getColdPowerBelow() {
        if (level == null) {
            return 0;
        }
        return HeatDepotBlock.getColdPowerBelow(level, worldPosition);
    }
}
