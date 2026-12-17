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

/**
 * Create の MechanicalPressBlock をほぼそのまま継承。
 * 変更点は BlockEntity の差し替えと、設置時にアイテムNBTのパーツ構成を
 * BlockEntity へ引き継ぐ setPlacedBy のみ。
 * 当たり判定・設置方向ロジック等は親クラス(HorizontalKineticBlock)のものをそのまま使う。
 */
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

    /** 中クリック(ピックブロック)で取るアイテムにも、パーツ構成を引き継ぐ */
    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof IAssembledMachine machine) {
            machine.writeToStack(stack);
        }
        return stack;
    }

    /** 破壊ドロップにもTiC modifierのNBTを引き継ぐ。 */
    @Override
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

    /**
     * 親は IBE<MechanicalPressBlockEntity> を実装しているため、戻り値は Class<MechanicalPressBlockEntity> で
     * なければならない(ジェネリクスは不変なので Class<AssembledPressBlockEntity> では型が合わない)。
     * AssembledPressBlockEntity は MechanicalPressBlockEntity のサブクラスなので、
     * IBE#getBlockEntity() 等の instanceof 判定はそのまま通る。
     */
    @Override
    public Class<MechanicalPressBlockEntity> getBlockEntityClass() {
        return MechanicalPressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalPressBlockEntity> getBlockEntityType() {
        return TCBlockEntities.ASSEMBLED_PRESS.get();
    }
}
