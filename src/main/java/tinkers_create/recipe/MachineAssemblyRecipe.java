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
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.TinkersCreate;
import tinkers_create.item.MaterialCasingBlockItem;
import tinkers_create.item.MaterialShaftBlockItem;
import tinkers_create.part.MachinePart;
import tinkers_create.part.PartAssembly;
import tinkers_create.part.PartMaterials;
import tinkers_create.part.PartType;
import tinkers_create.part.TicMaterialBlockHelper;
import tinkers_create.part.TicMaterialBridge;
import tinkers_create.registry.TCRecipeSerializers;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;

public class MachineAssemblyRecipe implements ITinkerStationRecipe {

    public static final TagKey<Item> PRESS_CORE_BLOCKS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "press_core_blocks"));

    public static final TagKey<Item> MIXER_CORE_BLOCKS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "mixer_core_blocks"));

    private static final Map<ResourceLocation, ResourceLocation> DIRECT_BLOCK_MATERIALS = Map.of(
            ResourceLocation.fromNamespaceAndPath("create", "brass_block"), PartMaterials.BRASS.id(),
            ResourceLocation.fromNamespaceAndPath("create", "andesite_alloy_block"), PartMaterials.ANDESITE_ALLOY.id(),
            ResourceLocation.fromNamespaceAndPath("avaritia", "infinity"), ResourceLocation.fromNamespaceAndPath("ticex", "infinity"),
            ResourceLocation.fromNamespaceAndPath("avaritia", "crystal_matrix"), ResourceLocation.fromNamespaceAndPath("ticex", "crystal_matrix"),
            ResourceLocation.fromNamespaceAndPath("avaritia", "neutron"), ResourceLocation.fromNamespaceAndPath("ticex", "neutron")
    );

    private final ResourceLocation id;
    private final Item result;
    @Nullable
    private final Item coreItem;
    private final TagKey<Item> coreTag;
    @Nullable
    private final Item drivetrainItem;
    @Nullable
    private final Item extraItem;

    public MachineAssemblyRecipe(ResourceLocation id, Item result, @Nullable Item coreItem) {
        this(id, result, coreItem, PRESS_CORE_BLOCKS, null, null);
    }

    public MachineAssemblyRecipe(ResourceLocation id, Item result, @Nullable Item coreItem,
                                 TagKey<Item> coreTag, @Nullable Item drivetrainItem) {
        this(id, result, coreItem, coreTag, drivetrainItem, null);
    }

    public MachineAssemblyRecipe(ResourceLocation id, Item result, @Nullable Item coreItem,
                                 TagKey<Item> coreTag, @Nullable Item drivetrainItem,
                                 @Nullable Item extraItem) {
        this.id = id;
        this.result = result;
        this.coreItem = coreItem;
        this.coreTag = coreTag;
        this.drivetrainItem = drivetrainItem;
        this.extraItem = extraItem;
    }

    public Item getResultItem() {
        return result;
    }

    @Nullable
    public Item getCoreItem() {
        return coreItem;
    }

    public TagKey<Item> getCoreTag() {
        return coreTag;
    }

    @Nullable
    public Item getDrivetrainItem() {
        return drivetrainItem;
    }

    @Nullable
    public Item getExtraItem() {
        return extraItem;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TCRecipeSerializers.MACHINE_ASSEMBLY.get();
    }

    @Nullable
    private PartAssembly findAssembly(ITinkerStationContainer inv, @Nullable Level level) {
        MachinePart frame = null;
        MachinePart core = null;
        MachinePart drivetrain = null;
        boolean hasExtra = (extraItem == null);

        for (int i = 0; i < inv.getInputCount(); i++) {
            ItemStack stack = inv.getInput(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (extraItem != null && stack.is(extraItem)) {
                if (hasExtra) {
                    return null;
                }
                hasExtra = true;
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
            if (isDrivetrainItem(stack)) {
                MaterialVariantId mat = ((IMaterialItem) stack.getItem()).getMaterial(stack);
                if (MaterialId.UNKNOWN.equals(mat) || drivetrain != null) {
                    return null;
                }
                drivetrain = new MachinePart(PartType.DRIVETRAIN, mat.getId());
                continue;
            }
            if (coreItem != null) {
                if (stack.is(coreItem) && stack.getItem() instanceof IMaterialItem matItem) {
                    MaterialVariantId mat = matItem.getMaterial(stack);
                    if (MaterialId.UNKNOWN.equals(mat) || core != null) {
                        return null;
                    }
                    core = new MachinePart(PartType.CORE, mat.getId());
                    continue;
                }
            } else {
                ResourceLocation blockMat = TicMaterialBlockHelper.resolve(level, stack);
                if (blockMat == null) {
                    blockMat = resolveCoreBlockMaterial(stack, coreTag);
                }
                if (blockMat != null) {
                    if (core != null) {
                        return null;
                    }
                    core = new MachinePart(PartType.CORE, blockMat);
                    continue;
                }
            }
            return null;
        }
        if (frame == null || core == null || drivetrain == null || !hasExtra) {
            return null;
        }
        return new PartAssembly(frame, core, drivetrain);
    }

    private boolean isDrivetrainItem(ItemStack stack) {
        if (drivetrainItem != null) {
            return stack.is(drivetrainItem) && stack.getItem() instanceof IMaterialItem;
        }
        return stack.getItem() instanceof MaterialShaftBlockItem;
    }

    @Nullable
    private static ResourceLocation resolveCoreBlockMaterial(ItemStack stack, TagKey<Item> tag) {
        if (!stack.is(tag)) {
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
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath("tconstruct", matName);
    }

    @Override
    public boolean matches(ITinkerStationContainer inv, Level level) {
        return inv.getTinkerableStack().isEmpty() && findAssembly(inv, level) != null;
    }

    @Override
    public RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inv, RegistryAccess access) {
        PartAssembly assembly = findAssembly(inv, null);
        if (assembly == null) {
            return RecipeResult.pass();
        }
        ItemStack out = assembly.writeToStack(new ItemStack(result));
        if (out.getItem() instanceof IModifiable modifiable) {
            ToolStack.ensureInitialized(out, modifiable.getToolDefinition());
        }
        return LazyToolStack.success(out);
    }
}
