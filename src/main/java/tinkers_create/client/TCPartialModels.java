package tinkers_create.client;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;
import tinkers_create.TinkersCreate;

public final class TCPartialModels {

    public static final PartialModel HEAD = partial("assembled_press_head");
    public static final PartialModel POLE = partial("assembled_press_pole");
    public static final PartialModel MATERIAL_SHAFT = partial("material_shaft");
    public static final PartialModel MATERIAL_SHAFT_HALF = partial("material_shaft_half");
    public static final PartialModel MATERIAL_GEAR = partial("material_gear");
    public static final PartialModel MIXER_COG = partial("assembled_mixer_cog");
    public static final PartialModel MIXER_HEAD = partial("assembled_mixer_head");
    public static final PartialModel MIXER_POLE = partial("assembled_mixer_pole");
    public static final PartialModel MILLSTONE_INNER = partial("assembled_millstone_inner");
    public static final PartialModel DEPLOYER_POLE = partial("assembled_deployer_pole");
    public static final PartialModel DEPLOYER_HAND_POINTING = partial("assembled_deployer_hand_pointing");
    public static final PartialModel DEPLOYER_HAND_PUNCHING = partial("assembled_deployer_hand_punching");
    public static final PartialModel DEPLOYER_HAND_HOLDING = partial("assembled_deployer_hand_holding");

    private static PartialModel partial(String name) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "block/" + name));
    }

    public static void init() {}

    private TCPartialModels() {}
}
