package tinkers_create.datagen;

import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import net.minecraft.core.Direction;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.LanguageProvider;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import tinkers_create.TinkersCreate;
import tinkers_create.client.texture.DynamicTextureGenerator;
import tinkers_create.registry.TCBlocks;

@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TCDataGen {

    private static final Direction[] HORIZONTAL =
            {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    @SubscribeEvent
    public static void gather(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput out = gen.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();

        ExistingFileHelper.ResourceType textureType =
                new ExistingFileHelper.ResourceType(PackType.CLIENT_RESOURCES, ".png", "textures");
        for (ResourceLocation loc : DynamicTextureGenerator.listAtlasTextures()) {
            String p = loc.getPath();
            String rel = p.substring("textures/".length(), p.length() - ".png".length());
            helper.trackGenerated(ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), rel), textureType);
        }
        gen.addProvider(event.includeClient(), new TCTextureProvider(out));
        gen.addProvider(event.includeClient(), new States(out, helper));
        gen.addProvider(event.includeClient(), new Lang(out, "ja_jp"));
        gen.addProvider(event.includeClient(), new Lang(out, "en_us"));
    }

    private static final class States extends BlockStateProvider {
        States(PackOutput out, ExistingFileHelper helper) {
            super(out, TinkersCreate.MODID, helper);
        }

        @Override
        protected void registerStatesAndModels() {
            BlockModelBuilder press = models().getBuilder("assembled_press").parent(blockParent());
            textures(press);
            casing(press);

            getVariantBuilder(TCBlocks.ASSEMBLED_PRESS.get()).forAllStates(state -> {
                Direction facing = state.getValue(MechanicalPressBlock.HORIZONTAL_FACING);
                int y = (facing.get2DDataValue() * 90 + 180) % 360;
                return ConfiguredModel.builder().modelFile(press).rotationY(y).build();
            });

            BlockModelBuilder pressItem = models().getBuilder("assembled_press_item").parent(blockParent());
            textures(pressItem);
            pressItem.texture("head", modLoc("block/assembled_press_head"));
            pressItem.texture("pole", modLoc("block/assembled_press_pole"));
            casing(pressItem);
            addHeadElements(pressItem, 2);
            addPoleElements(pressItem, 1);

            itemModels().getBuilder("assembled_mechanical_press")
                    .parent(pressItem);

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

            ModelFile deployerHorizontal = new ModelFile.UncheckedModelFile(modLoc("block/assembled_deployer_horizontal"));
            ModelFile deployerVertical = new ModelFile.UncheckedModelFile(modLoc("block/assembled_deployer_vertical"));
            getVariantBuilder(TCBlocks.ASSEMBLED_DEPLOYER.get()).forAllStates(state -> {
                Direction facing = state.getValue(com.simibubi.create.content.kinetics.deployer.DeployerBlock.FACING);
                boolean axisAlongFirst = state.getValue(com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);
                int x = 0;
                int y = 0;
                ModelFile model = deployerHorizontal;
                if (!axisAlongFirst) {
                    switch (facing) {
                        case DOWN -> { x = 270; y = 90; }
                        case EAST -> y = 270;
                        case NORTH -> { model = deployerVertical; y = 180; }
                        case SOUTH -> model = deployerVertical;
                        case UP -> { x = 90; y = 90; }
                        case WEST -> y = 90;
                    }
                } else {
                    switch (facing) {
                        case DOWN -> x = 270;
                        case EAST -> { model = deployerVertical; y = 270; }
                        case NORTH -> y = 180;
                        case SOUTH -> y = 0;
                        case UP -> x = 90;
                        case WEST -> { model = deployerVertical; y = 90; }
                    }
                }
                return ConfiguredModel.builder().modelFile(model).rotationX(x).rotationY(y).build();
            });

            registerHead();
            registerPole();
        }

        private ModelFile blockParent() {
            return new ModelFile.UncheckedModelFile(mcLoc("block/block"));
        }

        private void textures(ModelBuilder<?> m) {
            m.texture("casing", modLoc("block/assembled_press_casing"));
            m.texture("casing_top", modLoc("block/assembled_press_casing_top"));
            m.texture("top", modLoc("block/assembled_press_top"));
            m.texture("side", modLoc("block/assembled_press_side"));
            m.texture("bottom", modLoc("block/assembled_press_bottom"));
            m.texture("particle", modLoc("block/assembled_press_side"));
        }

        private void casing(ModelBuilder<?> m) {
            var top = m.element().from(0, 14, 0).to(16, 16, 16);
            face(top, Direction.NORTH, "#casing", 0, 0, 0, 16, 2);
            face(top, Direction.SOUTH, "#casing", 0, 0, 0, 16, 2);
            face(top, Direction.EAST, "#side", 0, 0, 0, 16, 2);
            face(top, Direction.WEST, "#side", 0, 0, 0, 16, 2);
            face(top, Direction.UP, "#top", 0, 0, 0, 16, 16);
            face(top, Direction.DOWN, "#casing", 0, 0, 0, 16, 16);
            top.end();

            var core = m.element().from(2, 4, 1).to(14, 14, 15);
            face(core, Direction.NORTH, "#casing", 1, 2, 2, 14, 12);
            face(core, Direction.SOUTH, "#casing", 1, 2, 2, 14, 12);
            face(core, Direction.DOWN, "#bottom", 1, 2, 1, 14, 15);
            core.end();

            var left = m.element().from(0, 2, 0).to(2, 14, 16);
            face(left, Direction.NORTH, "#casing_top", 0, 14, 2, 16, 14);
            face(left, Direction.SOUTH, "#casing_top", 0, 0, 2, 2, 14);
            face(left, Direction.EAST, "#side", 0, 0, 2, 16, 14);
            face(left, Direction.WEST, "#side", 0, 0, 2, 16, 14);
            face(left, Direction.DOWN, "#casing_top", 0, 0, 0, 2, 16);
            left.end();

            var right = m.element().from(14, 2, 0).to(16, 14, 16);
            face(right, Direction.NORTH, "#casing_top", 0, 0, 2, 2, 14);
            face(right, Direction.SOUTH, "#casing_top", 0, 14, 2, 16, 14);
            face(right, Direction.EAST, "#side", 0, 0, 2, 16, 14);
            face(right, Direction.WEST, "#side", 0, 0, 2, 16, 14);
            face(right, Direction.DOWN, "#casing_top", 0, 14, 0, 16, 16);
            right.end();
        }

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
            add("itemGroup.tinkers_create", "Tinkers' Create");
            add("block.tinkers_create.assembled_mechanical_press", ja ? "組み立て式メカニカルプレス" : "Assembled Mechanical Press");
            add("block.tinkers_create.assembled_mechanical_mixer", ja ? "組み立て式メカニカルミキサー" : "Assembled Mechanical Mixer");
            add("block.tinkers_create.assembled_millstone", ja ? "組み立て済み石臼" : "Assembled Millstone");
            add("block.tinkers_create.seared_blaze_burner", ja ? "焼成ブレイズバーナー" : "Seared Blaze Burner");
            add("block.tinkers_create.heat_depot", ja ? "耐熱デポ" : "Heat Depot");
            add("block.tinkers_create.seared_basin", ja ? "焼成鉢" : "Seared Basin");
            add("block.tinkers_create.assembled_deployer", ja ? "組み立て式デプロイヤー" : "Assembled Deployer");
            add("block.tinkers_create.assembled_mechanical_saw", ja ? "組み立て式メカニカルソー" : "Assembled Mechanical Saw");
            add("item.tinkers_create.material_saw", ja ? "素材ソーブレード" : "Material Saw Blade");
            add("item.tinkers_create.material_saw.named", ja ? "%sのソーブレード" : "%s Saw Blade");
            add("tooltip.tinkers_create.material_saw.desc", ja
                    ? "組み立て式メカニカルソーのコアパーツ（加工速度・幸運・特殊効果に影響）"
                    : "Core part for the Assembled Mechanical Saw (Sets speed, Fortune & traits)");
            add("item.tinkers_create.material_hand", ja ? "素材ハンド" : "Material Hand");
            add("item.tinkers_create.material_hand.named", ja ? "%sハンド" : "%s Hand");
            add("tooltip.tinkers_create.material_hand.desc", ja
                    ? "組み立て式デプロイヤーのコアパーツ（加工速度・特殊効果に影響）"
                    : "Core part for the Assembled Deployer (Sets speed & traits)");
            add("block.tinkers_create.material_casing", ja ? "素材ケーシング" : "Material Casing");
            add("block.tinkers_create.material_casing.named", ja ? "%sのケーシング" : "%s Casing");
            add("tooltip.tinkers_create.material_casing.desc", ja
                    ? "鋳造盤で樹皮を剥いた原木に溶融金属を注いで作成"
                    : "Cast molten metal onto a stripped log in a Casting Basin");

            add("item.tinkers_create.shaft_block_cast", ja ? "金のシャフトブロック型" : "Gold Shaft Block Cast");
            add("item.tinkers_create.gear_block_cast", ja ? "金の歯車ブロック型" : "Gold Gear Block Cast");
            add("item.tinkers_create.whisk_block_cast", ja ? "金のミキサーヘッドブロック型" : "Gold Whisk Block Cast");
            add("item.tinkers_create.metal_gear_guide", ja ? "金属歯車のすすめ" : "Guide to Metal Gears");
            add("item.tinkers_create.metal_gear_guide.tooltip", ja
                    ? "各素材の SU倍率・RPM倍率・特性効果を確認"
                    : "Check SU/RPM multipliers and trait effects for each material");
            add("item.tinkers_create.material_gear", ja ? "素材歯車" : "Material Gear");
            add("item.tinkers_create.material_gear.named", ja ? "%sの歯車" : "%s Gear");
            add("tooltip.tinkers_create.material_gear.desc", ja
                    ? "鋳造盤で金の歯車ブロック型に溶融金属を注いで作成"
                    : "Cast molten metal into a Gold Gear Block Cast in a Casting Basin");
            add("tooltip.tinkers_create.role.gear", ja
                    ? "歯車 (消費応力・特殊効果に影響)"
                    : "Gear (Impacts stress cost & traits)");
            add("tooltip.tinkers_create.role.gear.mixer", ja
                    ? "ミキサー用歯車 (加工速度・幸運に影響)"
                    : "Mixer Gear (Sets processing speed & traits)");
            add("tooltip.tinkers_create.role.gear.millstone", ja
                    ? "石臼用歯車 (消費応力に影響)"
                    : "Millstone Gear (Impacts stress cost)");
            add("item.tinkers_create.material_mixer_head", ja ? "素材ミキサーヘッド" : "Material Mixer Head");
            add("item.tinkers_create.material_mixer_head.named", ja ? "%sのミキサーヘッド" : "%s Mixer Head");
            add("tooltip.tinkers_create.material_mixer_head.desc", ja
                    ? "鋳造盤で金のミキサーヘッドブロック型に溶融金属を注いで作成"
                    : "Cast molten metal into a Gold Whisk Block Cast in a Casting Basin");
            add("tooltip.tinkers_create.slot.mixer_core_block", ja ? "素材ブロック" : "Material Block");
            add("tooltip.tinkers_create.role.mixer_head", ja
                    ? "ミキサーヘッド (消費応力・特殊効果に影響)"
                    : "Mixer Head (Impacts stress cost & traits)");
            add("block.tinkers_create.material_shaft", ja ? "素材シャフト" : "Material Shaft");
            add("block.tinkers_create.material_shaft.named", ja ? "%sのシャフト" : "%s Shaft");
            add("tooltip.tinkers_create.material_shaft.desc", ja
                    ? "鋳造盤で金のシャフトブロック型に溶融金属を注いで作成（Createのシャフトとして使用可能）"
                    : "Cast molten metal into a Gold Shaft Block Cast in a Casting Basin (Usable as a Create Shaft)");

            add("tooltip.tinkers_create.role.frame", ja ? "ケーシング (全ステータス倍率に影響)" : "Casing (Multiplies overall stats)");
            add("tooltip.tinkers_create.slot.core_block", ja ? "素材ブロック" : "Material Block");
            add("tooltip.tinkers_create.role.core", ja ? "プレスプレート (加工速度の基準に影響)" : "Press Plate (Sets base processing speed)");
            add("tooltip.tinkers_create.role.drivetrain", ja ? "シャフト (消費応力・特殊効果に影響)" : "Shaft (Impacts stress cost & traits)");

            add("tooltip.tinkers_create.part.frame_stat", ja ? "  耐久値: %s → 全体倍率: ×%s" : "  Durability: %s → Overall multiplier: x%s");
            add("tooltip.tinkers_create.part.core_stat", ja ? "  採掘速度: %s → 加工速度: %s" : "  Mining Speed: %s → Base speed: %s");
            add("tooltip.tinkers_create.part.drivetrain_stress", ja ? "  消費応力倍率: ×%s" : "  Stress impact multiplier: x%s");
            add("tooltip.tinkers_create.part.core_fortune", ja ? "  幸運トレイト: Lv.%s" : "  Fortune Trait: Lv.%s");

            add("tooltip.tinkers_create.press.unassembled", ja ? "未組み立て (デフォルト性能: 鉄)" : "Unassembled (Default: Iron)");
            add("tooltip.tinkers_create.press.parts_header", ja ? "構成パーツ:" : "Components:");
            add("tooltip.tinkers_create.press.part_frame", ja ? "  ケーシング: %s" : "  Casing: %s");
            add("tooltip.tinkers_create.press.part_core", ja ? "  プレスプレート: %s" : "  Press Plate: %s");
            add("tooltip.tinkers_create.press.part_drivetrain", ja ? "  シャフト: %s" : "  Shaft: %s");
            add("tooltip.tinkers_create.press.stats_header", ja ? "機械性能:" : "Machine Stats:");
            add("tooltip.tinkers_create.press.speed", ja ? "  動作RPM: %s" : "  Operating RPM: %s");
            add("tooltip.tinkers_create.press.tic_speed", ja ? "  速度補正: ×%s" : "  Speed multiplier: x%s");
            add("tooltip.tinkers_create.press.stress", ja ? "  消費応力: %s SU/RPM" : "  Stress Impact: %s SU/RPM");
            add("tooltip.tinkers_create.press.fortune", ja ? "  特殊効果: 幸運 Lv.%s" : "  Special Trait: Fortune Lv.%s");
            add("tooltip.tinkers_create.stats.su_multiplier", ja ? "SU倍率: ×%s" : "SU Multiplier: x%s");
            add("tooltip.tinkers_create.stats.rpm_multiplier", ja ? "RPM倍率: ×%s" : "RPM Multiplier: x%s");
            add("tooltip.tinkers_create.modifier.none", ja ? "適用中の Modifier 効果はありません" : "No active Modifier effects");
            add("tooltip.tinkers_create.part.special.none", ja ? "特殊効果はありません" : "No special effects");

            add("tooltip.tinkers_create.modifier.header", ja ? "機械専用 Modifier 効果:" : "Machine-specific Modifier Effects:");
            add("tooltip.tinkers_create.modifier.processing_speed_stat", ja
                    ? "  採掘速度ステータス → 加工速度倍率: ×%s"
                    : "  Mining Speed stat → Processing Speed multiplier: x%s");
            add("tooltip.tinkers_create.modifier.stress_impact_stat", ja ? "  SU倍率: ×%s" : "  SU Multiplier: x%s");
            add("tooltip.tinkers_create.modifier.lightweight", ja ? "  軽量 Lv.%s: RPM倍率 +(0.08×Lv) で加工が早くなる" : "  Lightweight Lv.%s: RPM multiplier +(0.08×Lv) for faster processing");
            add("tooltip.tinkers_create.modifier.reinforced", ja ? "  補強 Lv.%s: 耐久値 +%s/Lv" : "  Reinforced Lv.%s: +%s Durability/Lv");
            add("tooltip.tinkers_create.modifier.fortune", ja
                    ? "  幸運 Lv.%s: バニラ幸運と同じ確率で増加 (最大 %s)"
                    : "  Fortune Lv.%s: vanilla Fortune scaling (up to %s)");
            add("tooltip.tinkers_create.modifier.autosmelt", ja
                    ? "  自動製錬 Lv.%s: ブレイズバーナー不要 (Lv.1: 加熱 / Lv.2+: 超加熱レシピ対応)"
                    : "  Autosmelt Lv.%s: runs without a Blaze Burner (Lv.1: Heated / Lv.2+: Superheated)");
            add("tooltip.tinkers_create.modifier.diamond", ja ? "  ダイヤモンド Lv.%s: RPM倍率%s 耐久値%s増加" : "  Diamond Lv.%s: RPM multiplier %s, Durability %s");

            add("pattern.tinkers_create.casing", ja ? "ケーシング" : "Casing");
            add("pattern.tinkers_create.press_plate", ja ? "プレスプレート" : "Press Plate");
            add("pattern.tinkers_create.shaft", ja ? "シャフト" : "Shaft");

            add("material.create.brass", ja ? "真鍮" : "Brass");
            add("material.create.andesite_alloy", ja ? "アンデサイト合金" : "Andesite Alloy");
        }
    }

    private TCDataGen() {}
}
