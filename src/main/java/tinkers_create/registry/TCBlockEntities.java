package tinkers_create.registry;

import tinkers_create.TinkersCreate;
import tinkers_create.block.basin.SearedBasinBlockEntity;
import tinkers_create.block.basin.SearedBasinBlockEntity;
import tinkers_create.block.burner.SearedBlazeBurnerBlockEntity;
import tinkers_create.block.casing.MaterialCasingBlockEntity;
import tinkers_create.block.deployer.AssembledDeployerBlockEntity;
import tinkers_create.block.depot.HeatDepotBlockEntity;
import tinkers_create.block.gear.MaterialGearBlockEntity;
import tinkers_create.block.millstone.AssembledMillstoneBlockEntity;
import tinkers_create.block.mixer.AssembledMixerBlockEntity;
import tinkers_create.block.press.AssembledPressBlockEntity;
import tinkers_create.block.saw.AssembledSawBlockEntity;
import tinkers_create.block.shaft.MaterialShaftBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class TCBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TinkersCreate.MODID);

    public static final RegistryObject<BlockEntityType<AssembledPressBlockEntity>> ASSEMBLED_PRESS =
            BLOCK_ENTITIES.register("assembled_mechanical_press",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new AssembledPressBlockEntity(
                                    TCBlockEntities.ASSEMBLED_PRESS.get(), pos, state),
                            TCBlocks.ASSEMBLED_PRESS.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<AssembledMixerBlockEntity>> ASSEMBLED_MIXER =
            BLOCK_ENTITIES.register("assembled_mechanical_mixer",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new AssembledMixerBlockEntity(
                                    TCBlockEntities.ASSEMBLED_MIXER.get(), pos, state),
                            TCBlocks.ASSEMBLED_MIXER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<AssembledMillstoneBlockEntity>> ASSEMBLED_MILLSTONE =
            BLOCK_ENTITIES.register("assembled_millstone",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new AssembledMillstoneBlockEntity(
                                    TCBlockEntities.ASSEMBLED_MILLSTONE.get(), pos, state),
                            TCBlocks.ASSEMBLED_MILLSTONE.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<MaterialCasingBlockEntity>> MATERIAL_CASING =
            BLOCK_ENTITIES.register("material_casing",
                    () -> BlockEntityType.Builder.of(
                            MaterialCasingBlockEntity::new,
                            TCBlocks.MATERIAL_CASING.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<MaterialShaftBlockEntity>> MATERIAL_SHAFT =
            BLOCK_ENTITIES.register("material_shaft",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new MaterialShaftBlockEntity(
                                    TCBlockEntities.MATERIAL_SHAFT.get(), pos, state),
                            TCBlocks.MATERIAL_SHAFT.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<MaterialGearBlockEntity>> MATERIAL_GEAR =
            BLOCK_ENTITIES.register("material_gear",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new MaterialGearBlockEntity(
                                    TCBlockEntities.MATERIAL_GEAR.get(), pos, state),
                            TCBlocks.MATERIAL_GEAR.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<SearedBlazeBurnerBlockEntity>> SEARED_BLAZE_BURNER =
            BLOCK_ENTITIES.register("seared_blaze_burner",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new SearedBlazeBurnerBlockEntity(
                                    TCBlockEntities.SEARED_BLAZE_BURNER.get(), pos, state),
                            TCBlocks.SEARED_BLAZE_BURNER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<HeatDepotBlockEntity>> HEAT_DEPOT =
            BLOCK_ENTITIES.register("heat_depot",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new HeatDepotBlockEntity(
                                    TCBlockEntities.HEAT_DEPOT.get(), pos, state),
                            TCBlocks.HEAT_DEPOT.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<AssembledDeployerBlockEntity>> ASSEMBLED_DEPLOYER =
            BLOCK_ENTITIES.register("assembled_deployer",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new AssembledDeployerBlockEntity(
                                    TCBlockEntities.ASSEMBLED_DEPLOYER.get(), pos, state),
                            TCBlocks.ASSEMBLED_DEPLOYER.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<SearedBasinBlockEntity>> SEARED_BASIN =
            BLOCK_ENTITIES.register("seared_basin",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new SearedBasinBlockEntity(
                                    TCBlockEntities.SEARED_BASIN.get(), pos, state),
                            TCBlocks.SEARED_BASIN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<AssembledSawBlockEntity>> ASSEMBLED_SAW =
            BLOCK_ENTITIES.register("assembled_mechanical_saw",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new AssembledSawBlockEntity(
                                    TCBlockEntities.ASSEMBLED_SAW.get(), pos, state),
                            TCBlocks.ASSEMBLED_SAW.get()
                    ).build(null));

    private TCBlockEntities() {}
}
