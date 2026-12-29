package tinkers_create.client;

import com.simibubi.create.content.logistics.depot.DepotRenderer;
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
import tinkers_create.client.book.MetalGearGuideBook;
import tinkers_create.block.gear.MaterialGearBlockEntity;
import tinkers_create.block.shaft.MaterialShaftBlockEntity;
import tinkers_create.machine.IAssembledMachine;
import tinkers_create.part.PartAssembly;
import tinkers_create.registry.TCBlockEntities;
import tinkers_create.registry.TCBlocks;
import tinkers_create.registry.TCItems;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TCClientSetup {

    private static final int WHITE = 0xFFFFFF;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MetalGearGuideBook.init();
            SimpleBlockEntityVisualizer.builder(TCBlockEntities.ASSEMBLED_PRESS.get())
                    .factory(AssembledPressVisual::new)
                    .apply();
            SimpleBlockEntityVisualizer.builder(TCBlockEntities.ASSEMBLED_MIXER.get())
                    .factory(AssembledMixerVisual::new)
                    .apply();
            SimpleBlockEntityVisualizer.builder(TCBlockEntities.ASSEMBLED_MILLSTONE.get())
                    .factory(AssembledMillstoneVisual::new)
                    .apply();
            SimpleBlockEntityVisualizer.builder(TCBlockEntities.MATERIAL_SHAFT.get())
                    .factory(MaterialShaftVisual::new)
                    .apply();
            SimpleBlockEntityVisualizer.builder(TCBlockEntities.MATERIAL_GEAR.get())
                    .factory(MaterialGearVisual::new)
                    .apply();
            SimpleBlockEntityVisualizer.builder(TCBlockEntities.ASSEMBLED_SAW.get())
                    .factory(AssembledSawVisual::new)
                    .apply();
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TCBlockEntities.ASSEMBLED_PRESS.get(), AssembledPressRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.ASSEMBLED_MIXER.get(), AssembledMixerRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.ASSEMBLED_MILLSTONE.get(), AssembledMillstoneRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.MATERIAL_SHAFT.get(), MaterialShaftRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.MATERIAL_GEAR.get(), MaterialGearRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.SEARED_BLAZE_BURNER.get(), SearedBlazeBurnerRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.HEAT_DEPOT.get(), DepotRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.ASSEMBLED_DEPLOYER.get(), AssembledDeployerRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.SEARED_BASIN.get(), SearedBasinRenderer::new);
        event.registerBlockEntityRenderer(TCBlockEntities.ASSEMBLED_SAW.get(), AssembledSawRenderer::new);
    }

    @SubscribeEvent
    public static void blockColors(RegisterColorHandlersEvent.Block event) {
        event.register(TCClientSetup::pressBlockColor, TCBlocks.ASSEMBLED_PRESS.get());
        event.register(TCClientSetup::pressBlockColor, TCBlocks.ASSEMBLED_MIXER.get());
        event.register(TCClientSetup::pressBlockColor, TCBlocks.ASSEMBLED_MILLSTONE.get());
        event.register(TCClientSetup::pressBlockColor, TCBlocks.ASSEMBLED_DEPLOYER.get());
        event.register(TCClientSetup::pressBlockColor, TCBlocks.ASSEMBLED_SAW.get());
        event.register(TCClientSetup::casingBlockColor, TCBlocks.MATERIAL_CASING.get());
        event.register(TCClientSetup::shaftBlockColor, TCBlocks.MATERIAL_SHAFT.get());
        event.register(TCClientSetup::gearBlockColor, TCBlocks.MATERIAL_GEAR.get());
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register(TCClientSetup::pressItemColor, TCItems.ASSEMBLED_PRESS_ITEM.get());
        event.register(TCClientSetup::pressItemColor, TCItems.ASSEMBLED_MIXER_ITEM.get());
        event.register(TCClientSetup::pressItemColor, TCItems.ASSEMBLED_MILLSTONE_ITEM.get());
        event.register(TCClientSetup::pressItemColor, TCItems.ASSEMBLED_DEPLOYER_ITEM.get());
        event.register(TCClientSetup::pressItemColor, TCItems.ASSEMBLED_SAW_ITEM.get());
        event.register(TCClientSetup::shaftItemColor, TCItems.MATERIAL_MIXER_HEAD.get());
        event.register(TCClientSetup::shaftItemColor, TCItems.MATERIAL_HAND.get());
        event.register(TCClientSetup::shaftItemColor, TCItems.MATERIAL_SAW.get());
        event.register(TCClientSetup::shaftItemColor, TCItems.MATERIAL_GEAR.get());
        event.register(TCClientSetup::casingItemColor, TCItems.MATERIAL_CASING.get());
        event.register(TCClientSetup::shaftItemColor, TCItems.MATERIAL_SHAFT.get());
    }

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

    private static int gearBlockColor(BlockState state, @Nullable BlockAndTintGetter level,
                                      @Nullable BlockPos pos, int tintIndex) {
        if (tintIndex != 0 || level == null || pos == null
                || !(level.getBlockEntity(pos) instanceof MaterialGearBlockEntity be)) {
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
