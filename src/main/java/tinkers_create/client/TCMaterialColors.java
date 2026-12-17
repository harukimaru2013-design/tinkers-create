package tinkers_create.client;

import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.materials.definition.MaterialId;

import java.util.Map;

/** 素材ID → 表示色(RGB)。TiCの素材はTiC側の色、Create素材などは手動テーブル。 */
public final class TCMaterialColors {

    private static final Map<ResourceLocation, Integer> MANUAL = Map.of(
            ResourceLocation.fromNamespaceAndPath("create", "brass"), 0xD9A441,
            ResourceLocation.fromNamespaceAndPath("create", "andesite_alloy"), 0x8E8E88
    );

    public static int get(ResourceLocation materialId) {
        return MaterialRenderInfoLoader.INSTANCE
                .getRenderInfo(new MaterialId(materialId))
                .map(info -> info.vertexColor() & 0xFFFFFF)
                .orElseGet(() -> MANUAL.getOrDefault(materialId, 0xFFFFFF));
    }

    private TCMaterialColors() {}
}
