package tinkers_create.machine;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.Collections;
import java.util.Map;
import tinkers_create.part.PartAssembly;

import javax.annotation.Nullable;

public interface IAssembledMachine {

    PartAssembly getParts();

    void setParts(PartAssembly parts);

    default void initFromStack(ItemStack stack) {
        PartAssembly fromStack = PartAssembly.readFromStack(stack);
        if (fromStack != null) {
            setParts(fromStack);
        }
    }

    default void writeToStack(ItemStack stack) {
        getParts().writeToStack(stack);
    }

    default boolean shouldEmitSpectralLight() {
        return false;
    }

    @Nullable
    default Map<ResourceLocation, Integer> getCachedTraits() {
        return Collections.emptyMap();
    }

    default MachineTraitEffects.TraitState getTraitState() {
        return null;
    }
}
