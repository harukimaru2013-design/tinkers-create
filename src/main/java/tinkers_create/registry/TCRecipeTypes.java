package tinkers_create.registry;

import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import tinkers_create.TinkersCreate;
import tinkers_create.recipe.SearedAlloyRecipe;

public final class TCRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, TinkersCreate.MODID);

    public static final RegistryObject<RecipeType<SearedAlloyRecipe>> SEARED_ALLOY =
            RECIPE_TYPES.register("seared_alloy", () -> RecipeType.simple(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "seared_alloy")));

    private TCRecipeTypes() {}
}
