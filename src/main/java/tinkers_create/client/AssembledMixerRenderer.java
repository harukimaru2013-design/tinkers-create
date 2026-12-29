package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import tinkers_create.block.mixer.AssembledMixerBlockEntity;
import tinkers_create.part.PartAssembly;

public class AssembledMixerRenderer extends KineticBlockEntityRenderer<AssembledMixerBlockEntity> {

    public AssembledMixerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(AssembledMixerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(AssembledMixerBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffer, int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        BlockState blockState = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());

        PartAssembly parts = be.getParts();
        boolean coreInf = InfinityModelHooks.isInfinityMaterial(parts.core().materialId());
        boolean driveInf = InfinityModelHooks.isInfinityMaterial(parts.drivetrain().materialId());

        float renderedHeadOffset = be.getRenderedHeadOffset(partialTicks);
        float speed = be.getRenderedHeadRotationSpeed(partialTicks);
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float effectiveGearSpeed = be.getSpeed() * be.getEffectiveSpeedMultiplier();
        float cogAngle = ((time * effectiveGearSpeed * 3.0f / 10.0f) % 360.0f) / 180.0f * (float) Math.PI;

        SuperByteBuffer cogBuffer = CachedBuffers.partial(
                coreInf ? InfinityModelHooks.getMixerCogInfinityPartial() : TCPartialModels.MIXER_COG,
                blockState);
        kineticRotationTransform(cogBuffer, be, getRotationAxisOf(be), cogAngle, coreInf ? LightTexture.FULL_BRIGHT : light);
        cogBuffer.color(coreInf ? 0xFFFFFFFF : (0xFF000000 | TCMaterialColors.get(parts.core().materialId())))
                .renderInto(ms, vb);
        float angle = (time * speed * 6.0f / 10.0f) % 360.0f;
        angle = angle / 180.0f * (float) Math.PI;

        SuperByteBuffer poleRender = CachedBuffers.partial(
                coreInf ? InfinityModelHooks.getMixerPoleInfinityPartial() : TCPartialModels.MIXER_POLE,
                blockState);
        poleRender.translate(0.0f, -renderedHeadOffset, 0.0f)
                .light(coreInf ? LightTexture.FULL_BRIGHT : light)
                .color(coreInf ? 0xFFFFFFFF : (0xFF000000 | TCMaterialColors.get(parts.core().materialId())))
                .renderInto(ms, vb);

        VertexConsumer vbHead = driveInf ? vb : buffer.getBuffer(RenderType.cutoutMipped());
        SuperByteBuffer headRender = CachedBuffers.partial(
                driveInf ? InfinityModelHooks.getMixerHeadInfinityPartial() : TCPartialModels.MIXER_HEAD,
                blockState);
        headRender.rotateCentered(angle, Direction.UP)
                .translate(0.0f, -renderedHeadOffset, 0.0f)
                .light(driveInf ? LightTexture.FULL_BRIGHT : light)
                .color(driveInf ? 0xFFFFFFFF : (0xFF000000 | TCMaterialColors.get(parts.drivetrain().materialId())))
                .renderInto(ms, vbHead);
    }

    @Override
    protected BlockState getRenderedBlockState(AssembledMixerBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
