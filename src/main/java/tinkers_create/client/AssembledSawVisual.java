package tinkers_create.client;

import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import tinkers_create.block.saw.AssembledSawBlockEntity;

public class AssembledSawVisual extends SingleAxisRotatingVisual<AssembledSawBlockEntity> {

    private int lastColor = -1;
    private final boolean isInfinity;

    public AssembledSawVisual(VisualizationContext context, AssembledSawBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(
                selectShaftModel(blockEntity)));
        this.isInfinity = InfinityModelHooks.isInfinityMaterial(blockEntity.getParts().drivetrain().materialId());
        if (SawBlock.isHorizontal(blockEntity.getBlockState())) {
            Direction back = blockEntity.getBlockState().getValue(SawBlock.FACING).getOpposite();
            rotatingModel.rotateToFace(Direction.UP, back).setChanged();
        }
        updateColor();
        if (isInfinity) {
            rotatingModel.light(LightTexture.FULL_BRIGHT).setChanged();
        }
    }

    private static dev.engine_room.flywheel.lib.model.baked.PartialModel selectShaftModel(AssembledSawBlockEntity be) {
        boolean inf = InfinityModelHooks.isInfinityMaterial(be.getParts().drivetrain().materialId());
        if (SawBlock.isHorizontal(be.getBlockState())) {
            return inf ? InfinityModelHooks.getShaftHalfInfinityPartial() : TCPartialModels.MATERIAL_SHAFT_HALF;
        }
        return inf ? InfinityModelHooks.getShaftInfinityPartial() : TCPartialModels.MATERIAL_SHAFT;
    }

    @Override
    public void update(float pt) {
        super.update(pt);
        if (SawBlock.isHorizontal(blockEntity.getBlockState())) {
            Direction back = blockEntity.getBlockState().getValue(SawBlock.FACING).getOpposite();
            rotatingModel.rotateToFace(Direction.UP, back).setChanged();
        }
        updateColor();
    }

    @Override
    public void updateLight(float partialTick) {
        if (isInfinity) {
            rotatingModel.light(LightTexture.FULL_BRIGHT).setChanged();
        } else {
            super.updateLight(partialTick);
        }
    }

    private void updateColor() {
        var driveMat = blockEntity.getParts().drivetrain().materialId();
        int rgb = isInfinity ? 0xFFFFFF : TCMaterialColors.get(driveMat);
        if (rgb != lastColor) {
            lastColor = rgb;
            rotatingModel.colorRgb(rgb).setChanged();
        }
    }
}
