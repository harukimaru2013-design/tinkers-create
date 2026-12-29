package tinkers_create.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

public class MachineAssemblySerializer implements RecipeSerializer<MachineAssemblyRecipe> {

    @Override
    public MachineAssemblyRecipe fromJson(ResourceLocation id, JsonObject json) {
        Item result = item(GsonHelper.getAsString(json, "result"));
        @Nullable Item core = json.has("core_item") ? item(GsonHelper.getAsString(json, "core_item")) : null;
        TagKey<Item> coreTag = json.has("core_tag")
                ? ItemTags.create(tagLoc(GsonHelper.getAsString(json, "core_tag")))
                : MachineAssemblyRecipe.PRESS_CORE_BLOCKS;
        @Nullable Item drivetrain = json.has("drivetrain_item")
                ? item(GsonHelper.getAsString(json, "drivetrain_item"))
                : null;
        @Nullable Item extra = json.has("extra_item")
                ? item(GsonHelper.getAsString(json, "extra_item"))
                : null;
        return new MachineAssemblyRecipe(id, result, core, coreTag, drivetrain, extra);
    }

    @Override
    public MachineAssemblyRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
        Item result = buf.readRegistryIdUnsafe(ForgeRegistries.ITEMS);
        Item core = buf.readBoolean() ? buf.readRegistryIdUnsafe(ForgeRegistries.ITEMS) : null;
        TagKey<Item> coreTag = ItemTags.create(buf.readResourceLocation());
        Item drivetrain = buf.readBoolean() ? buf.readRegistryIdUnsafe(ForgeRegistries.ITEMS) : null;
        Item extra = buf.readBoolean() ? buf.readRegistryIdUnsafe(ForgeRegistries.ITEMS) : null;
        return new MachineAssemblyRecipe(id, result, core, coreTag, drivetrain, extra);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf, MachineAssemblyRecipe recipe) {
        buf.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, recipe.getResultItem());
        Item core = recipe.getCoreItem();
        buf.writeBoolean(core != null);
        if (core != null) {
            buf.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, core);
        }
        buf.writeResourceLocation(recipe.getCoreTag().location());
        Item drivetrain = recipe.getDrivetrainItem();
        buf.writeBoolean(drivetrain != null);
        if (drivetrain != null) {
            buf.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, drivetrain);
        }
        Item extra = recipe.getExtraItem();
        buf.writeBoolean(extra != null);
        if (extra != null) {
            buf.writeRegistryIdUnsafe(ForgeRegistries.ITEMS, extra);
        }
    }

    private static ResourceLocation tagLoc(String name) {
        ResourceLocation key = ResourceLocation.tryParse(name);
        if (key == null) {
            throw new JsonSyntaxException("Invalid tag '" + name + "'");
        }
        return key;
    }

    private static Item item(String name) {
        ResourceLocation key = ResourceLocation.tryParse(name);
        if (key == null || !ForgeRegistries.ITEMS.containsKey(key)) {
            throw new JsonSyntaxException("Unknown item '" + name + "'");
        }
        return ForgeRegistries.ITEMS.getValue(key);
    }
}
