package tinkers_create.client;

import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.client.renderer.LightTexture;
import tinkers_create.block.millstone.AssembledMillstoneBlockEntity;

public class AssembledMillstoneVisual extends SingleAxisRotatingVisual<AssembledMillstoneBlockEntity> {

    private int lastColor = -1;
    private final boolean isInfinity;

    public AssembledMillstoneVisual(VisualizationContext context, AssembledMillstoneBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(
                InfinityModelHooks.isInfinityMaterial(blockEntity.getParts().drivetrain().materialId())
                        ? InfinityModelHooks.getMillstoneInnerInfinityPartial()
                        : TCPartialModels.MILLSTONE_INNER));
        this.isInfinity = InfinityModelHooks.isInfinityMaterial(blockEntity.getParts().drivetrain().materialId());
        if (isInfinity) {
            rotatingModel.colorRgb(0xFFFFFF).light(LightTexture.FULL_BRIGHT).setChanged();
            lastColor = 0xFFFFFF;
        }
        updateAppearance();
    }

    @Override
    public void update(float pt) {
        updateAppearance();
    }

    @Override
    public void updateLight(float partialTick) {
        if (isInfinity) {
            rotatingModel.light(LightTexture.FULL_BRIGHT).setChanged();
        } else {
            super.updateLight(partialTick);
        }
    }

    private void updateAppearance() {
        var driveMat = blockEntity.getParts().drivetrain().materialId();
        int rgb = isInfinity ? 0xFFFFFF : TCMaterialColors.get(driveMat);
        if (rgb != lastColor) {
            lastColor = rgb;
            rotatingModel.colorRgb(rgb);
        }
        float effectiveGearSpeed = blockEntity.getSpeed() * blockEntity.getEffectiveSpeedMultiplier();
        rotatingModel.setup(blockEntity, effectiveGearSpeed).setChanged();
    }
}
