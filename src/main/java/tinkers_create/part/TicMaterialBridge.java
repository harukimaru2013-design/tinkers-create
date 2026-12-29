package tinkers_create.part;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

import java.util.List;
import java.util.Optional;

public final class TicMaterialBridge {

    private static final String TCONSTRUCT_MODID = "tconstruct";

    public static final MaterialStatsId DRIVETRAIN_STAT =
            StatlessMaterialStats.BINDING.getIdentifier();

    private static final List<ResourceLocation> FORTUNE_LIKE_TRAITS = List.of(
            ResourceLocation.fromNamespaceAndPath("tconstruct", "fortune"),
            ResourceLocation.fromNamespaceAndPath("tconstruct", "fortunate"),
            ResourceLocation.fromNamespaceAndPath("tconstruct", "looting"),
            ResourceLocation.fromNamespaceAndPath("tconstruct", "looter"),
            ResourceLocation.fromNamespaceAndPath("ticex", "cosmic_luck")
    );

    public static boolean isTinkersLoaded() {
        return ModList.get().isLoaded(TCONSTRUCT_MODID);
    }

    public static Optional<HeadMaterialStats> getHeadStats(ResourceLocation materialId) {
        if (!isTinkersLoaded()) {
            return Optional.empty();
        }
        try {
            return MaterialRegistry.getInstance().getMaterialStats(new MaterialId(materialId), HeadMaterialStats.ID);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public static int getCoreFortuneLikeLevel(ResourceLocation materialId) {
        if (!isTinkersLoaded()) {
            return 0;
        }
        try {
            List<ModifierEntry> traits = MaterialRegistry.getInstance().getTraits(new MaterialId(materialId), HeadMaterialStats.ID);
            int total = 0;
            for (ModifierEntry entry : traits) {
                if (FORTUNE_LIKE_TRAITS.contains(entry.getId())) {
                    total += entry.getLevel();
                }
            }
            return total;
        } catch (Exception e) {
            return 0;
        }
    }

    private TicMaterialBridge() {}
}
