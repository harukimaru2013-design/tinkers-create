package tinkers_create.registry;

import tinkers_create.TinkersCreate;
import tinkers_create.block.basin.SearedBasinBlock;
import tinkers_create.block.burner.SearedBlazeBurnerBlock;
import tinkers_create.block.casing.MaterialCasingBlock;
import tinkers_create.block.deployer.AssembledDeployerBlock;
import tinkers_create.block.depot.HeatDepotBlock;
import tinkers_create.block.gear.MaterialGearBlock;
import tinkers_create.block.millstone.AssembledMillstoneBlock;
import tinkers_create.block.mixer.AssembledMixerBlock;
import tinkers_create.block.press.AssembledPressBlock;
import tinkers_create.block.saw.AssembledSawBlock;
import tinkers_create.block.shaft.MaterialShaftBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class TCBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TinkersCreate.MODID);

    public static final RegistryObject<AssembledPressBlock> ASSEMBLED_PRESS = BLOCKS.register(
            "assembled_mechanical_press",
            () -> new AssembledPressBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0f)
                    .noOcclusion())
    );

    public static final RegistryObject<AssembledMixerBlock> ASSEMBLED_MIXER = BLOCKS.register(
            "assembled_mechanical_mixer",
            () -> new AssembledMixerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0f)
                    .noOcclusion())
    );

    public static final RegistryObject<AssembledMillstoneBlock> ASSEMBLED_MILLSTONE = BLOCKS.register(
            "assembled_millstone",
            () -> new AssembledMillstoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0f)
                    .noOcclusion())
    );

    public static final RegistryObject<MaterialCasingBlock> MATERIAL_CASING = BLOCKS.register(
            "material_casing",
            () -> new MaterialCasingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.5f)
                    .sound(SoundType.WOOD))
    );

    public static final RegistryObject<MaterialShaftBlock> MATERIAL_SHAFT = BLOCKS.register(
            "material_shaft",
            () -> new MaterialShaftBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.5f)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    public static final RegistryObject<MaterialGearBlock> MATERIAL_GEAR = BLOCKS.register(
            "material_gear",
            () -> new MaterialGearBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.5f)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    public static final RegistryObject<SearedBlazeBurnerBlock> SEARED_BLAZE_BURNER = BLOCKS.register(
            "seared_blaze_burner",
            () -> new SearedBlazeBurnerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 9.0f)
                    .sound(SoundType.GLASS)
                    .requiresCorrectToolForDrops()
                    .noOcclusion())
    );

    public static final RegistryObject<HeatDepotBlock> HEAT_DEPOT = BLOCKS.register(
            "heat_depot",
            () -> new HeatDepotBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    public static final RegistryObject<AssembledDeployerBlock> ASSEMBLED_DEPLOYER = BLOCKS.register(
            "assembled_deployer",
            () -> new AssembledDeployerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    public static final RegistryObject<SearedBasinBlock> SEARED_BASIN = BLOCKS.register(
            "seared_basin",
            () -> new SearedBasinBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 9.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
                    .noOcclusion())
    );

    public static final RegistryObject<AssembledSawBlock> ASSEMBLED_SAW = BLOCKS.register(
            "assembled_mechanical_saw",
            () -> new AssembledSawBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    private TCBlocks() {}
}
