package tinkers_create.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import tinkers_create.TinkersCreate;
import tinkers_create.item.AssembledMachineBlockItem;
import tinkers_create.item.MaterialGearItem;
import tinkers_create.item.MaterialHandItem;
import tinkers_create.item.MaterialSawItem;
import tinkers_create.item.MaterialMixerHeadItem;
import tinkers_create.item.MaterialCasingBlockItem;
import tinkers_create.item.MaterialShaftBlockItem;
import tinkers_create.item.MetalGearGuideBookItem;

public final class TCItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TinkersCreate.MODID);

    public static final RegistryObject<AssembledMachineBlockItem> ASSEMBLED_PRESS_ITEM = ITEMS.register(
            "assembled_mechanical_press",
            () -> new AssembledMachineBlockItem(TCBlocks.ASSEMBLED_PRESS.get(), new Item.Properties(), "assembled_mechanical_press"));

    public static final RegistryObject<MaterialCasingBlockItem> MATERIAL_CASING = ITEMS.register(
            "material_casing",
            () -> new MaterialCasingBlockItem(TCBlocks.MATERIAL_CASING.get(), new Item.Properties()));

    public static final RegistryObject<MaterialShaftBlockItem> MATERIAL_SHAFT = ITEMS.register(
            "material_shaft",
            () -> new MaterialShaftBlockItem(TCBlocks.MATERIAL_SHAFT.get(), new Item.Properties()));

    public static final RegistryObject<AssembledMachineBlockItem> ASSEMBLED_MIXER_ITEM = ITEMS.register(
            "assembled_mechanical_mixer",
            () -> new AssembledMachineBlockItem(TCBlocks.ASSEMBLED_MIXER.get(), new Item.Properties(), "assembled_mechanical_mixer"));

    public static final RegistryObject<AssembledMachineBlockItem> ASSEMBLED_MILLSTONE_ITEM = ITEMS.register(
            "assembled_millstone",
            () -> new AssembledMachineBlockItem(TCBlocks.ASSEMBLED_MILLSTONE.get(), new Item.Properties(), "assembled_millstone"));

    public static final RegistryObject<MaterialMixerHeadItem> MATERIAL_MIXER_HEAD = ITEMS.register(
            "material_mixer_head",
            () -> new MaterialMixerHeadItem(new Item.Properties()));

    public static final RegistryObject<Item> WHISK_BLOCK_CAST = ITEMS.register(
            "whisk_block_cast",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<MaterialGearItem> MATERIAL_GEAR = ITEMS.register(
            "material_gear",
            () -> new MaterialGearItem(TCBlocks.MATERIAL_GEAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> GEAR_BLOCK_CAST = ITEMS.register(
            "gear_block_cast",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SHAFT_BLOCK_CAST = ITEMS.register(
            "shaft_block_cast",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<BlockItem> SEARED_BLAZE_BURNER_ITEM = ITEMS.register(
            "seared_blaze_burner",
            () -> new BlockItem(TCBlocks.SEARED_BLAZE_BURNER.get(), new Item.Properties()));

    public static final RegistryObject<MetalGearGuideBookItem> METAL_GEAR_GUIDE = ITEMS.register(
            "metal_gear_guide",
            () -> new MetalGearGuideBookItem(new Item.Properties()));

    public static final RegistryObject<BlockItem> HEAT_DEPOT_ITEM = ITEMS.register(
            "heat_depot",
            () -> new BlockItem(TCBlocks.HEAT_DEPOT.get(), new Item.Properties()));

    public static final RegistryObject<MaterialHandItem> MATERIAL_HAND = ITEMS.register(
            "material_hand",
            () -> new MaterialHandItem(new Item.Properties()));

    public static final RegistryObject<AssembledMachineBlockItem> ASSEMBLED_DEPLOYER_ITEM = ITEMS.register(
            "assembled_deployer",
            () -> new AssembledMachineBlockItem(TCBlocks.ASSEMBLED_DEPLOYER.get(), new Item.Properties(), "assembled_deployer"));

    public static final RegistryObject<BlockItem> SEARED_BASIN_ITEM = ITEMS.register(
            "seared_basin",
            () -> new BlockItem(TCBlocks.SEARED_BASIN.get(), new Item.Properties()));

    public static final RegistryObject<MaterialSawItem> MATERIAL_SAW = ITEMS.register(
            "material_saw",
            () -> new MaterialSawItem(new Item.Properties()));

    public static final RegistryObject<AssembledMachineBlockItem> ASSEMBLED_SAW_ITEM = ITEMS.register(
            "assembled_mechanical_saw",
            () -> new AssembledMachineBlockItem(TCBlocks.ASSEMBLED_SAW.get(), new Item.Properties(), "assembled_mechanical_saw"));

    private TCItems() {}
}
