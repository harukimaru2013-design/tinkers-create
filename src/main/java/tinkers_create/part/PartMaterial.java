package tinkers_create.part;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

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
