package tinkers_create.registry;

import tinkers_create.TinkersCreate;
import tinkers_create.block.casing.MaterialCasingBlock;
import tinkers_create.block.press.AssembledPressBlock;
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

    private TCBlocks() {}
}
