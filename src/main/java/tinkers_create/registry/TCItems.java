package tinkers_create.registry;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.library.tools.part.PartCastItem;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import tinkers_create.TinkersCreate;
import tinkers_create.item.AssembledPressBlockItem;
import tinkers_create.item.MachinePartItem;
import tinkers_create.item.MaterialCasingBlockItem;
import tinkers_create.part.PartType;
import tinkers_create.part.TicMaterialBridge;

public final class TCItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TinkersCreate.MODID);

    // ---- パーツ(TiCの ToolPartItem。素材はNBTの "Material") ----
    /** ケーシング: RPMあたりの消費SU(効率)を決める。ヘッド用ステータス(耐久値)を持つ素材 */
    public static final RegistryObject<MachinePartItem> FRAME_PART = ITEMS.register(
            "frame_part", () -> new MachinePartItem(PartType.FRAME, HeadMaterialStats.ID, new Item.Properties().stacksTo(16)));

    /** 加工プレート(プレスなら素材を潰す板): RPMあたりの加工速度を決める。ヘッド用ステータス(採掘速度)を持つ素材 */
    public static final RegistryObject<MachinePartItem> CORE_PART = ITEMS.register(
            "press_head_part", () -> new MachinePartItem(PartType.CORE, HeadMaterialStats.ID, new Item.Properties().stacksTo(16)));

    /** シャフト/ポール: 特殊効果(トレイト)を決める。バインド用の素材 */
    public static final RegistryObject<MachinePartItem> DRIVETRAIN_PART = ITEMS.register(
            "drivetrain_part", () -> new MachinePartItem(PartType.DRIVETRAIN, TicMaterialBridge.DRIVETRAIN_STAT, new Item.Properties().stacksTo(16)));

    // ---- 鋳型(金型=繰り返し使える / 砂型=1回使い切り)。TiCの鋳造テーブルで使う ----
    public static final RegistryObject<PartCastItem> FRAME_GOLD_CAST = cast("frame_part_gold_cast", FRAME_PART);
    public static final RegistryObject<PartCastItem> FRAME_SAND_CAST = cast("frame_part_sand_cast", FRAME_PART);
    public static final RegistryObject<PartCastItem> CORE_GOLD_CAST = cast("press_head_part_gold_cast", CORE_PART);
    public static final RegistryObject<PartCastItem> CORE_SAND_CAST = cast("press_head_part_sand_cast", CORE_PART);
    public static final RegistryObject<PartCastItem> DRIVETRAIN_GOLD_CAST = cast("drivetrain_part_gold_cast", DRIVETRAIN_PART);
    public static final RegistryObject<PartCastItem> DRIVETRAIN_SAND_CAST = cast("drivetrain_part_sand_cast", DRIVETRAIN_PART);

    // ---- 完成品 ----
    public static final RegistryObject<AssembledPressBlockItem> ASSEMBLED_PRESS_ITEM = ITEMS.register(
            "assembled_mechanical_press",
            () -> new AssembledPressBlockItem(TCBlocks.ASSEMBLED_PRESS.get(), new Item.Properties()));

    public static final RegistryObject<MaterialCasingBlockItem> MATERIAL_CASING = ITEMS.register(
            "material_casing",
            () -> new MaterialCasingBlockItem(TCBlocks.MATERIAL_CASING.get(), new Item.Properties()));

    private static RegistryObject<PartCastItem> cast(String name, RegistryObject<MachinePartItem> part) {
        return ITEMS.register(name, () -> new PartCastItem(new Item.Properties(), part));
    }

    private TCItems() {}
}
