package tinkers_create.part;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.material.MaterialRecipe;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class TicMaterialBlockHelper {

    private static final Map<ResourceLocation, ResourceLocation> DIRECT_BLOCK_MATERIALS = Map.of(
            ResourceLocation.fromNamespaceAndPath("create", "brass_block"), PartMaterials.BRASS.id(),
            ResourceLocation.fromNamespaceAndPath("create", "andesite_alloy_block"), PartMaterials.ANDESITE_ALLOY.id(),
            ResourceLocation.fromNamespaceAndPath("avaritia", "infinity"), ResourceLocation.fromNamespaceAndPath("ticex", "infinity"),
            ResourceLocation.fromNamespaceAndPath("avaritia", "crystal_matrix"), ResourceLocation.fromNamespaceAndPath("ticex", "crystal_matrix"),
            ResourceLocation.fromNamespaceAndPath("avaritia", "neutron"), ResourceLocation.fromNamespaceAndPath("ticex", "neutron")
    );

    private static final Map<Item, ResourceLocation> CACHE = new ConcurrentHashMap<>();
    private static volatile RecipeManager cachedManager;
    private static volatile boolean cacheReady = false;

    private TicMaterialBlockHelper() {}

    public static void clearCache() {
        CACHE.clear();
        cachedManager = null;
        cacheReady = false;
    }

    public static synchronized void ensureCache(@Nullable Level level) {
        if (level == null || !TicMaterialBridge.isTinkersLoaded()) {
            return;
        }
        RecipeManager manager = level.getRecipeManager();
        if (cacheReady && cachedManager == manager) {
            return;
        }
        CACHE.clear();
        for (MaterialRecipe recipe : manager.getAllRecipesFor(TinkerRecipeTypes.MATERIAL.get())) {
            MaterialId matId = recipe.getMaterial().getId();
            if (MaterialId.UNKNOWN.equals(matId)) {
                continue;
            }
            for (ItemStack candidate : recipe.getIngredient().getItems()) {
                if (candidate.isEmpty() || !(candidate.getItem() instanceof BlockItem)) {
                    continue;
                }
                Item item = candidate.getItem();
                if (item instanceof IMaterialItem) {
                    continue;
                }
                ResourceLocation existing = CACHE.get(item);
                if (existing == null || (!"tconstruct".equals(existing.getNamespace()) && "tconstruct".equals(matId.getNamespace()))) {
                    CACHE.put(item, matId);
                }
            }
        }
        cachedManager = manager;
        cacheReady = true;
    }

    @Nullable
    public static ResourceLocation resolve(@Nullable Level level, ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) {
            return null;
        }
        if (stack.getItem() instanceof IMaterialItem) {
            return null;
        }

        ResourceLocation direct = resolveDirect(stack);
        if (direct != null) {
            return direct;
        }

        if (level != null) {
            ensureCache(level);
        }
        ResourceLocation cached = CACHE.get(stack.getItem());
        if (cached != null) {
            return cached;
        }

        return resolveByStorageTagOrName(stack);
    }

    @Nullable
    private static ResourceLocation resolveDirect(ItemStack stack) {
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
        return null;
    }

    @Nullable
    private static ResourceLocation resolveByStorageTagOrName(ItemStack stack) {
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        Optional<String> matNameOpt = stack.getTags()
                .map(TagKey::location)
                .filter(loc -> "forge".equals(loc.getNamespace()) && loc.getPath().startsWith("storage_blocks/"))
                .map(loc -> loc.getPath().substring("storage_blocks/".length()))
                .findFirst();
        if (matNameOpt.isEmpty()) {
            return null;
        }
        String matName = matNameOpt.get();
        if (matName.isEmpty()) {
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
            return preferred;
        }
        return itemId != null ? ResourceLocation.fromNamespaceAndPath("tconstruct", matName) : null;
    }
}
