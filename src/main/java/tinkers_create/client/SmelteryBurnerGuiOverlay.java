package tinkers_create.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MultitankFuelModule;
import slimeknights.tconstruct.smeltery.client.screen.HeatingStructureScreen;
import tinkers_create.TinkersCreate;
import tinkers_create.block.burner.SearedBlazeBurnerBlockEntity;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SmelteryBurnerGuiOverlay {

    private static final int MAIN_W = 176;

    private static final int ERASE_X1 = 150;
    private static final int ERASE_Y1 = 13;
    private static final int ERASE_X2 = 170;
    private static final int ERASE_Y2 = 124;

    private static final int PANEL_SIZE = 80;
    private static final int INNER_PAD = 8;

    private static final float GUI_BLOCK_SCALE = 40.0f;

    private static final int COL_BORDER = 0xFF000000;
    private static final int COL_HIGHLIGHT = 0xFFFFFFFF;
    private static final int COL_BODY = 0xFFC6C6C6;
    private static final int COL_SHADOW = 0xFF555555;
    private static final int COL_SLOT_SHADOW = 0xFF373737;
    private static final int COL_SLOT_BG = 0xFF8B8B8B;

    private static final ResourceLocation TEX_FLAME =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/particle/flame.png");
    private static final ResourceLocation TEX_SOUL_FLAME =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/particle/soul_fire_flame.png");

    private static Field lastPosField;
    private static Field tankSupplierField;
    private static boolean reflectionFailed;

    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof HeatingStructureScreen screen)) {
            return;
        }
        BlockEntity tile = screen.getMenu().getTile();
        if (!(tile instanceof HeatingStructureBlockEntity heating)) {
            return;
        }
        Level level = heating.getLevel();
        if (level == null) {
            return;
        }
        SearedBlazeBurnerBlockEntity burner = findActiveBurner(level, heating.getFuelModule());
        if (burner == null) {
            return;
        }

        GuiGraphics gui = event.getGuiGraphics();
        int baseX = screen.cornerX;
        int baseY = screen.cornerY;

        int panelX1 = baseX + MAIN_W - 3;
        int panelX2 = panelX1 + PANEL_SIZE;
        int panelY1 = baseY;
        int panelY2 = baseY + PANEL_SIZE;

        PoseStack ms = gui.pose();
        ms.pushPose();
        ms.translate(0.0f, 0.0f, 100.0f);

        gui.fill(baseX + ERASE_X1, baseY + ERASE_Y1, baseX + ERASE_X2, baseY + ERASE_Y2, COL_BODY);

        drawBeveledExtensionPanel(gui, panelX1, panelY1, panelX2, panelY2);

        int innerX1 = panelX1 + INNER_PAD;
        int innerY1 = panelY1 + INNER_PAD;
        int innerX2 = panelX2 - INNER_PAD;
        int innerY2 = panelY2 - INNER_PAD;
        gui.fill(innerX1 - 1, innerY1 - 1, innerX2 + 1, innerY2 + 1, COL_SLOT_BG);
        gui.fill(innerX1 - 1, innerY1 - 1, innerX2, innerY1, COL_SLOT_SHADOW);
        gui.fill(innerX1 - 1, innerY1 - 1, innerX1, innerY2, COL_SLOT_SHADOW);
        gui.fill(innerX1, innerY2, innerX2 + 1, innerY2 + 1, COL_HIGHLIGHT);
        gui.fill(innerX2, innerY1, innerX2 + 1, innerY2 + 1, COL_HIGHLIGHT);

        ms.popPose();
        gui.flush();

        float centerX = (innerX1 + innerX2) * 0.5f;
        float centerY = (innerY1 + innerY2) * 0.5f;

        ms.pushPose();
        ms.translate(centerX, centerY, 200.0f);
        ms.scale(GUI_BLOCK_SCALE, -GUI_BLOCK_SCALE, GUI_BLOCK_SCALE);
        ms.mulPose(Axis.XP.rotationDegrees(30.0f));
        ms.mulPose(Axis.YP.rotationDegrees(45.0f));
        ms.translate(-0.5f, -0.5f, -0.5f);

        Lighting.setupFor3DItems();
        MultiBufferSource.BufferSource bufferSource = gui.bufferSource();
        HeatLevel rawHeat = burner.getHeatLevelForRender();
        HeatLevel displayHeat = rawHeat == HeatLevel.FADING ? HeatLevel.KINDLED : rawHeat;
        BlockState displayState = AllBlocks.BLAZE_BURNER.getDefaultState()
                .setValue(BlazeBurnerBlock.HEAT_LEVEL, displayHeat);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                displayState, ms, bufferSource, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY, RenderType.cutoutMipped());

        float renderTime = AnimationTickHolder.getRenderTime(level);
        if (displayHeat != HeatLevel.NONE) {
            float dx = event.getMouseX() - centerX;
            float dy = event.getMouseY() - centerY;
            float lookDepth = 45.0f + Math.abs(dy) * 0.25f;
            float horizontalAngle = (float) (Math.PI * 0.75 + Math.atan2(dx, lookDepth));

            float time = renderTime + Math.abs(burner.hashCode() % 13) * 16.0f;
            boolean active = displayHeat.isAtLeast(HeatLevel.FADING);
            float speed = active ? 64.0f : 16.0f;
            float offset = Mth.sin((float) ((time / 16.0f) % (Math.PI * 2.0))) / speed;
            float offset1 = Mth.sin((float) ((time / 16.0f + Math.PI) % (Math.PI * 2.0))) / speed;
            float offset2 = Mth.sin((float) ((time / 16.0f + Math.PI * 0.5) % (Math.PI * 2.0))) / speed;

            PartialModel blazeModel = switch (displayHeat) {
                case SEETHING -> AllPartialModels.BLAZE_SUPER_ACTIVE;
                case KINDLED, FADING -> AllPartialModels.BLAZE_ACTIVE;
                default -> AllPartialModels.BLAZE_INERT;
            };
            VertexConsumer solid = bufferSource.getBuffer(RenderType.solid());
            CachedBuffers.partial(blazeModel, displayState)
                    .translate(0.0f, offset, 0.0f)
                    .rotateCentered(horizontalAngle, Direction.UP)
                    .light(LightTexture.FULL_BRIGHT)
                    .renderInto(ms, solid);

            if (active) {
                PartialModel rods1 = displayHeat == HeatLevel.SEETHING
                        ? AllPartialModels.BLAZE_BURNER_SUPER_RODS
                        : AllPartialModels.BLAZE_BURNER_RODS;
                PartialModel rods2 = displayHeat == HeatLevel.SEETHING
                        ? AllPartialModels.BLAZE_BURNER_SUPER_RODS_2
                        : AllPartialModels.BLAZE_BURNER_RODS_2;
                float rodAngle1 = time * 0.05f;
                float rodAngle2 = -time * 0.05f;
                CachedBuffers.partial(rods1, displayState)
                        .translate(0.0f, offset1, 0.0f)
                        .rotateCentered(rodAngle1, Direction.UP)
                        .light(LightTexture.FULL_BRIGHT)
                        .renderInto(ms, solid);
                CachedBuffers.partial(rods2, displayState)
                        .translate(0.0f, offset2, 0.0f)
                        .rotateCentered(rodAngle2, Direction.UP)
                        .light(LightTexture.FULL_BRIGHT)
                        .renderInto(ms, solid);
            }
        }

        bufferSource.endBatch();
        Lighting.setupForFlatItems();
        ms.popPose();

        if (displayHeat.isAtLeast(HeatLevel.FADING)) {
            ResourceLocation particleTex = displayHeat == HeatLevel.SEETHING ? TEX_SOUL_FLAME : TEX_FLAME;
            drawGuiFlameParticles(gui, particleTex, innerX1, innerY1, innerX2, innerY2, renderTime);
        }
    }

    private static void drawGuiFlameParticles(GuiGraphics gui, ResourceLocation texture,
                                              int x1, int y1, int x2, int y2, float renderTime) {
        PoseStack ms = gui.pose();
        ms.pushPose();
        ms.translate(0.0f, 0.0f, 300.0f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        float width = x2 - x1;
        float height = y2 - y1;
        int count = 6;
        for (int i = 0; i < count; i++) {
            float period = 28.0f + (i % 3) * 8.0f;
            float phase = (renderTime + i * 11.7f) / period;
            float progress = phase - Mth.floor(phase);

            float baseX = x1 + width * (0.28f + ((i * 37) % 100) / 100.0f * 0.44f);
            float sway = Mth.sin(renderTime * 0.12f + i * 2.1f) * 3.0f;
            float startY = y2 - 18.0f;
            float endY = y1 + 4.0f;
            float py = Mth.lerp(progress, startY, endY);
            float px = baseX + sway;

            float alpha = progress < 0.15f ? progress / 0.15f : 1.0f - (progress - 0.15f) / 0.85f;
            int size = Math.max(4, Math.round(7.0f * (1.0f - progress * 0.45f)));

            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, Mth.clamp(alpha, 0.0f, 1.0f));
            gui.blit(texture, Math.round(px - size * 0.5f), Math.round(py - size * 0.5f),
                    size, size, 0, 0, 8, 8, 8, 8);
        }

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
        ms.popPose();
    }

    private static void drawBeveledExtensionPanel(GuiGraphics gui, int x1, int y1, int x2, int y2) {
        gui.fill(x1 - 1, y1 + 1, x2 - 1, y2 - 1, COL_BODY);

        gui.fill(x1, y1, x2 - 1, y1 + 1, COL_BORDER);
        gui.fill(x1, y1 + 1, x2 - 2, y1 + 3, COL_HIGHLIGHT);

        gui.fill(x2 - 3, y1 + 3, x2 - 1, y2 - 1, COL_SHADOW);
        gui.fill(x2 - 1, y1 + 1, x2, y2 - 1, COL_BORDER);

        gui.fill(x1, y2 - 3, x2 - 1, y2 - 1, COL_SHADOW);
        gui.fill(x1, y2 - 1, x2 - 1, y2, COL_BORDER);

        gui.fill(x2 - 2, y1 + 1, x2 - 1, y1 + 2, COL_BODY);
        gui.fill(x2 - 2, y1 + 2, x2 - 1, y1 + 3, COL_SHADOW);
        gui.fill(x2 - 1, y1, x2, y1 + 1, 0x00000000);
        gui.fill(x2 - 1, y2 - 1, x2, y2, 0x00000000);

        gui.fill(x1, y2 - 3, x1 + 3, y2, COL_SHADOW);
        gui.fill(x1 + 2, y2 - 1, x1 + 3, y2, COL_BORDER);
    }

    @SuppressWarnings("unchecked")
    private static SearedBlazeBurnerBlockEntity findActiveBurner(Level level, MultitankFuelModule fuelModule) {
        if (reflectionFailed || fuelModule == null) {
            return null;
        }
        try {
            if (lastPosField == null) {
                lastPosField = MultitankFuelModule.class.getDeclaredField("lastPos");
                lastPosField.setAccessible(true);
            }
            if (tankSupplierField == null) {
                tankSupplierField = MultitankFuelModule.class.getDeclaredField("tankSupplier");
                tankSupplierField.setAccessible(true);
            }

            Object lastPosObj = lastPosField.get(fuelModule);
            if (lastPosObj instanceof BlockPos lastPos && level.isLoaded(lastPos)) {
                BlockEntity be = level.getBlockEntity(lastPos);
                if (be instanceof SearedBlazeBurnerBlockEntity burner) {
                    return burner;
                }
            }

            Object supplierObj = tankSupplierField.get(fuelModule);
            if (supplierObj instanceof Supplier<?> supplier) {
                List<BlockPos> positions = (List<BlockPos>) supplier.get();
                if (positions != null) {
                    for (BlockPos pos : positions) {
                        if (pos != null && level.isLoaded(pos)) {
                            BlockEntity be = level.getBlockEntity(pos);
                            if (be instanceof SearedBlazeBurnerBlockEntity burner) {
                                return burner;
                            }
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException e) {
            reflectionFailed = true;
        }
        return null;
    }

    private SmelteryBurnerGuiOverlay() {}
}
