package tinkers_create.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import tinkers_create.item.MachinePartItem;
import tinkers_create.part.MachinePart;
import tinkers_create.part.PartAssembly;
import tinkers_create.part.PartType;
import tinkers_create.registry.TCRecipeSerializers;

import javax.annotation.Nullable;

/**
 * Tinker Station 用の「機械の組み立て」レシピ。
 * ツールスロットは空、素材スロットにケーシング/加工プレート/バインドを1個ずつ入れると、
 * パーツ情報(NBT)付きの完成品が出る。
 */
public class MachineAssemblyRecipe implements ITinkerStationRecipe {

    private final ResourceLocation id;
    private final Item result;
    /** この機械に使う加工プレートのアイテム(例: press_head_part)。機械ごとに違うコアを区別する。 */
    private final Item coreItem;

    public MachineAssemblyRecipe(ResourceLocation id, Item result, Item coreItem) {
        this.id = id;
        this.result = result;
        this.coreItem = coreItem;
    }

    public Item getResultItem() {
        return result;
    }

    public Item getCoreItem() {
        return coreItem;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TCRecipeSerializers.MACHINE_ASSEMBLY.get();
    }

    /** 入力から3パーツを取り出す。条件を満たさなければ null。 */
    @Nullable
    private PartAssembly findAssembly(ITinkerStationContainer inv) {
        MachinePart frame = null;
        MachinePart core = null;
        MachinePart drivetrain = null;

        for (int i = 0; i < inv.getInputCount(); i++) {
            ItemStack stack = inv.getInput(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!(stack.getItem() instanceof MachinePartItem partItem)) {
                return null; // パーツ以外が混ざっていたら不成立
            }
            MachinePart part = partItem.getPart(stack);
            if (part == null) {
                return null;
            }
            PartType type = partItem.getPartType();
            switch (type) {
                case FRAME -> {
                    if (frame != null) return null; // 同種を2つ入れるのは不可
                    frame = part;
                }
                case CORE -> {
                    if (core != null || stack.getItem() != coreItem) return null;
                    core = part;
                }
                case DRIVETRAIN -> {
                    if (drivetrain != null) return null;
                    drivetrain = part;
                }
            }
        }
        if (frame == null || core == null || drivetrain == null) {
            return null;
        }
        return new PartAssembly(frame, core, drivetrain);
    }

    @Override
    public boolean matches(ITinkerStationContainer inv, Level level) {
        // ツールスロットは空であること(ツール作成と同じ使い方)
        return inv.getTinkerableStack().isEmpty() && findAssembly(inv) != null;
    }

    @Override
    public RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inv, RegistryAccess access) {
        PartAssembly assembly = findAssembly(inv);
        if (assembly == null) {
            return RecipeResult.pass();
        }
        ItemStack out = assembly.writeToStack(new ItemStack(result));
        // 完成品をTiCの改造可能アイテムとして初期化し、Modifier Tableがスロットと統計を読めるようにする。
        if (out.getItem() instanceof IModifiable modifiable) {
            ToolStack.ensureInitialized(out, modifiable.getToolDefinition());
        }
        return LazyToolStack.success(out);
    }
}
