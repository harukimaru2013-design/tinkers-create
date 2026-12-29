package tinkers_create.client;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import tinkers_create.TinkersCreate;

import java.util.Map;

@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class InfinityModelHooks {

    private static final ResourceLocation CASING_INF = rl("block/material_casing_infinity");
    private static final ResourceLocation SHAFT_INF = rl("block/material_shaft_infinity");
    private static final ResourceLocation SHAFT_HALF_INF = rl("block/material_shaft_half_infinity");
    private static final ResourceLocation SAW_HORIZ_INF = rl("block/assembled_mechanical_saw_horizontal_infinity");
    private static final ResourceLocation SAW_VERT_INF = rl("block/assembled_mechanical_saw_vertical_infinity");
    private static final ResourceLocation GEAR_INF = rl("block/material_gear_infinity");
    private static final ResourceLocation MIXER_COG_INF = rl("block/assembled_mixer_cog_infinity");
    private static final ResourceLocation MIXER_HEAD_ITEM_INF = rl("item/material_mixer_head_infinity");
    private static final ResourceLocation HAND_ITEM_INF = rl("item/material_hand_infinity");
    private static final ResourceLocation SAW_ITEM_INF = rl("item/material_saw_infinity");
    private static final ResourceLocation PRESS_INF = rl("block/assembled_press_infinity");
    private static final ResourceLocation MIXER_INF = rl("block/assembled_mixer_infinity");
    private static final ResourceLocation MILLSTONE_INF = rl("block/assembled_millstone_infinity");
    private static final ResourceLocation PRESS_HEAD_INF = rl("block/assembled_press_head_infinity");
    private static final ResourceLocation PRESS_POLE_INF = rl("block/assembled_press_pole_infinity");
    private static final ResourceLocation MIXER_HEAD_INF = rl("block/assembled_mixer_head_infinity");
    private static final ResourceLocation MIXER_POLE_INF = rl("block/assembled_mixer_pole_infinity");
    private static final ResourceLocation MILLSTONE_INNER_INF = rl("block/assembled_millstone_inner_infinity");
    private static final ResourceLocation DEPLOYER_HORIZ_INF = rl("block/assembled_deployer_horizontal_infinity");
    private static final ResourceLocation DEPLOYER_VERT_INF = rl("block/assembled_deployer_vertical_infinity");
    private static final ResourceLocation DEPLOYER_POLE_INF = rl("block/assembled_deployer_pole_infinity");
    private static final ResourceLocation DEPLOYER_HAND_POINTING_INF = rl("block/assembled_deployer_hand_pointing_infinity");
    private static final ResourceLocation DEPLOYER_HAND_PUNCHING_INF = rl("block/assembled_deployer_hand_punching_infinity");
    private static final ResourceLocation DEPLOYER_HAND_HOLDING_INF = rl("block/assembled_deployer_hand_holding_infinity");

    private static PartialModel shaftInfinityPartial;
    private static PartialModel shaftHalfInfinityPartial;
    private static PartialModel gearInfinityPartial;
    private static PartialModel mixerCogInfinityPartial;
    private static PartialModel pressHeadInfinityPartial;
    private static PartialModel pressPoleInfinityPartial;
    private static PartialModel mixerHeadInfinityPartial;
    private static PartialModel mixerPoleInfinityPartial;
    private static PartialModel millstoneInnerInfinityPartial;
    private static PartialModel deployerPoleInfinityPartial;
    private static PartialModel deployerHandPointingInfinityPartial;
    private static PartialModel deployerHandPunchingInfinityPartial;
    private static PartialModel deployerHandHoldingInfinityPartial;

    public static boolean isAvaritiaLoaded() {
        return ModList.get().isLoaded("avaritia");
    }

    public static boolean isInfinityMaterial(ResourceLocation materialId) {
        return isAvaritiaLoaded() && InfinityMaterialModel.TICEX_INFINITY.equals(materialId);
    }

    public static PartialModel getShaftInfinityPartial() {
        if (shaftInfinityPartial == null) {
            shaftInfinityPartial = PartialModel.of(SHAFT_INF);
        }
        return shaftInfinityPartial;
    }

    public static PartialModel getShaftHalfInfinityPartial() {
        if (shaftHalfInfinityPartial == null) {
            shaftHalfInfinityPartial = PartialModel.of(SHAFT_HALF_INF);
        }
        return shaftHalfInfinityPartial;
    }

    public static PartialModel getGearInfinityPartial() {
        if (gearInfinityPartial == null) {
            gearInfinityPartial = PartialModel.of(GEAR_INF);
        }
        return gearInfinityPartial;
    }

    public static PartialModel getMixerCogInfinityPartial() {
        if (mixerCogInfinityPartial == null) {
            mixerCogInfinityPartial = PartialModel.of(MIXER_COG_INF);
        }
        return mixerCogInfinityPartial;
    }

    public static PartialModel getPressHeadInfinityPartial() {
        if (pressHeadInfinityPartial == null) {
            pressHeadInfinityPartial = PartialModel.of(PRESS_HEAD_INF);
        }
        return pressHeadInfinityPartial;
    }

    public static PartialModel getPressPoleInfinityPartial() {
        if (pressPoleInfinityPartial == null) {
            pressPoleInfinityPartial = PartialModel.of(PRESS_POLE_INF);
        }
        return pressPoleInfinityPartial;
    }

    public static PartialModel getMixerHeadInfinityPartial() {
        if (mixerHeadInfinityPartial == null) {
            mixerHeadInfinityPartial = PartialModel.of(MIXER_HEAD_INF);
        }
        return mixerHeadInfinityPartial;
    }

    public static PartialModel getMixerPoleInfinityPartial() {
        if (mixerPoleInfinityPartial == null) {
            mixerPoleInfinityPartial = PartialModel.of(MIXER_POLE_INF);
        }
        return mixerPoleInfinityPartial;
    }

    public static PartialModel getMillstoneInnerInfinityPartial() {
        if (millstoneInnerInfinityPartial == null) {
            millstoneInnerInfinityPartial = PartialModel.of(MILLSTONE_INNER_INF);
        }
        return millstoneInnerInfinityPartial;
    }

    public static PartialModel getDeployerPoleInfinityPartial() {
        if (deployerPoleInfinityPartial == null) {
            deployerPoleInfinityPartial = PartialModel.of(DEPLOYER_POLE_INF);
        }
        return deployerPoleInfinityPartial;
    }

    public static PartialModel getDeployerHandPointingInfinityPartial() {
        if (deployerHandPointingInfinityPartial == null) {
            deployerHandPointingInfinityPartial = PartialModel.of(DEPLOYER_HAND_POINTING_INF);
        }
        return deployerHandPointingInfinityPartial;
    }

    public static PartialModel getDeployerHandPunchingInfinityPartial() {
        if (deployerHandPunchingInfinityPartial == null) {
            deployerHandPunchingInfinityPartial = PartialModel.of(DEPLOYER_HAND_PUNCHING_INF);
        }
        return deployerHandPunchingInfinityPartial;
    }

    public static PartialModel getDeployerHandHoldingInfinityPartial() {
        if (deployerHandHoldingInfinityPartial == null) {
            deployerHandHoldingInfinityPartial = PartialModel.of(DEPLOYER_HAND_HOLDING_INF);
        }
        return deployerHandHoldingInfinityPartial;
    }

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        if (!isAvaritiaLoaded()) {
            return;
        }
        event.register(CASING_INF);
        event.register(SHAFT_INF);
        event.register(SHAFT_HALF_INF);
        event.register(SAW_HORIZ_INF);
        event.register(SAW_VERT_INF);
        event.register(GEAR_INF);
        event.register(MIXER_COG_INF);
        event.register(MIXER_HEAD_ITEM_INF);
        event.register(HAND_ITEM_INF);
        event.register(SAW_ITEM_INF);
        event.register(PRESS_INF);
        event.register(MIXER_INF);
        event.register(MILLSTONE_INF);
        event.register(PRESS_HEAD_INF);
        event.register(PRESS_POLE_INF);
        event.register(MIXER_HEAD_INF);
        event.register(MIXER_POLE_INF);
        event.register(MILLSTONE_INNER_INF);
        event.register(DEPLOYER_HORIZ_INF);
        event.register(DEPLOYER_VERT_INF);
        event.register(DEPLOYER_POLE_INF);
        event.register(DEPLOYER_HAND_POINTING_INF);
        event.register(DEPLOYER_HAND_PUNCHING_INF);
        event.register(DEPLOYER_HAND_HOLDING_INF);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        if (!isAvaritiaLoaded()) {
            return;
        }
        Map<ResourceLocation, BakedModel> models = event.getModels();
        wrapItemModel(models, "material_casing", CASING_INF, false);
        wrapItemModel(models, "material_shaft", SHAFT_INF, false);
        wrapItemModel(models, "material_gear", GEAR_INF, true);
        wrapItemModel(models, "material_mixer_head", MIXER_HEAD_ITEM_INF, true);
        wrapItemModel(models, "material_hand", HAND_ITEM_INF, true);
        wrapItemModel(models, "material_saw", SAW_ITEM_INF, true);

        wrapAssembledItemModel(models, "assembled_mechanical_press");
        wrapAssembledItemModel(models, "assembled_mechanical_mixer");
        wrapAssembledItemModel(models, "assembled_millstone");
        wrapAssembledItemModel(models, "assembled_deployer");
        wrapAssembledItemModel(models, "assembled_mechanical_saw");

        wrapBlockModel(models, "material_casing", "", CASING_INF, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_mixer", "", MIXER_INF, 0.0f);
        wrapBlockModel(models, "assembled_millstone", "", MILLSTONE_INF, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_press", "facing=north", PRESS_INF, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_press", "facing=east", PRESS_INF, -90.0f);
        wrapBlockModel(models, "assembled_mechanical_press", "facing=south", PRESS_INF, 180.0f);
        wrapBlockModel(models, "assembled_mechanical_press", "facing=west", PRESS_INF, 90.0f);

        wrapBlockModel(models, "assembled_deployer", "axis_along_first=false,facing=down", DEPLOYER_HORIZ_INF, -270.0f, -90.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=false,facing=east", DEPLOYER_HORIZ_INF, 0.0f, -270.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=false,facing=north", DEPLOYER_VERT_INF, 0.0f, -180.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=false,facing=south", DEPLOYER_VERT_INF, 0.0f, 0.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=false,facing=up", DEPLOYER_HORIZ_INF, -90.0f, -90.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=false,facing=west", DEPLOYER_HORIZ_INF, 0.0f, -90.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=true,facing=down", DEPLOYER_HORIZ_INF, -270.0f, 0.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=true,facing=east", DEPLOYER_VERT_INF, 0.0f, -270.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=true,facing=north", DEPLOYER_HORIZ_INF, 0.0f, -180.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=true,facing=south", DEPLOYER_HORIZ_INF, 0.0f, 0.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=true,facing=up", DEPLOYER_HORIZ_INF, -90.0f, 0.0f);
        wrapBlockModel(models, "assembled_deployer", "axis_along_first=true,facing=west", DEPLOYER_VERT_INF, 0.0f, -90.0f);

        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=down,flipped=false", SAW_VERT_INF, -180.0f, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=down,flipped=true", SAW_VERT_INF, -180.0f, -180.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=east,flipped=false", SAW_HORIZ_INF, 0.0f, -270.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=east,flipped=true", SAW_HORIZ_INF, 0.0f, -270.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=north,flipped=false", SAW_HORIZ_INF, 0.0f, -180.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=north,flipped=true", SAW_HORIZ_INF, 0.0f, -180.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=south,flipped=false", SAW_HORIZ_INF, 0.0f, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=south,flipped=true", SAW_HORIZ_INF, 0.0f, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=up,flipped=false", SAW_VERT_INF, 0.0f, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=up,flipped=true", SAW_VERT_INF, 0.0f, -180.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=west,flipped=false", SAW_HORIZ_INF, 0.0f, -90.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=false,facing=west,flipped=true", SAW_HORIZ_INF, 0.0f, -90.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=down,flipped=false", SAW_VERT_INF, -180.0f, -270.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=down,flipped=true", SAW_VERT_INF, -180.0f, -90.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=east,flipped=false", SAW_HORIZ_INF, 0.0f, -270.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=east,flipped=true", SAW_HORIZ_INF, 0.0f, -270.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=north,flipped=false", SAW_HORIZ_INF, 0.0f, -180.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=north,flipped=true", SAW_HORIZ_INF, 0.0f, -180.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=south,flipped=false", SAW_HORIZ_INF, 0.0f, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=south,flipped=true", SAW_HORIZ_INF, 0.0f, 0.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=up,flipped=false", SAW_VERT_INF, 0.0f, -270.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=up,flipped=true", SAW_VERT_INF, 0.0f, -90.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=west,flipped=false", SAW_HORIZ_INF, 0.0f, -90.0f);
        wrapBlockModel(models, "assembled_mechanical_saw", "axis_along_first=true,facing=west,flipped=true", SAW_HORIZ_INF, 0.0f, -90.0f);
    }

    private static void wrapItemModel(Map<ResourceLocation, BakedModel> models, String itemName,
                                      ResourceLocation infModelId, boolean useOwnTransforms) {
        ModelResourceLocation itemKey = new ModelResourceLocation(rl(itemName), "inventory");
        BakedModel original = models.get(itemKey);
        BakedModel infinity = models.get(infModelId);
        if (original != null && infinity != null) {
            models.put(itemKey, new InfinityMaterialModel(original, infinity, useOwnTransforms));
        }
    }

    private static void wrapAssembledItemModel(Map<ResourceLocation, BakedModel> models, String itemName) {
        ModelResourceLocation itemKey = new ModelResourceLocation(rl(itemName), "inventory");
        BakedModel original = models.get(itemKey);
        if (original != null) {
            models.put(itemKey, new InfinityAssembledItemModel(original));
        }
    }

    private static void wrapBlockModel(Map<ResourceLocation, BakedModel> models, String blockName,
                                       String variant, ResourceLocation infModelId, float yRotDegrees) {
        wrapBlockModel(models, blockName, variant, infModelId, 0.0f, yRotDegrees);
    }

    private static void wrapBlockModel(Map<ResourceLocation, BakedModel> models, String blockName,
                                       String variant, ResourceLocation infModelId, float xRotDegrees, float yRotDegrees) {
        ModelResourceLocation blockKey = new ModelResourceLocation(rl(blockName), variant);
        BakedModel original = models.get(blockKey);
        BakedModel infinity = models.get(infModelId);
        if (original != null && infinity != null) {
            models.put(blockKey, new InfinityCasingBlockModel(original, infinity, xRotDegrees, yRotDegrees));
        }
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, path);
    }

    private InfinityModelHooks() {}
}
