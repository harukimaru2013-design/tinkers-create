package tinkers_create.client;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.TinkersCreate;
import tinkers_create.block.casing.MaterialCasingBlockEntity;
import tinkers_create.block.shaft.MaterialShaftBlockEntity;
import tinkers_create.machine.IAssembledMachine;
import tinkers_create.part.PartAssembly;
import tinkers_create.registry.TCBlockEntities;
import tinkers_create.registry.TCBlocks;
import tinkers_create.registry.TCItems;

import javax.annotation.Nullable;

/** クライアント専用の登録(レンダラー・Visual・色)。 */
@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TCClientSetup {

    private static final int WHITE = 0xFFFFFF;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(TCBlockEntities.ASSEMBLED_PRESS.get())
                    .factory(AssembledPressVisual::new)
                    .apply();
            SimpleBlockEntityVisualizer.builder(TCBlockEntities.MATERIAL_SHAFT.get())
                    .factory(MaterialShaftVisual::new)
                    .apply();
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TCBlockEntities.ASSEMBLED_PRESS.get(), AssembledPressRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.MATERIAL_SHAFT.get(), MaterialShaftRenderer::new);
    }

    @SubscribeEvent
    public static void blockColors(RegisterColorHandlersEvent.Block event) {
        event.register(TCClientSetup::pressBlockColor, TCBlocks.ASSEMBLED_PRESS.get());
        event.register(TCClientSetup::casingBlockColor, TCBlocks.MATERIAL_CASING.get());
        event.register(TCClientSetup::shaftBlockColor, TCBlocks.MATERIAL_SHAFT.get());
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item event) {
        // パーツアイテムは tconstruct:material モデルローダーが素材別テクスチャ/色を担当する
        event.register(TCClientSetup::pressItemColor, TCItems.ASSEMBLED_PRESS_ITEM.get());
        event.register(TCClientSetup::casingItemColor, TCItems.MATERIAL_CASING.get());
        event.register(TCClientSetup::shaftItemColor, TCItems.MATERIAL_SHAFT.get());
    }

    // ブロック: tintindex 0=ケーシング, 1=バインド
    private static int pressBlockColor(BlockState state, @Nullable BlockAndTintGetter level,
                                       @Nullable BlockPos pos, int tintIndex) {
        if (level == null || pos == null || !(level.getBlockEntity(pos) instanceof IAssembledMachine be)) {
            return WHITE;
        }
        return switch (tintIndex) {
            case 0 -> TCMaterialColors.get(be.getParts().frame().materialId());
            case 1 -> TCMaterialColors.get(be.getParts().drivetrain().materialId());
            default -> WHITE;
        };
    }

    // アイテム(完成プレス): 3Dモデル。tintindex 0=ケーシング(FRAME), 1=中央・ポール(DRIVETRAIN), 2=ヘッド(CORE)
    private static int pressItemColor(ItemStack stack, int tintIndex) {
        PartAssembly parts = PartAssembly.readFromStack(stack);
        if (parts == null) {
            return WHITE;
        }
        return switch (tintIndex) {
            case 0 -> TCMaterialColors.get(parts.frame().materialId());
            case 1 -> TCMaterialColors.get(parts.drivetrain().materialId());
            case 2 -> TCMaterialColors.get(parts.core().materialId());
            default -> WHITE;
        };
    }

    private static int casingBlockColor(BlockState state, @Nullable BlockAndTintGetter level,
                                        @Nullable BlockPos pos, int tintIndex) {
        if (tintIndex != 0 || level == null || pos == null
                || !(level.getBlockEntity(pos) instanceof MaterialCasingBlockEntity be)) {
            return WHITE;
        }
        MaterialVariantId mat = be.getMaterial();
        return MaterialId.UNKNOWN.equals(mat) ? WHITE : TCMaterialColors.get(mat.getId());
    }

    private static int casingItemColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 0) {
            return WHITE;
        }
        MaterialVariantId mat = IMaterialItem.getMaterialFromStack(stack);
        return MaterialId.UNKNOWN.equals(mat) ? WHITE : TCMaterialColors.get(mat.getId());
    }

    private static int shaftBlockColor(BlockState state, @Nullable BlockAndTintGetter level,
                                        @Nullable BlockPos pos, int tintIndex) {
        if (tintIndex != 0 || level == null || pos == null
                || !(level.getBlockEntity(pos) instanceof MaterialShaftBlockEntity be)) {
            return WHITE;
        }
        MaterialVariantId mat = be.getMaterial();
        return MaterialId.UNKNOWN.equals(mat) ? WHITE : TCMaterialColors.get(mat.getId());
    }

    private static int shaftItemColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 0) {
            return WHITE;
        }
        MaterialVariantId mat = IMaterialItem.getMaterialFromStack(stack);
        return MaterialId.UNKNOWN.equals(mat) ? WHITE : TCMaterialColors.get(mat.getId());
    }

    private TCClientSetup() {}
}
