package tinkers_create.block.press;

import net.minecraft.world.level.BlockGetter;
import tinkers_create.machine.IAssembledMachine;
import tinkers_create.registry.TCBlockEntities;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import java.util.List;

import javax.annotation.Nullable;

public class AssembledPressBlock extends MechanicalPressBlock {

    public AssembledPressBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide()) {
            return;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IAssembledMachine machine) {
            machine.initFromStack(stack);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof IAssembledMachine machine) {
            machine.writeToStack(stack);
        }
        return stack;
    }

    @Override
    @SuppressWarnings("deprecation")
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof IAssembledMachine machine) {
            for (ItemStack stack : drops) {
                if (stack.getItem() == machineItem()) {
                    machine.writeToStack(stack);
                }
            }
        }
        return drops;
    }

    private net.minecraft.world.item.Item machineItem() {
        return tinkers_create.registry.TCItems.ASSEMBLED_PRESS_ITEM.get();
    }

    @Override
    public Class<MechanicalPressBlockEntity> getBlockEntityClass() {
        return MechanicalPressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalPressBlockEntity> getBlockEntityType() {
        return TCBlockEntities.ASSEMBLED_PRESS.get();
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IAssembledMachine machine && machine.shouldEmitSpectralLight()) {
            return 15;
        }
        return super.getLightEmission(state, level, pos);
    }
}
