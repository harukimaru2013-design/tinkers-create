package tinkers_create.client;

import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.client.renderer.LightTexture;
import tinkers_create.block.shaft.MaterialShaftBlockEntity;

public class MaterialShaftVisual extends SingleAxisRotatingVisual<MaterialShaftBlockEntity> {

    private int lastColor = -1;
    private final boolean isInfinity;

    public MaterialShaftVisual(VisualizationContext context, MaterialShaftBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(
                InfinityModelHooks.isInfinityMaterial(blockEntity.getMaterial().getId())
                        ? InfinityModelHooks.getShaftInfinityPartial()
                        : TCPartialModels.MATERIAL_SHAFT));
        this.isInfinity = InfinityModelHooks.isInfinityMaterial(blockEntity.getMaterial().getId());
        updateColor();
        if (isInfinity) {
            rotatingModel.light(LightTexture.FULL_BRIGHT).setChanged();
        }
    }

    @Override
    public void update(float pt) {
        super.update(pt);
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
        var matId = blockEntity.getMaterial().getId();
        int rgb = isInfinity ? 0xFFFFFF : TCMaterialColors.get(matId);
        if (rgb != lastColor) {
            lastColor = rgb;
            rotatingModel.colorRgb(rgb).setChanged();
        }
    }
}
