package tinkers_create.part;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * 素材そのものの「生の数値」。どのパーツでどの数値を使うかは PartAssembly 側で決める。
 *
 * @param id            素材ID (例: "tconstruct:iron")
 * @param durability    TiCのヘッド耐久値(鉄=250)。FRAMEの全体倍率、およびDRIVETRAINの応力倍率の基準に使う。
 * @param miningSpeed   TiCのヘッド採掘速度(鉄=6.0)。加工プレート(CORE)で使う → 加工速度の基準
 * @param fortuneLevel  TiCのヘッド用ステータスに設定された幸運系(fortune/looting等)の合計レベル。
 *                      COREで使い、FRAMEの全体倍率で最終レベルを補正する。DRIVETRAINでは使わない。
 */
public record PartMaterial(
        ResourceLocation id,
        int durability,
        float miningSpeed,
        int fortuneLevel
) {
    public Component displayName() {
        return Component.translatable("material." + id.getNamespace() + "." + id.getPath());
    }
}
