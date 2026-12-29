package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import tinkers_create.block.saw.AssembledSawBlockEntity;
import tinkers_create.part.PartAssembly;

public class AssembledSawRenderer extends SawRenderer {

    private static final ResourceLocation INF_SAW_ACTIVE =
            ResourceLocation.fromNamespaceAndPath("tinkers_create", "block/assembled_saw_blade_infinity_active");
    private static final ResourceLocation INF_SAW_STATIC =
            ResourceLocation.fromNamespaceAndPath("tinkers_create", "block/assembled_saw_blade_infinity_static");

    public AssembledSawRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(SawBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        renderBlade(be, ms, buffer, light);
        renderItems(be, partialTicks, ms, buffer, light, overlay);
        FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }
        renderShaft(be, ms, buffer, light, overlay);
    }

    @Override
    protected void renderBlade(SawBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light) {
        if (!(be instanceof AssembledSawBlockEntity assembled)) {
            super.renderBlade(be, ms, buffer, light);
            return;
        }
        BlockState blockState = be.getBlockState();
        float speed = be.getSpeed();
        PartAssembly parts = assembled.getParts();
        boolean coreInf = InfinityModelHooks.isInfinityMaterial(parts.core().materialId());
        if (coreInf) {
            renderInfinityBlade(be, blockState, speed, ms, buffer);
            return;
        }

        int coreColor = TCMaterialColors.get(parts.core().materialId());
        PartialModel partial;
        boolean rotate = false;
        if (SawBlock.isHorizontal(blockState)) {
            if (speed > 0) {
                partial = AllPartialModels.SAW_BLADE_HORIZONTAL_ACTIVE;
            } else if (speed < 0) {
                partial = AllPartialModels.SAW_BLADE_HORIZONTAL_REVERSED;
            } else {
                partial = AllPartialModels.SAW_BLADE_HORIZONTAL_INACTIVE;
            }
        } else {
            if (speed > 0) {
                partial = AllPartialModels.SAW_BLADE_VERTICAL_ACTIVE;
            } else if (speed < 0) {
                partial = AllPartialModels.SAW_BLADE_VERTICAL_REVERSED;
            } else {
                partial = AllPartialModels.SAW_BLADE_VERTICAL_INACTIVE;
            }
            if (blockState.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE)) {
                rotate = true;
            }
        }

        SuperByteBuffer superBuffer = CachedBuffers.partialFacing(partial, blockState);
        if (rotate) {
            superBuffer.rotateCentered(AngleHelper.rad(90.0), Direction.UP);
        }
        superBuffer.color(coreColor)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }

    private void renderInfinityBlade(SawBlockEntity be, BlockState state, float speed,
                                     PoseStack ms, MultiBufferSource buffer) {
        boolean horizontal = SawBlock.isHorizontal(state);
        boolean active = Math.abs(speed) > 0.01f;
        boolean reversed = speed < 0.0f;
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(active ? INF_SAW_ACTIVE : INF_SAW_STATIC);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));

        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);

        Direction facing = state.getValue(SawBlock.FACING);
        if (horizontal) {
            ms.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing)));
        } else {
            if (state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE)) {
                ms.mulPose(Axis.YP.rotationDegrees(90.0f));
            }
            float xRot = facing == Direction.UP ? -90.0f : 90.0f;
            ms.mulPose(Axis.XP.rotationDegrees(xRot));
        }
        ms.translate(-0.5, -0.5, -0.5);

        float x1 = horizontal ? 1.0f / 16.0f : 0.0f;
        float x2 = horizontal ? 15.0f / 16.0f : 1.0f;
        float z1 = 11.0f / 16.0f;
        float z2 = horizontal ? 18.0f / 16.0f : 19.0f / 16.0f;
        float y = 8.0f / 16.0f;

        float u1 = sprite.getU(horizontal ? 1.0 : 0.0);
        float u2 = sprite.getU(horizontal ? 15.0 : 16.0);
        float v1 = sprite.getV(horizontal ? 9.0 : 8.0);
        float v2 = sprite.getV(16.0);
        if (reversed) {
            float tmp = u1;
            u1 = u2;
            u2 = tmp;
        }

        PoseStack.Pose pose = ms.last();
        Matrix4f mat = pose.pose();
        Matrix3f norm = pose.normal();

        vertex(vc, mat, norm, x1, y, z2, u2, v1, 0, 1, 0);
        vertex(vc, mat, norm, x2, y, z2, u1, v1, 0, 1, 0);
        vertex(vc, mat, norm, x2, y, z1, u1, v2, 0, 1, 0);
        vertex(vc, mat, norm, x1, y, z1, u2, v2, 0, 1, 0);

        ms.popPose();
    }

    private static void vertex(VertexConsumer vc, Matrix4f mat, Matrix3f norm,
                               float x, float y, float z, float u, float v,
                               float nx, float ny, float nz) {
        vc.vertex(mat, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(norm, nx, ny, nz)
                .endVertex();
    }

    @Override
    protected void renderShaft(SawBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (!(be instanceof AssembledSawBlockEntity assembled)) {
            super.renderShaft(be, ms, buffer, light, overlay);
            return;
        }
        PartAssembly parts = assembled.getParts();
        boolean driveInf = InfinityModelHooks.isInfinityMaterial(parts.drivetrain().materialId());
        int driveColor = driveInf ? 0xFFFFFF : TCMaterialColors.get(parts.drivetrain().materialId());
        int driveLight = driveInf ? LightTexture.FULL_BRIGHT : light;
        BlockState blockState = be.getBlockState();
        Direction.Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float angle = ((time * be.getSpeed() * 3.0f / 10.0f) % 360.0f) / 180.0f * (float) Math.PI;

        boolean horizontal = SawBlock.isHorizontal(blockState);
        PartialModel model = horizontal
                ? (driveInf ? InfinityModelHooks.getShaftHalfInfinityPartial() : TCPartialModels.MATERIAL_SHAFT_HALF)
                : (driveInf ? InfinityModelHooks.getShaftInfinityPartial() : TCPartialModels.MATERIAL_SHAFT);

        Direction faceDir = horizontal
                ? blockState.getValue(SawBlock.FACING).getOpposite()
                : Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);

        SuperByteBuffer shaftBuf = CachedBuffers.partialFacingVertical(model, blockState, faceDir);
        KineticBlockEntityRenderer.kineticRotationTransform(shaftBuf, be, axis, angle, driveLight);
        shaftBuf.color(0xFF000000 | driveColor);
        shaftBuf.renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }
}
