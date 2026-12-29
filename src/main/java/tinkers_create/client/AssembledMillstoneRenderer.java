package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import tinkers_create.block.millstone.AssembledMillstoneBlockEntity;

public class AssembledMillstoneRenderer extends KineticBlockEntityRenderer<AssembledMillstoneBlockEntity> {

    public AssembledMillstoneRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(AssembledMillstoneBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffer, int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }
        BlockState state = be.getBlockState();
        var driveMat = be.getParts().drivetrain().materialId();
        boolean isInfinity = InfinityModelHooks.isInfinityMaterial(driveMat);
        SuperByteBuffer cog = CachedBuffers.partial(
                isInfinity ? InfinityModelHooks.getMillstoneInnerInfinityPartial() : TCPartialModels.MILLSTONE_INNER,
                state);
        float time = net.createmod.catnip.animation.AnimationTickHolder.getRenderTime(be.getLevel());
        float effectiveGearSpeed = be.getSpeed() * be.getEffectiveSpeedMultiplier();
        float cogAngle = ((time * effectiveGearSpeed * 3.0f / 10.0f) % 360.0f) / 180.0f * (float) Math.PI;
        kineticRotationTransform(cog, be, getRotationAxisOf(be), cogAngle, isInfinity ? LightTexture.FULL_BRIGHT : light);
        cog.color(isInfinity ? 0xFFFFFFFF : (0xFF000000 | TCMaterialColors.get(driveMat)));
        cog.renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }
}
