package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import tinkers_create.block.press.AssembledPressBlockEntity;
import tinkers_create.part.PartAssembly;

/** シャフトの描画と、Flywheel非対応時のヘッド/ポール描画。 */
public class AssembledPressRenderer extends KineticBlockEntityRenderer<AssembledPressBlockEntity> {

    public AssembledPressRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(AssembledPressBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(AssembledPressBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffer, int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);

        // Flywheel が有効なら Visual 側が描画するので、ここでは何もしない
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        BlockState state = be.getBlockState();
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        PressingBehaviour behaviour = be.getPressingBehaviour();
        float offset = behaviour.getRenderedHeadOffset(partialTicks) * behaviour.mode.headOffset;
        PartAssembly parts = be.getParts();

        draw(TCPartialModels.HEAD, state, facing, offset, light, ms, buffer,
                TCMaterialColors.get(parts.core().materialId()));
        draw(TCPartialModels.POLE, state, facing, offset, light, ms, buffer,
                TCMaterialColors.get(parts.drivetrain().materialId()));
    }

    private static void draw(PartialModel model, BlockState state, Direction facing, float offset,
                             int light, PoseStack ms, MultiBufferSource buffer, int rgb) {
        SuperByteBuffer buf = CachedBuffers.partialFacing(model, state, facing);
        buf.translate(0.0f, -offset, 0.0f);
        buf.light(light);
        buf.color(0xFF000000 | rgb);
        buf.renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }

    @Override
    protected BlockState getRenderedBlockState(AssembledPressBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
