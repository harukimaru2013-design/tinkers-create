package tinkers_create.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import tinkers_create.TinkersCreate;
import tinkers_create.item.MachinePartItem;
import tinkers_create.item.MaterialCasingBlockItem;
import tinkers_create.item.MaterialShaftBlockItem;
import tinkers_create.part.MachinePart;
import tinkers_create.part.PartAssembly;
import tinkers_create.part.PartMaterials;
import tinkers_create.part.PartType;
import tinkers_create.part.TicMaterialBridge;
import tinkers_create.registry.TCRecipeSerializers;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;

/**
 * Tinker Station 用の「機械の組み立て」レシピ。
 * ツールスロットは空、素材スロットに素材ケーシング(ブロック)/金属ブロック/素材シャフト(ブロック)を1個ずつ入れると、
 * パーツ情報(NBT)付きの完成品が出る。
 */
public class MachineAssemblyRecipe implements ITinkerStationRecipe {

    public static final TagKey<Item> PRESS_CORE_BLOCKS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "press_core_blocks"));

    private static final Map<ResourceLocation, ResourceLocation> DIRECT_BLOCK_MATERIALS = Map.of(
            ResourceLocation.fromNamespaceAndPath("create", "brass_block"), PartMaterials.BRASS.id(),
            ResourceLocation.fromNamespaceAndPath("create", "andesite_alloy_block"), PartMaterials.ANDESITE_ALLOY.id()
    );

    private final ResourceLocation id;
    private final Item result;
    /** 固定コアアイテムを使う場合の指定。null の場合は金属ブロック(#tinkers_create:press_core_blocks)から素材を解決する。 */
    @Nullable
    private final Item coreItem;

    public MachineAssemblyRecipe(ResourceLocation id, Item result, @Nullable Item coreItem) {
        this.id = id;
        this.result = result;
        this.coreItem = coreItem;
    }

    public Item getResultItem() {
        return result;
    }

    @Nullable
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
            if (stack.getItem() instanceof MaterialCasingBlockItem casingItem) {
                MaterialVariantId mat = casingItem.getMaterial(stack);
                if (MaterialId.UNKNOWN.equals(mat) || frame != null) {
                    return null;
                }
                frame = new MachinePart(PartType.FRAME, mat.getId());
                continue;
            }
            if (stack.getItem() instanceof MaterialShaftBlockItem shaftItem) {
                MaterialVariantId mat = shaftItem.getMaterial(stack);
                if (MaterialId.UNKNOWN.equals(mat) || drivetrain != null) {
                    return null;
                }
                drivetrain = new MachinePart(PartType.DRIVETRAIN, mat.getId());
                continue;
            }
            if (coreItem == null) {
                ResourceLocation blockMat = resolveCoreBlockMaterial(stack);
                if (blockMat != null) {
                    if (core != null) {
                        return null;
                    }
                    core = new MachinePart(PartType.CORE, blockMat);
                    continue;
                }
                return null;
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
                case FRAME, DRIVETRAIN -> {
                    return null; // ケーシング・シャフトはブロック版を使用する
                }
                case CORE -> {
                    if (core != null || stack.getItem() != coreItem) return null;
                    core = part;
                }
            }
        }
        if (frame == null || core == null || drivetrain == null) {
            return null;
        }
        return new PartAssembly(frame, core, drivetrain);
    }

    /**
     * #tinkers_create:press_core_blocks に含まれるブロックから対応する TiC / Create 素材IDを解決する。
     */
    @Nullable
    private static ResourceLocation resolveCoreBlockMaterial(ItemStack stack) {
        if (!stack.is(PRESS_CORE_BLOCKS)) {
            return null;
        }
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId != null && DIRECT_BLOCK_MATERIALS.containsKey(itemId)) {
            return DIRECT_BLOCK_MATERIALS.get(itemId);
        }
        if (stack.is(Items.IRON_BLOCK)) {
            return PartMaterials.IRON.id();
        }
        if (stack.is(Items.COPPER_BLOCK)) {
            return ResourceLocation.fromNamespaceAndPath("tconstruct", "copper");
        }
        if (stack.is(Items.GOLD_BLOCK)) {
            return ResourceLocation.fromNamespaceAndPath("tconstruct", "gold");
        }

        Optional<String> matNameOpt = stack.getTags()
                .map(TagKey::location)
                .filter(loc -> "forge".equals(loc.getNamespace()) && loc.getPath().startsWith("storage_blocks/"))
                .map(loc -> loc.getPath().substring("storage_blocks/".length()))
                .findFirst();
        String matName = matNameOpt.orElseGet(() -> {
            if (itemId != null && itemId.getPath().endsWith("_block")) {
                return itemId.getPath().substring(0, itemId.getPath().length() - "_block".length());
            }
            return null;
        });
        if (matName == null || matName.isEmpty()) {
            return null;
        }
        if ("brass".equals(matName)) {
            return PartMaterials.BRASS.id();
        }
        if ("andesite_alloy".equals(matName)) {
            return PartMaterials.ANDESITE_ALLOY.id();
        }
        if (TicMaterialBridge.isTinkersLoaded() && MaterialRegistry.isFullyLoaded()) {
            ResourceLocation preferred = null;
            for (IMaterial mat : MaterialRegistry.getInstance().getAllMaterials()) {
                MaterialId id = mat.getIdentifier();
                if (matName.equals(id.getPath())) {
                    if ("tconstruct".equals(id.getNamespace())) {
                        return id;
                    }
                    if (preferred == null) {
                        preferred = id;
                    }
                }
            }
            if (preferred != null) {
                return preferred;
            }
            return null; // TiC に登録されていない素材は組み立て対象外にする
        }
        return ResourceLocation.fromNamespaceAndPath("tconstruct", matName);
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
