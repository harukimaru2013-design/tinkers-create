package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import tinkers_create.block.shaft.MaterialShaftBlockEntity;

/** Flywheel非対応時の素材別シャフト描画。 */
public class MaterialShaftRenderer extends KineticBlockEntityRenderer<MaterialShaftBlockEntity> {

    public MaterialShaftRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(MaterialShaftBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffer, int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }
        BlockState state = be.getBlockState();
        SuperByteBuffer buf = CachedBuffers.block(state);
        standardKineticRotationTransform(buf, be, light);
        buf.color(0xFF000000 | TCMaterialColors.get(be.getMaterial().getId()));
        buf.renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }
}
