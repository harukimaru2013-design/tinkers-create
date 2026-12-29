package tinkers_create.part;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class PartMaterials {

    public static final int REF_DURABILITY = 250;
    public static final float REF_MINING_SPEED = 6.0f;

    private static final Map<ResourceLocation, PartMaterial> MANUAL = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, PartMaterial> TIC_CACHE = new ConcurrentHashMap<>();

    public static final PartMaterial IRON = manual(new PartMaterial(
            rl("tconstruct", "iron"), REF_DURABILITY, REF_MINING_SPEED, 0));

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
