package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import tinkers_create.block.press.AssembledPressBlockEntity;
import tinkers_create.part.PartAssembly;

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
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        BlockState state = be.getBlockState();
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        PressingBehaviour behaviour = be.getPressingBehaviour();
        float offset = behaviour.getRenderedHeadOffset(partialTicks) * behaviour.mode.headOffset;
        PartAssembly parts = be.getParts();

        boolean coreInf = InfinityModelHooks.isInfinityMaterial(parts.core().materialId());
        boolean driveInf = InfinityModelHooks.isInfinityMaterial(parts.drivetrain().materialId());

        Direction.Axis axis = getRotationAxisOf(be);
        float time = net.createmod.catnip.animation.AnimationTickHolder.getRenderTime(be.getLevel());
        float effectiveAngle = ((time * be.getKineticSpeed() * 3.0f / 10.0f) % 360.0f) / 180.0f * (float) Math.PI;
        if (driveInf) {
            Direction axisDir = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
            SuperByteBuffer shaftBuf = CachedBuffers.partialFacingVertical(
                    InfinityModelHooks.getShaftInfinityPartial(), state, axisDir);
            kineticRotationTransform(shaftBuf, be, axis, effectiveAngle, LightTexture.FULL_BRIGHT);
            shaftBuf.color(0xFFFFFFFF);
            shaftBuf.renderInto(ms, buffer.getBuffer(RenderType.solid()));
        } else {
            SuperByteBuffer shaftBuf = CachedBuffers.block(getRenderedBlockState(be));
            kineticRotationTransform(shaftBuf, be, axis, effectiveAngle, light);
            shaftBuf.renderInto(ms, buffer.getBuffer(RenderType.solid()));
        }

        draw(coreInf ? InfinityModelHooks.getPressHeadInfinityPartial() : TCPartialModels.HEAD,
                state, facing, offset,
                coreInf ? LightTexture.FULL_BRIGHT : light, ms, buffer,
                coreInf ? 0xFFFFFF : TCMaterialColors.get(parts.core().materialId()));
        draw(driveInf ? InfinityModelHooks.getPressPoleInfinityPartial() : TCPartialModels.POLE,
                state, facing, offset,
                driveInf ? LightTexture.FULL_BRIGHT : light, ms, buffer,
                driveInf ? 0xFFFFFF : TCMaterialColors.get(parts.drivetrain().materialId()));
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
