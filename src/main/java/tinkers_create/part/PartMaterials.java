package tinkers_create.part;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 素材の解決順: ①手動テーブル → ②TConstructの実データ(キャッシュ付き) → ③鉄にフォールバック。
 * TiCに無いCreate素材だけ手動で書き、TiCの素材(cobalt, manyullyn, ...)は自動で拾う。
 */
public final class PartMaterials {

    /** 基準値(TConstructの鉄の実データ: durability 250 / mining_speed 6.0) */
    public static final int REF_DURABILITY = 250;
    public static final float REF_MINING_SPEED = 6.0f;

    private static final Map<ResourceLocation, PartMaterial> MANUAL = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, PartMaterial> TIC_CACHE = new ConcurrentHashMap<>();

    public static final PartMaterial IRON = manual(new PartMaterial(
            rl("tconstruct", "iron"), REF_DURABILITY, REF_MINING_SPEED, 0));

    /** TiCに無いCreate素材(概算値。バランス調整はここで行う) */
    public static final PartMaterial BRASS = manual(new PartMaterial(
            rl("create", "brass"), 300, 6.5f, 0));

    public static final PartMaterial ANDESITE_ALLOY = manual(new PartMaterial(
            rl("create", "andesite_alloy"), 150, 4.5f, 0));

    private static PartMaterial manual(PartMaterial m) {
        MANUAL.put(m.id(), m);
        return m;
    }

    public static PartMaterial getOrDefault(ResourceLocation id) {
        PartMaterial manual = MANUAL.get(id);
        if (manual != null) {
            return manual;
        }
        PartMaterial cached = TIC_CACHE.get(id);
        if (cached != null) {
            return cached;
        }
        Optional<PartMaterial> derived = fromTinkers(id);
        if (derived.isPresent()) {
            TIC_CACHE.put(id, derived.get());
            return derived.get();
        }
        return IRON;
    }

    public static void clearTinkersCache() {
        TIC_CACHE.clear();
    }

    /**
     * TiCの素材から作る。ヘッド用ステータス(耐久値・採掘速度)が無い素材でも、シャフト/ポールとして使えるよう、
     * 数値は鉄の値で埋める。幸運系トレイトはCOREのヘッド用ステータスから別途参照する。
     * TiCのMaterialRegistryが完全にロードされる前はキャッシュしないようOptional.empty()を返す。
     */
    private static Optional<PartMaterial> fromTinkers(ResourceLocation id) {
        if (!TicMaterialBridge.isTinkersLoaded()) {
            return Optional.empty();
        }
        if (!slimeknights.tconstruct.library.materials.MaterialRegistry.isFullyLoaded()) {
            return Optional.empty();
        }
        int fortune = TicMaterialBridge.getCoreFortuneLikeLevel(id);
        return TicMaterialBridge.getHeadStats(id)
                .map(head -> new PartMaterial(id, head.durability(), head.miningSpeed(), fortune))
                .or(() -> Optional.of(new PartMaterial(id, REF_DURABILITY, REF_MINING_SPEED, fortune)));
    }

    private static ResourceLocation rl(String ns, String path) {
        return ResourceLocation.fromNamespaceAndPath(ns, path);
    }

    private PartMaterials() {}
}
