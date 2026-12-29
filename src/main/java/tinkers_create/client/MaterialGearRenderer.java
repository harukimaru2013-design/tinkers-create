package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import tinkers_create.block.gear.MaterialGearBlockEntity;

public class MaterialGearRenderer extends KineticBlockEntityRenderer<MaterialGearBlockEntity> {

    public MaterialGearRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(MaterialGearBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffer, int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }
        BlockState state = be.getBlockState();
        var matId = be.getMaterial().getId();
        boolean isInfinity = InfinityModelHooks.isInfinityMaterial(matId);
        int argb = isInfinity ? 0xFFFFFFFF : (0xFF000000 | TCMaterialColors.get(matId));
        Direction facing = Direction.fromAxisAndDirection(getRotationAxisOf(be), Direction.AxisDirection.POSITIVE);
        VertexConsumer vc = buffer.getBuffer(RenderType.solid());

        SuperByteBuffer buf = CachedBuffers.partialFacingVertical(
                isInfinity ? InfinityModelHooks.getGearInfinityPartial() : TCPartialModels.MATERIAL_GEAR,
                state,
                facing);
        standardKineticRotationTransform(buf, be, light);
        if (isInfinity) {
            buf.light(LightTexture.FULL_BRIGHT);
        }
        buf.color(argb);
        buf.renderInto(ms, vc);

    }
}
