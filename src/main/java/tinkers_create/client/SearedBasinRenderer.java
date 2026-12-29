package tinkers_create.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.joml.Matrix4f;
import tinkers_create.block.basin.SearedBasinBlockEntity;

import java.util.List;

public class SearedBasinRenderer implements BlockEntityRenderer<SearedBasinBlockEntity> {

    public SearedBasinRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SearedBasinBlockEntity be, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int light, int overlay) {
        List<FluidStack> fluids = be.getFluidTank().getFluids();
        float fluidHeight = 2.0f / 16.0f;
        if (!fluids.isEmpty()) {
            float y = 2.0f / 16.0f;
            float maxFluidHeight = 14.0f / 16.0f;
            for (FluidStack fluid : fluids) {
                if (fluid.isEmpty()) {
                    continue;
                }
                float slice = (fluid.getAmount() / (float) SearedBasinBlockEntity.TANK_CAPACITY) * (12.0f / 16.0f);
                y = Math.min(maxFluidHeight, y + slice);
                renderFluidSurface(poseStack, buffer, fluid, y, light);
            }
            fluidHeight = y;
        }

        int drawn = 0;
        for (int i = 0; i < be.getItemHandler().getSlots(); i++) {
            ItemStack stack = be.getItemHandler().getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            int col = drawn % 3;
            int row = (drawn / 3) % 3;
            float x = (4.5f + col * 3.5f) / 16.0f;
            float z = (4.5f + row * 3.5f) / 16.0f;
            float y = Math.max(fluidHeight, 3.0f / 16.0f) + 0.04f;

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            poseStack.scale(0.28f, 0.28f, 0.28f);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack, ItemDisplayContext.FIXED, light, overlay, poseStack, buffer, be.getLevel(), i);
            poseStack.popPose();
            drawn++;
        }
    }

    private static void renderFluidSurface(PoseStack poseStack, MultiBufferSource buffer,
                                           FluidStack fluid, float y, int light) {
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
        ResourceLocation stillTex = ext.getStillTexture(fluid);
        if (stillTex == null) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(stillTex);
        int color = ext.getTintColor(fluid);
        int a = (color >> 24) & 0xFF;
        if (a == 0) a = 255;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        VertexConsumer vc = buffer.getBuffer(RenderType.translucent());
        Matrix4f m = poseStack.last().pose();
        float min = 2.0f / 16.0f;
        float max = 14.0f / 16.0f;
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        vc.vertex(m, min, y, max).color(r, g, b, a).uv(u0, v1).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, max, y, max).color(r, g, b, a).uv(u1, v1).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, max, y, min).color(r, g, b, a).uv(u1, v0).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, min, y, min).color(r, g, b, a).uv(u0, v0).uv2(light).normal(0, 1, 0).endVertex();
    }
}
