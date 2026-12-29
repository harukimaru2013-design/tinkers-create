package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.burner.BlazeBurnerRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import tinkers_create.block.burner.SearedBlazeBurnerBlockEntity;

public class SearedBlazeBurnerRenderer extends SafeBlockEntityRenderer<SearedBlazeBurnerBlockEntity> {

    public SearedBlazeBurnerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected void renderSafe(SearedBlazeBurnerBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource bufferSource, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        BlockState blockState = be.getBlockState();

        ms.pushPose();
        ms.translate(0.5, 0.06, 0.5);
        ms.scale(0.84f, 0.84f, 0.84f);
        ms.translate(-0.5, 0.0, -0.5);

        CachedBuffers.partial(AllPartialModels.BLAZE_CAGE, blockState)
                .light(light)
                .renderInto(ms, bufferSource.getBuffer(RenderType.cutoutMipped()));

        HeatLevel heatLevel = be.getHeatLevelForRender();
        if (heatLevel != HeatLevel.NONE) {
            float animation = be.headAnimation.getValue(partialTicks) * 0.175f;
            float horizontalAngle = AngleHelper.rad(be.getHeadAngleValue(partialTicks));
            boolean canDrawFlame = heatLevel.isAtLeast(HeatLevel.FADING);
            BlazeBurnerRenderer.renderShared(ms, null, bufferSource,
                    level, blockState, heatLevel, animation, horizontalAngle,
                    canDrawFlame, be.goggles, null, be.hashCode());
        }

        ms.popPose();
    }
}
