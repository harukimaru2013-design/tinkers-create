package tinkers_create.block.millstone;

import com.simibubi.create.content.kinetics.millstone.MillstoneBlock;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import tinkers_create.machine.IAssembledMachine;
import tinkers_create.registry.TCBlockEntities;
import tinkers_create.registry.TCItems;

import javax.annotation.Nullable;
import java.util.List;

public class AssembledMillstoneBlock extends MillstoneBlock {

    public AssembledMillstoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty()) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                var cap = be.getCapability(ForgeCapabilities.ITEM_HANDLER);
                if (cap.isPresent()) {
                    ItemStack remainder = cap.orElseThrow(IllegalStateException::new).insertItem(0, held, false);
                    if (remainder.getCount() < held.getCount()) {
                        if (!player.isCreative()) {
                            player.setItemInHand(hand, remainder);
                        }
                        return InteractionResult.CONSUME;
                    }
                }
            }
            return InteractionResult.PASS;
        }
        return super.use(state, level, pos, player, hand, hit);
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

    private Item machineItem() {
        return TCItems.ASSEMBLED_MILLSTONE_ITEM.get();
    }

    @Override
    public Class<MillstoneBlockEntity> getBlockEntityClass() {
        return MillstoneBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MillstoneBlockEntity> getBlockEntityType() {
        return TCBlockEntities.ASSEMBLED_MILLSTONE.get();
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
