package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import tinkers_create.block.deployer.AssembledDeployerBlockEntity;
import tinkers_create.part.PartAssembly;

import static com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE;
import static com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING;

public class AssembledDeployerRenderer extends DeployerRenderer {

    public AssembledDeployerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(DeployerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(DeployerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        renderItem(be, partialTicks, ms, buffer, light, overlay);
        FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
        renderComponents(be, partialTicks, ms, buffer, light, overlay);
    }

    @Override
    protected void renderComponents(DeployerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                    int light, int overlay) {
        if (!(be instanceof AssembledDeployerBlockEntity assembled)) {
            super.renderComponents(be, partialTicks, ms, buffer, light, overlay);
            return;
        }

        VertexConsumer vb = buffer.getBuffer(RenderType.solid());
        BlockState blockState = be.getBlockState();
        PartAssembly parts = assembled.getParts();

        boolean coreInf = InfinityModelHooks.isInfinityMaterial(parts.core().materialId());
        boolean driveInf = InfinityModelHooks.isInfinityMaterial(parts.drivetrain().materialId());

        int driveColor = driveInf ? 0xFFFFFF : TCMaterialColors.get(parts.drivetrain().materialId());
        int coreColor = coreInf ? 0xFFFFFF : TCMaterialColors.get(parts.core().materialId());
        int driveLight = driveInf ? LightTexture.FULL_BRIGHT : light;
        int coreLight = coreInf ? LightTexture.FULL_BRIGHT : light;

        Direction.Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float angle = ((time * be.getSpeed() * 3.0f / 10.0f) % 360.0f) / 180.0f * (float) Math.PI;
        if (driveInf) {
            Direction axisDir = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
            SuperByteBuffer shaftBuf = CachedBuffers.partialFacingVertical(
                    InfinityModelHooks.getShaftInfinityPartial(), blockState, axisDir);
            KineticBlockEntityRenderer.kineticRotationTransform(shaftBuf, be, axis, angle, LightTexture.FULL_BRIGHT);
            shaftBuf.color(0xFFFFFFFF);
            shaftBuf.renderInto(ms, vb);
        } else {
            SuperByteBuffer shaftBuf = CachedBuffers.block(getRenderedBlockState(be));
            KineticBlockEntityRenderer.kineticRotationTransform(shaftBuf, be, axis, angle, light);
            shaftBuf.color(0xFF000000 | driveColor);
            shaftBuf.renderInto(ms, vb);
        }

        Vec3 offset = getHandOffset(be, partialTicks, blockState);

        SuperByteBuffer pole = CachedBuffers.partial(driveInf ? InfinityModelHooks.getDeployerPoleInfinityPartial() : TCPartialModels.DEPLOYER_POLE, blockState);
        transformPart(pole.translate(offset.x, offset.y, offset.z), blockState, true)
                .light(driveLight)
                .color(0xFF000000 | driveColor)
                .renderInto(ms, vb);

        PartialModel handModel = selectHandModel(be.getHandPose(), coreInf);
        SuperByteBuffer hand = CachedBuffers.partial(handModel, blockState);
        transformPart(hand.translate(offset.x, offset.y, offset.z), blockState, false)
                .light(coreLight)
                .color(0xFF000000 | coreColor)
                .renderInto(ms, vb);
    }

    private static PartialModel selectHandModel(PartialModel createPose, boolean coreInf) {
        if (createPose == AllPartialModels.DEPLOYER_HAND_PUNCHING) {
            return coreInf ? InfinityModelHooks.getDeployerHandPunchingInfinityPartial() : TCPartialModels.DEPLOYER_HAND_PUNCHING;
        }
        if (createPose == AllPartialModels.DEPLOYER_HAND_HOLDING) {
            return coreInf ? InfinityModelHooks.getDeployerHandHoldingInfinityPartial() : TCPartialModels.DEPLOYER_HAND_HOLDING;
        }
        return coreInf ? InfinityModelHooks.getDeployerHandPointingInfinityPartial() : TCPartialModels.DEPLOYER_HAND_POINTING;
    }

    private static SuperByteBuffer transformPart(SuperByteBuffer buffer, BlockState deployerState, boolean axisDirectionMatters) {
        Direction facing = deployerState.getValue(FACING);

        float yRot = AngleHelper.horizontalAngle(facing);
        float xRot = facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0;
        float zRot = axisDirectionMatters
                && (deployerState.getValue(AXIS_ALONG_FIRST_COORDINATE) ^ facing.getAxis() == Direction.Axis.Z)
                ? 90 : 0;

        buffer.rotateCentered((float) (yRot / 180.0 * Math.PI), Direction.UP);
        buffer.rotateCentered((float) (xRot / 180.0 * Math.PI), Direction.EAST);
        buffer.rotateCentered((float) (zRot / 180.0 * Math.PI), Direction.SOUTH);
        return buffer;
    }
}
