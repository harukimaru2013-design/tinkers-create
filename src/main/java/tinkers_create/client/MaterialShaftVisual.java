package tinkers_create.client;

import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import tinkers_create.block.shaft.MaterialShaftBlockEntity;

/** Flywheel使用時の素材別シャフト描画。 */
public class MaterialShaftVisual extends SingleAxisRotatingVisual<MaterialShaftBlockEntity> {

    private int lastColor = -1;

    public MaterialShaftVisual(VisualizationContext context, MaterialShaftBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(TCPartialModels.MATERIAL_SHAFT));
        updateColor();
    }

    @Override
    public void update(float pt) {
        super.update(pt);
        updateColor();
    }

    private void updateColor() {
        int rgb = TCMaterialColors.get(blockEntity.getMaterial().getId());
        if (rgb != lastColor) {
            lastColor = rgb;
            rotatingModel.colorRgb(rgb).setChanged();
        }
    }
}
