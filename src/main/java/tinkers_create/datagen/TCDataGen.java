package tinkers_create.datagen;

import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import net.minecraft.core.Direction;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.LanguageProvider;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import tinkers_create.TinkersCreate;
import tinkers_create.client.texture.DynamicTextureGenerator;
import tinkers_create.registry.TCBlocks;
import tinkers_create.registry.TCItems;

@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TCDataGen {

    private static final Direction[] HORIZONTAL =
            {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    @SubscribeEvent
    public static void gather(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput out = gen.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();

        // DataGenで同ラン内に生成するテクスチャをモデル生成時の存在チェックに通す
        ExistingFileHelper.ResourceType textureType =
                new ExistingFileHelper.ResourceType(PackType.CLIENT_RESOURCES, ".png", "textures");
        for (ResourceLocation loc : DynamicTextureGenerator.listAtlasTextures()) {
            String p = loc.getPath();
            String rel = p.substring("textures/".length(), p.length() - ".png".length());
            helper.trackGenerated(ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), rel), textureType);
        }
        gen.addProvider(event.includeClient(), new TCTextureProvider(out));
        gen.addProvider(event.includeClient(), new PartItemModels(out, helper));
        gen.addProvider(event.includeClient(), new States(out, helper));
        gen.addProvider(event.includeClient(), new Lang(out, "ja_jp"));
        gen.addProvider(event.includeClient(), new Lang(out, "en_us"));
    }

    /** パーツと鋳型のアイテムモデル(パーツは白黒テクスチャ+着色、鋳型は生成済みの色付きテクスチャ) */
    private static final class PartItemModels extends ItemModelProvider {
        PartItemModels(PackOutput out, ExistingFileHelper helper) {
            super(out, TinkersCreate.MODID, helper);
        }

        @Override
        protected void registerModels() {
            // パーツ3種(frame_part, press_head_part, drivetrain_part)は tconstruct:material ローダーを手書き管理
            flat(TCItems.FRAME_GOLD_CAST);
            flat(TCItems.FRAME_SAND_CAST);
            flat(TCItems.DRIVETRAIN_GOLD_CAST);
            flat(TCItems.DRIVETRAIN_SAND_CAST);
        }

        private void flat(RegistryObject<? extends Item> item) {
            String name = item.getId().getPath();
            withExistingParent(name, mcLoc("item/generated"))
                    .texture("layer0", modLoc("item/" + name));
        }
    }

    /** ブロックステート + ブロック/アイテム/動く部品のモデル */
    private static final class States extends BlockStateProvider {
        States(PackOutput out, ExistingFileHelper helper) {
            super(out, TinkersCreate.MODID, helper);
        }

        @Override
        protected void registerStatesAndModels() {
            // ---- ブロック本体(外装)。tintindex 0=ケーシング, 1=シャフト側の色 ----
            BlockModelBuilder press = models().getBuilder("assembled_press").parent(blockParent());
            textures(press);
            casing(press);

            getVariantBuilder(TCBlocks.ASSEMBLED_PRESS.get()).forAllStates(state -> {
                Direction facing = state.getValue(MechanicalPressBlock.HORIZONTAL_FACING);
                // north=0, east=90, south=180, west=270(Createのプレスと同じ向き)
                int y = (facing.get2DDataValue() * 90 + 180) % 360;
                return ConfiguredModel.builder().modelFile(press).rotationY(y).build();
            });

            // ---- アイテム: 3Dモデル(tintindex 0=ケーシング, 1=中央・ポール, 2=ヘッド) ----
            BlockModelBuilder pressItem = models().getBuilder("assembled_press_item").parent(blockParent());
            textures(pressItem);
            pressItem.texture("head", modLoc("block/assembled_press_head"));
            pressItem.texture("pole", modLoc("block/assembled_press_pole"));
            casing(pressItem);
            addHeadElements(pressItem, 2);
            addPoleElements(pressItem, 1);

            itemModels().getBuilder("assembled_mechanical_press")
                    .parent(pressItem);

            // ---- 素材ケーシング(tintindex 0=素材色) ----
            BlockModelBuilder materialCasing = models().getBuilder("material_casing").parent(blockParent());
            materialCasing.texture("all", modLoc("block/material_casing"));
            materialCasing.texture("particle", modLoc("block/material_casing"));
            var casingBox = materialCasing.element().from(0, 0, 0).to(16, 16, 16);
            for (Direction d : Direction.values()) {
                face(casingBox, d, "#all", 0, 0, 0, 16, 16);
            }
            casingBox.end();
            simpleBlock(TCBlocks.MATERIAL_CASING.get(), materialCasing);
            simpleBlockItem(TCBlocks.MATERIAL_CASING.get(), materialCasing);

            // ---- 素材シャフト(Createのshaftモデルと同形状、tintindex 0=素材色) ----
            BlockModelBuilder materialShaft = models().getBuilder("material_shaft").parent(blockParent());
            materialShaft.texture("axis", modLoc("block/material_shaft_axis"));
            materialShaft.texture("axis_top", modLoc("block/material_shaft_axis_top"));
            materialShaft.texture("particle", modLoc("block/material_shaft_axis"));
            var shaftBox = materialShaft.element().from(6, 0, 6).to(10, 16, 10);
            for (Direction d : HORIZONTAL) {
                face(shaftBox, d, "#axis", 0, 6, 0, 10, 16);
            }
            face(shaftBox, Direction.UP, "#axis_top", 0, 6, 6, 10, 10);
            face(shaftBox, Direction.DOWN, "#axis_top", 0, 6, 6, 10, 10);
            shaftBox.end();
            getVariantBuilder(TCBlocks.MATERIAL_SHAFT.get()).forAllStates(state -> {
                Direction.Axis axis = state.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS);
                return switch (axis) {
                    case Y -> ConfiguredModel.builder().modelFile(materialShaft).build();
                    case Z -> ConfiguredModel.builder().modelFile(materialShaft).rotationX(90).build();
                    case X -> ConfiguredModel.builder().modelFile(materialShaft).rotationX(90).rotationY(90).build();
                };
            });
            simpleBlockItem(TCBlocks.MATERIAL_SHAFT.get(), materialShaft);

            // ---- ゲーム内で動くヘッドとポール(Flywheel/レンダラー用。tintindexなし) ----
            registerHead();
            registerPole();
        }

        private ModelFile blockParent() {
            return new ModelFile.UncheckedModelFile(mcLoc("block/block"));
        }

        private void textures(ModelBuilder<?> m) {
            m.texture("casing", modLoc("block/assembled_press_casing"));         // シャフトのある側(前後)。中央にシャフト穴
            m.texture("casing_top", modLoc("block/assembled_press_casing_top")); // 側板の端・底の細い帯
            m.texture("top", modLoc("block/assembled_press_top"));               // 天面
            m.texture("side", modLoc("block/assembled_press_side"));             // シャフトのない側(左右の外側)
            m.texture("bottom", modLoc("block/assembled_press_bottom"));         // 中央ブロックの底
            m.texture("particle", modLoc("block/assembled_press_side"));
        }

        /**
         * 外装のテクスチャ配置(どの面にどの画像のどの範囲を貼るか)。
         *  - 上板 : 前後=casing(上2行) / 左右=side(上2行) / 天面=top / 底=casing
         *  - 中央 : 前後=casing(2,2〜14,12) / 底=bottom(2,1〜14,15)  ※bottomの左右2pxは貼られない
         *  - 側板 : 前後の端=casing_top(幅2pxの帯) / 左右の外側=side(2〜14行) / 底=casing_top(幅2pxの帯)
         */
        private void casing(ModelBuilder<?> m) {
            var top = m.element().from(0, 14, 0).to(16, 16, 16);
            face(top, Direction.NORTH, "#casing", 0, 0, 0, 16, 2);
            face(top, Direction.SOUTH, "#casing", 0, 0, 0, 16, 2);
            face(top, Direction.EAST, "#side", 0, 0, 0, 16, 2);
            face(top, Direction.WEST, "#side", 0, 0, 0, 16, 2);
            face(top, Direction.UP, "#top", 0, 0, 0, 16, 16);
            face(top, Direction.DOWN, "#casing", 0, 0, 0, 16, 16);
            top.end();

            // 中央のブロック(tintindex 1)
            var core = m.element().from(2, 4, 1).to(14, 14, 15);
            face(core, Direction.NORTH, "#casing", 1, 2, 2, 14, 12);
            face(core, Direction.SOUTH, "#casing", 1, 2, 2, 14, 12);
            face(core, Direction.DOWN, "#bottom", 1, 2, 1, 14, 15);
            core.end();

            // 左の側板
            var left = m.element().from(0, 2, 0).to(2, 14, 16);
            face(left, Direction.NORTH, "#casing_top", 0, 14, 2, 16, 14);
            face(left, Direction.SOUTH, "#casing_top", 0, 0, 2, 2, 14);
            face(left, Direction.EAST, "#side", 0, 0, 2, 16, 14);
            face(left, Direction.WEST, "#side", 0, 0, 2, 16, 14);
            face(left, Direction.DOWN, "#casing_top", 0, 0, 0, 2, 16);
            left.end();

            // 右の側板
            var right = m.element().from(14, 2, 0).to(16, 14, 16);
            face(right, Direction.NORTH, "#casing_top", 0, 0, 2, 2, 14);
            face(right, Direction.SOUTH, "#casing_top", 0, 14, 2, 16, 14);
            face(right, Direction.EAST, "#side", 0, 0, 2, 16, 14);
            face(right, Direction.WEST, "#side", 0, 0, 2, 16, 14);
            face(right, Direction.DOWN, "#casing_top", 0, 14, 0, 16, 16);
            right.end();
        }

        /** ヘッド(加工プレート): 側面は画像の(0,0〜10,4)、上下面は(0,4〜10,14)を貼る */
        private void registerHead() {
            BlockModelBuilder head = models().getBuilder("assembled_press_head");
            head.texture("head", modLoc("block/assembled_press_head"));
            head.texture("particle", modLoc("block/assembled_press_head"));
            addHeadElements(head, -1);
        }

        private void addHeadElements(ModelBuilder<?> m, int tint) {
            var box = m.element().from(3, 0, 3).to(13, 4, 13);
            for (Direction d : HORIZONTAL) {
                face(box, d, "#head", tint, 0, 0, 10, 4);
            }
            face(box, Direction.UP, "#head", tint, 0, 4, 10, 14);
            face(box, Direction.DOWN, "#head", tint, 0, 4, 10, 14);
            box.end();
        }

        /**
         * ポール(シャフト): 4px幅の柱を2つの箱で作り、1ドット=1ピクセルの縮尺で貼る。
         * 下(高さ10) = 画像の6〜16行、上(高さ13) = 0〜13行。柱は画像の6〜10列、上面は11〜15列×0〜4行。
         */
        private void registerPole() {
            BlockModelBuilder pole = models().getBuilder("assembled_press_pole");
            pole.texture("pole", modLoc("block/assembled_press_pole"));
            pole.texture("particle", modLoc("block/assembled_press_pole"));
            addPoleElements(pole, -1);
        }

        private void addPoleElements(ModelBuilder<?> m, int tint) {
            var low = m.element().from(6, 4, 6).to(10, 14, 10);
            for (Direction d : HORIZONTAL) {
                face(low, d, "#pole", tint, 6, 6, 10, 16);
            }
            low.end();

            var high = m.element().from(6, 14, 6).to(10, 27, 10);
            for (Direction d : HORIZONTAL) {
                face(high, d, "#pole", tint, 6, 0, 10, 13);
            }
            face(high, Direction.UP, "#pole", tint, 11, 0, 15, 4);
            high.end();
        }

        /** 1つの面に、テクスチャの指定範囲(u0,v0〜u1,v1)を貼る。tint が負ならtintindexなし */
        private static void face(ModelBuilder<?>.ElementBuilder element, Direction dir, String texture,
                                 int tint, float u0, float v0, float u1, float v1) {
            var face = element.face(dir).texture(texture).uvs(u0, v0, u1, v1);
            if (tint >= 0) {
                face.tintindex(tint);
            }
            face.end();
        }
    }

    private static final class Lang extends LanguageProvider {
        private final boolean ja;

        Lang(PackOutput out, String locale) {
            super(out, TinkersCreate.MODID, locale);
            this.ja = locale.equals("ja_jp");
        }

        @Override
        protected void addTranslations() {
            add("itemGroup.tinkers_create", ja ? "Tinkers' Create" : "Tinkers' Create");
            add("block.tinkers_create.assembled_mechanical_press", ja ? "組み立て式メカニカルプレス" : "Assembled Mechanical Press");
            add("block.tinkers_create.material_casing", ja ? "素材ケーシング" : "Material Casing");
            add("block.tinkers_create.material_casing.named", ja ? "%sのケーシング" : "%s Casing");
            add("tooltip.tinkers_create.material_casing.desc", ja
                    ? "鋳造盤で樹皮を剥いた原木に溶融金属を注いで作成"
                    : "Cast molten metal onto a stripped log in a Casting Basin");

            add("block.tinkers_create.material_shaft", ja ? "素材シャフト" : "Material Shaft");
            add("block.tinkers_create.material_shaft.named", ja ? "%sのシャフト" : "%s Shaft");
            add("tooltip.tinkers_create.material_shaft.desc", ja
                    ? "鋳造盤でシャフトに溶融金属を注いで作成（Createのシャフトとして使用可能）"
                    : "Cast molten metal onto a Shaft in a Casting Basin (Usable as a Create Shaft)");

            add("item.tinkers_create.frame_part", ja ? "ケーシング" : "Casing");
            add("item.tinkers_create.drivetrain_part", ja ? "シャフト" : "Shaft");
            add("item.tinkers_create.frame_part_gold_cast", ja ? "金のケーシング型" : "Gold Casing Cast");
            add("item.tinkers_create.frame_part_sand_cast", ja ? "砂のケーシング型" : "Sand Casing Cast");
            add("item.tinkers_create.drivetrain_part_gold_cast", ja ? "金のシャフト型" : "Gold Shaft Cast");
            add("item.tinkers_create.drivetrain_part_sand_cast", ja ? "砂のシャフト型" : "Sand Shaft Cast");

            // パーツの役割(ツールチップ)
            add("tooltip.tinkers_create.role.frame", ja ? "ケーシング (全ステータス倍率に影響)" : "Casing (Multiplies overall stats)");
            add("tooltip.tinkers_create.slot.core_block", ja ? "金属ブロック (加工速度・幸運に影響)" : "Metal Block (Sets processing speed & traits)");
            add("tooltip.tinkers_create.role.core", ja ? "プレスプレート (加工速度の基準に影響)" : "Press Plate (Sets base processing speed)");
            add("tooltip.tinkers_create.role.drivetrain", ja ? "シャフト (消費応力・特殊効果に影響)" : "Shaft (Impacts stress cost & traits)");

            // パーツ単体のステータス
            add("tooltip.tinkers_create.part.frame_stat", ja ? "  耐久値: %s → 全体倍率: ×%s" : "  Durability: %s → Overall multiplier: x%s");
            add("tooltip.tinkers_create.part.core_stat", ja ? "  採掘速度: %s → 加工速度: %s" : "  Mining Speed: %s → Base speed: %s");
            add("tooltip.tinkers_create.part.drivetrain_stress", ja ? "  消費応力倍率: ×%s" : "  Stress impact multiplier: x%s");
            add("tooltip.tinkers_create.part.core_fortune", ja ? "  幸運トレイト: Lv.%s" : "  Fortune Trait: Lv.%s");

            // 組み立てプレスのツールチップ
            add("tooltip.tinkers_create.press.unassembled", ja ? "未組み立て (デフォルト性能: 鉄)" : "Unassembled (Default: Iron)");
            add("tooltip.tinkers_create.press.parts_header", ja ? "構成パーツ:" : "Components:");
            add("tooltip.tinkers_create.press.part_frame", ja ? "  ケーシング: %s" : "  Casing: %s");
            add("tooltip.tinkers_create.press.part_core", ja ? "  プレスプレート: %s" : "  Press Plate: %s");
            add("tooltip.tinkers_create.press.part_drivetrain", ja ? "  シャフト: %s" : "  Shaft: %s");
            add("tooltip.tinkers_create.press.stats_header", ja ? "機械性能 (16 RPM 基準):" : "Machine Stats (at 16 RPM):");
            add("tooltip.tinkers_create.press.speed", ja ? "  加工速度: %s (FRAME全体補正 ×%s)" : "  Processing Speed: %s (FRAME multiplier x%s)");
            add("tooltip.tinkers_create.press.tic_speed", ja ? "  TiC modifier速度補正: ×%s" : "  TiC modifier speed multiplier: x%s");
            add("tooltip.tinkers_create.press.stress", ja ? "  消費応力: %s SU/RPM (16 RPMで %s SU / DRIVETRAIN ×%s・FRAME ×%s)" : "  Stress Impact: %s SU/RPM (%s SU at 16 RPM / DRIVETRAIN x%s, FRAME x%s)");
            add("tooltip.tinkers_create.press.fortune", ja ? "  特殊効果: 幸運 Lv.%s" : "  Special Trait: Fortune Lv.%s");

            // 組み立て済みプレス専用の Modifier 効果ツールチップ
            add("tooltip.tinkers_create.modifier.header", ja ? "プレス専用 Modifier 効果:" : "Press-specific Modifier Effects:");
            add("tooltip.tinkers_create.modifier.processing_speed_stat", ja
                    ? "  採掘速度ステータス → 加工速度倍率: ×%s"
                    : "  Mining Speed stat → Processing Speed multiplier: x%s");
            add("tooltip.tinkers_create.modifier.stress_impact_stat", ja
                    ? "  耐久値ステータス → 消費応力倍率: ×%s (省エネ)"
                    : "  Durability stat → Stress Impact multiplier: x%s (Energy saving)");
            add("tooltip.tinkers_create.modifier.lightweight", ja
                    ? "  軽量 Lv.%s: 128 RPM以上で加工速度倍率に +0.25/Lv"
                    : "  Lightweight Lv.%s: +0.25 processing-speed multiplier per level at 128 RPM or higher");
            add("tooltip.tinkers_create.modifier.reinforced", ja
                    ? "  補強 Lv.%s: 有効耐久値 +%s/Lv → 消費応力を軽減"
                    : "  Reinforced Lv.%s: +%s effective durability per level → reduced Stress Impact");
            add("tooltip.tinkers_create.modifier.fortune", ja
                    ? "  幸運 Lv.%s: 加工結果を追加でもう1セット (確率 %s)"
                    : "  Fortune Lv.%s: chance %s to add one extra set of processing results");
            add("tooltip.tinkers_create.modifier.autosmelt", ja
                    ? "  自動製錬 Lv.%s: 対応するかまど精錬レシピの結果に変換"
                    : "  Autosmelt Lv.%s: converts outputs using matching furnace-smelting recipes");
            add("tooltip.tinkers_create.modifier.diamond", ja
                    ? "  ダイヤモンド Lv.%s: 採掘速度上昇→加工速度UP、耐久値上昇→消費応力軽減"
                    : "  Diamond Lv.%s: mining-speed increases processing speed; durability reduces Stress Impact");

            // Part Builder のパターン名
            add("pattern.tinkers_create.casing", ja ? "ケーシング" : "Casing");
            add("pattern.tinkers_create.press_plate", ja ? "プレスプレート" : "Press Plate");
            add("pattern.tinkers_create.shaft", ja ? "シャフト" : "Shaft");

            add("material.create.brass", ja ? "真鍮" : "Brass");
            add("material.create.andesite_alloy", ja ? "アンデサイト合金" : "Andesite Alloy");
        }
    }

    private TCDataGen() {}
}
