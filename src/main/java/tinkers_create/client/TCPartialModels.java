package tinkers_create.client;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;
import tinkers_create.TinkersCreate;

public final class TCPartialModels {

    // models/block/ 配下(DataGenの出力先に合わせている)
    public static final PartialModel HEAD = partial("assembled_press_head");
    public static final PartialModel POLE = partial("assembled_press_pole");
    public static final PartialModel MATERIAL_SHAFT = partial("material_shaft");

    private static PartialModel partial(String name) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "block/" + name));
    }

    /** クラスを読み込ませるだけのメソッド。モデルの焼き込み前に呼ぶ必要がある。 */
    public static void init() {}

    private TCPartialModels() {}
}
