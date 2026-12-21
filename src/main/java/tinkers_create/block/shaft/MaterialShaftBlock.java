package tinkers_create.block.shaft;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.registry.TCBlockEntities;

import javax.annotation.Nullable;

/**
 * Create の Shaft を継承した素材別シャフトブロック。
 * 通常の Create シャフトとして設置・回転伝達できる。
 */
public class MaterialShaftBlock extends ShaftBlock {

    public MaterialShaftBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return TCBlockEntities.MATERIAL_SHAFT.get();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof MaterialShaftBlockEntity be) {
            be.setMaterial(IMaterialItem.getMaterialFromStack(stack));
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof MaterialShaftBlockEntity be) {
            MaterialVariantId mat = be.getMaterial();
            if (!MaterialId.UNKNOWN.equals(mat)) {
                return IMaterialItem.withMaterial(stack, mat);
            }
        }
        return stack;
    }
}
