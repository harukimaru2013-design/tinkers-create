package tinkers_create.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.mantle.recipe.ingredient.FluidIngredient;
import slimeknights.tconstruct.library.recipe.alloying.IMutableAlloyTank;
import tinkers_create.registry.TCRecipeSerializers;
import tinkers_create.registry.TCRecipeTypes;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public class SearedAlloyRecipe implements Recipe<IMutableAlloyTank> {

    private final ResourceLocation id;
    private final List<FluidIngredient> inputs;
    private final FluidStack output;
    private final int temperature;
    private final int duration;

    public SearedAlloyRecipe(ResourceLocation id, List<FluidIngredient> inputs,
                             FluidStack output, int temperature, int duration) {
        this.id = id;
        this.inputs = List.copyOf(inputs);
        this.output = output.copy();
        this.temperature = temperature;
        this.duration = Math.max(1, duration);
    }

    public List<FluidIngredient> getInputs() {
        return inputs;
    }

    public FluidStack getOutputFluid() {
        return output.copy();
    }

    public int getTemperature() {
        return temperature;
    }

    public int getDuration() {
        return duration;
    }

    @Override
    public boolean matches(IMutableAlloyTank tank, Level level) {
        if (tank.getTemperature() < temperature || inputs.isEmpty()) {
            return false;
        }
        int tankCount = tank.getTanks();
        BitSet used = new BitSet(tankCount);
        for (FluidIngredient ingredient : inputs) {
            boolean matched = false;
            for (int i = 0; i < tankCount; i++) {
                if (used.get(i)) {
                    continue;
                }
                FluidStack inTank = tank.getFluidInTank(i);
                if (!inTank.isEmpty() && ingredient.test(inTank)) {
                    used.set(i);
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    public boolean canPerform(IMutableAlloyTank tank) {
        int removed = 0;
        int tankCount = tank.getTanks();
        BitSet used = new BitSet(tankCount);
        for (FluidIngredient ingredient : inputs) {
            for (int i = 0; i < tankCount; i++) {
                if (used.get(i)) {
                    continue;
                }
                FluidStack inTank = tank.getFluidInTank(i);
                if (!inTank.isEmpty() && ingredient.test(inTank)) {
                    removed += ingredient.getAmount(inTank.getFluid());
                    used.set(i);
                    break;
                }
            }
        }
        return tank.canFit(output, removed);
    }

    public void performRecipe(IMutableAlloyTank tank) {
        int tankCount = tank.getTanks();
        List<FluidStack> toDrain = new ArrayList<>(inputs.size());
        BitSet used = new BitSet(tankCount);
        for (FluidIngredient ingredient : inputs) {
            for (int i = 0; i < tankCount; i++) {
                if (used.get(i)) {
                    continue;
                }
                FluidStack inTank = tank.getFluidInTank(i);
                if (!inTank.isEmpty() && ingredient.test(inTank)) {
                    int amt = ingredient.getAmount(inTank.getFluid());
                    toDrain.add(new FluidStack(inTank.getFluid(), amt));
                    used.set(i);
                    break;
                }
            }
        }
        for (FluidStack drain : toDrain) {
            tank.drain(drain.getAmount(), drain);
        }
        tank.fill(output.copy());
    }

    @Override
    public ItemStack assemble(IMutableAlloyTank tank, RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TCRecipeSerializers.SEARED_ALLOY.get();
    }

    @Override
    public RecipeType<?> getType() {
        return TCRecipeTypes.SEARED_ALLOY.get();
    }

    public static class Serializer implements RecipeSerializer<SearedAlloyRecipe> {

        @Override
        public SearedAlloyRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray inputArr = GsonHelper.getAsJsonArray(json, "inputs");
            List<FluidIngredient> inputs = new ArrayList<>(inputArr.size());
            for (JsonElement el : inputArr) {
                inputs.add(FluidIngredient.deserialize(el, "inputs"));
            }

            JsonObject resultObj = GsonHelper.getAsJsonObject(json, "result");
            ResourceLocation fluidId = ResourceLocation.parse(GsonHelper.getAsString(resultObj, "fluid"));
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(fluidId);
            if (fluid == null) {
                throw new IllegalArgumentException("Unknown fluid in seared_alloy recipe " + id + ": " + fluidId);
            }
            int amount = GsonHelper.getAsInt(resultObj, "amount");
            FluidStack output = new FluidStack(fluid, amount);

            int temperature = GsonHelper.getAsInt(json, "temperature");
            int duration = GsonHelper.getAsInt(json, "duration", 4);
            return new SearedAlloyRecipe(id, inputs, output, temperature, duration);
        }

        @Nullable
        @Override
        public SearedAlloyRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<FluidIngredient> inputs = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                inputs.add(FluidIngredient.read(buf));
            }
            FluidStack output = buf.readFluidStack();
            int temperature = buf.readVarInt();
            int duration = buf.readVarInt();
            return new SearedAlloyRecipe(id, inputs, output, temperature, duration);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, SearedAlloyRecipe recipe) {
            buf.writeVarInt(recipe.inputs.size());
            for (FluidIngredient ingredient : recipe.inputs) {
                ingredient.write(buf);
            }
            buf.writeFluidStack(recipe.output);
            buf.writeVarInt(recipe.temperature);
            buf.writeVarInt(recipe.duration);
        }
    }
}
