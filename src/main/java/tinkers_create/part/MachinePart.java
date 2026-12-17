package tinkers_create.part;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/**
 * 「種別 + 素材」の組み合わせ1つ分。アイテムNBT・ブロックエンティティNBT双方で使う。
 */
public record MachinePart(PartType type, ResourceLocation materialId) {

    private static final String KEY_TYPE = "Type";
    private static final String KEY_MATERIAL = "Material";

    public PartMaterial material() {
        return PartMaterials.getOrDefault(materialId);
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putString(KEY_TYPE, type.serializedName());
        tag.putString(KEY_MATERIAL, materialId.toString());
        return tag;
    }

    public static MachinePart read(CompoundTag tag) {
        PartType type = PartType.valueOf(tag.getString(KEY_TYPE).toUpperCase());
        ResourceLocation material = ResourceLocation.tryParse(tag.getString(KEY_MATERIAL));
        if (material == null) {
            material = PartMaterials.IRON.id();
        }
        return new MachinePart(type, material);
    }
}
