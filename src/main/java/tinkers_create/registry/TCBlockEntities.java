package tinkers_create.registry;

import tinkers_create.TinkersCreate;
import tinkers_create.block.casing.MaterialCasingBlockEntity;
import tinkers_create.block.press.AssembledPressBlockEntity;
import tinkers_create.block.shaft.MaterialShaftBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class TCBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TinkersCreate.MODID);

    // AssembledPressBlockEntity のコンストラクタは親(Create)に合わせて
    // (BlockEntityType, BlockPos, BlockState) の3引数なので、::new ではなくラムダで包む
    public static final RegistryObject<BlockEntityType<AssembledPressBlockEntity>> ASSEMBLED_PRESS =
            BLOCK_ENTITIES.register("assembled_mechanical_press",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new AssembledPressBlockEntity(
                                    TCBlockEntities.ASSEMBLED_PRESS.get(), pos, state),
                            TCBlocks.ASSEMBLED_PRESS.get()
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

    private TCBlockEntities() {}
}
