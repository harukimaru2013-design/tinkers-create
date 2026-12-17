package tinkers_create.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;

public class MachineAssemblySerializer implements RecipeSerializer<MachineAssemblyRecipe> {

    @Override
    public MachineAssemblyRecipe fromJson(ResourceLocation id, JsonObject json) {
        Item result = item(GsonHelper.getAsString(json, "result"));
        Item core = item(GsonHelper.getAsString(json, "core_item"));
        return new MachineAssemblyRecipe(id, result, core);
    }

    @Override
    public MachineAssemblyRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
        return new MachineAssemblyRecipe(id, buf.readRegistryIdUnsafe(ForgeRegistries.ITEMS),
                buf.readRegistryIdUnsafe(ForgeRegistries.ITEMS));
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf, MachineAssemblyRecipe recipe) {
        buf.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, recipe.getResultItem());
        buf.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, recipe.getCoreItem());
    }

    private static Item item(String name) {
        ResourceLocation key = ResourceLocation.tryParse(name);
        if (key == null || !ForgeRegistries.ITEMS.containsKey(key)) {
            throw new JsonSyntaxException("Unknown item '" + name + "'");
        }
        return ForgeRegistries.ITEMS.getValue(key);
    }
}
