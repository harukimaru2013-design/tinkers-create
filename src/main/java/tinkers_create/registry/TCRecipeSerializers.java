package tinkers_create.registry;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import tinkers_create.TinkersCreate;
import tinkers_create.recipe.MachineAssemblyRecipe;
import tinkers_create.recipe.MachineAssemblySerializer;

public final class TCRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, TinkersCreate.MODID);

    public static final RegistryObject<RecipeSerializer<MachineAssemblyRecipe>> MACHINE_ASSEMBLY =
            SERIALIZERS.register("machine_assembly", MachineAssemblySerializer::new);

    public static final RegistryObject<RecipeSerializer<tinkers_create.recipe.SearedAlloyRecipe>> SEARED_ALLOY =
            SERIALIZERS.register("seared_alloy", tinkers_create.recipe.SearedAlloyRecipe.Serializer::new);

    private TCRecipeSerializers() {}
}
