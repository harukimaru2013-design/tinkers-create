package tinkers_create.client.book;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import slimeknights.mantle.client.book.data.BookData;
import slimeknights.mantle.client.book.data.PageData;
import slimeknights.mantle.client.book.data.SectionData;
import slimeknights.mantle.client.book.data.content.ContentListing;
import slimeknights.mantle.client.book.data.content.ContentText;
import slimeknights.mantle.client.book.data.element.ImageData;
import slimeknights.mantle.client.book.data.element.IngredientData;
import slimeknights.mantle.client.book.data.element.TextData;
import slimeknights.mantle.client.book.transformer.BookTransformer;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;
import tinkers_create.client.TCMaterialColors;
import tinkers_create.machine.MachineTraitEffects;
import tinkers_create.part.PartAssembly;
import tinkers_create.part.PartMaterial;
import tinkers_create.part.PartMaterials;
import tinkers_create.registry.TCItems;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class MetalGearGuideTransformer extends BookTransformer {

    private static final int ENTRIES_PER_FIRST_LISTING_PAGE = 10;
    private static final int ENTRIES_PER_LISTING_PAGE = 14;
    private static final String INTRO_SECTION = "intro";
    private static final String SECTION_NAME = "materials";

    private static final ResourceLocation IRON_ID = ResourceLocation.fromNamespaceAndPath("tconstruct", "iron");
    private static final ResourceLocation INFINITY_ID = ResourceLocation.fromNamespaceAndPath("ticex", "infinity");

    private static final List<ResourceLocation> EXTRA_MATERIALS = List.of(
            ResourceLocation.fromNamespaceAndPath("create", "andesite_alloy"),
            ResourceLocation.fromNamespaceAndPath("create", "brass")
    );

    @Override
    public void transform(BookData book) {
        SectionData intro = book.findSection(INTRO_SECTION);
        if (intro != null) {
            intro.icon = createIcon(createMaterialStack(TCItems.MATERIAL_GEAR.get(), IRON_ID));
        }

        if (book.findSection(SECTION_NAME) != null) {
            return;
        }

        SectionData section = new SectionData(true);
        section.name = SECTION_NAME;
        section.parent = book;
        section.icon = createIcon(createMaterialStack(TCItems.MATERIAL_CASING.get(), INFINITY_ID));
        section.pages = new ArrayList<>();

        List<ResourceLocation> materialIds = collectMaterialIds();
        if (materialIds.isEmpty()) {
            PageData emptyPage = new PageData(true);
            emptyPage.name = "materials_empty";
            emptyPage.parent = section;
            ContentText content = new ContentText();
            content.parent = emptyPage;
            content.title = tr("book.tinkers_create.metal_gear_guide.materials_title", "汎用素材");
            content.text = new TextData[]{
                    new TextData(tr("book.tinkers_create.metal_gear_guide.materials_not_loaded",
                            "素材データはまだ読み込み中です。ワールドに入った後にもう一度本を開いてください。"))
            };
            emptyPage.content = content;
            section.pages.add(emptyPage);
            book.sections.add(section);
            return;
        }

        List<PageData> materialPages = new ArrayList<>();
        for (ResourceLocation id : materialIds) {
            materialPages.add(buildMaterialPage(section, id));
        }

        String baseTitle = tr("book.tinkers_create.metal_gear_guide.materials_index", "汎用素材");
        String subText = tr("book.tinkers_create.metal_gear_guide.materials_subtext",
                "組み立て済み機械を作成するために使用される素材です。");

        List<int[]> pageRanges = new ArrayList<>();
        int cursor = 0;
        if (!materialPages.isEmpty()) {
            int end = Math.min(ENTRIES_PER_FIRST_LISTING_PAGE, materialPages.size());
            pageRanges.add(new int[]{cursor, end});
            cursor = end;
        }
        while (cursor < materialPages.size()) {
            int end = Math.min(cursor + ENTRIES_PER_LISTING_PAGE, materialPages.size());
            pageRanges.add(new int[]{cursor, end});
            cursor = end;
        }

        for (int i = 0; i < pageRanges.size(); i++) {
            int start = pageRanges.get(i)[0];
            int end = pageRanges.get(i)[1];

            PageData listingPage = new PageData(true);
            listingPage.name = "materials_index_" + (i + 1);
            listingPage.parent = section;

            ContentListing listing = new ContentListing();
            listing.parent = listingPage;
            listing.title = pageRanges.size() > 1
                    ? baseTitle + " (" + (i + 1) + "/" + pageRanges.size() + ")"
                    : baseTitle;
            if (i == 0) {
                listing.subText = subText;
            }

            for (int j = start; j < end; j++) {
                PageData mp = materialPages.get(j);
                listing.addEntry(mp.getTitle(), mp);
            }
            listingPage.content = listing;
            section.pages.add(listingPage);
        }

        section.pages.addAll(materialPages);
        book.sections.add(section);
    }

    private static ImageData createIcon(ItemStack stack) {
        ImageData icon = new ImageData();
        icon.item = IngredientData.getItemStackData(stack.isEmpty() ? new ItemStack(Items.IRON_INGOT) : stack);
        icon.width = 32;
        icon.height = 32;
        return icon;
    }

    private static ItemStack createMaterialStack(Item item, ResourceLocation materialId) {
        ItemStack stack = new ItemStack(item);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(IMaterialItem.MATERIAL_TAG, materialId.toString());
        return stack;
    }

    private static List<ResourceLocation> collectMaterialIds() {
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        if (ModList.get().isLoaded("tconstruct") && MaterialRegistry.isFullyLoaded()) {
            for (IMaterial material : MaterialRegistry.getMaterials()) {
                if (material != null && !material.isHidden()) {
                    ids.add(material.getIdentifier());
                }
            }
        }
        ids.addAll(EXTRA_MATERIALS);

        List<ResourceLocation> sorted = new ArrayList<>(ids);
        sorted.sort(Comparator.comparing(MetalGearGuideTransformer::getMaterialDisplayName, String::compareToIgnoreCase));
        return sorted;
    }

    private static PageData buildMaterialPage(SectionData section, ResourceLocation id) {
        PartMaterial mat = PartMaterials.getOrDefault(id);
        Map<ResourceLocation, Integer> traits = readTraits(id);

        float drivetrainStress = PartAssembly.drivetrainStressFactorOf(mat);
        float coreSpeed = mat.miningSpeed() / PartMaterials.REF_MINING_SPEED;

        MachineTraitEffects.RuntimeContext neutralCtx =
                MachineTraitEffects.RuntimeContext.basic(null, null, 16.0f, 1024.0f, null);
        MachineTraitEffects.EffectiveMultipliers traitEff = MachineTraitEffects.evaluate(traits, neutralCtx);

        boolean suZero = traitEff.suZero();
        float traitSuFactor = suZero ? 0.0f : (1.0f / Math.max(0.05f, traitEff.suEfficiency()));
        float traitRpmFactor = traitEff.rpmMultiplier();

        List<TextData> suLines = new ArrayList<>();
        addLine(suLines, String.format(Locale.ROOT, "×%.2f", drivetrainStress),
                drivetrainStress < 1.0f ? 0x1E8E3E : 0x333333, true, false);
        addLine(suLines, String.format(Locale.ROOT, "耐久度: %d", mat.durability()), 0x444444, false, false);
        if (traitEff.suZero()) {
            addLine(suLines, "特性補正: ×0.00", 0x0088CC, true, false);
        } else if (Math.abs(traitSuFactor - 1.0f) >= 0.005f) {
            addLine(suLines, String.format(Locale.ROOT, "特性補正: ×%.2f", traitSuFactor),
                    traitSuFactor < 1.0f ? 0x1E8E3E : 0xB83232, false, false);
        }

        List<TextData> rpmLines = new ArrayList<>();
        addLine(rpmLines, String.format(Locale.ROOT, "×%.2f", coreSpeed),
                coreSpeed > 1.0f ? 0x0077B6 : 0x333333, true, false);
        addLine(rpmLines, String.format(Locale.ROOT, "採掘速度: %.2f", mat.miningSpeed()), 0x444444, false, false);
        if (mat.fortuneLevel() > 0) {
            addLine(rpmLines, String.format(Locale.ROOT, "幸運系: Lv.%d", mat.fortuneLevel()), 0x0088AA, false, false);
        }
        if (Math.abs(traitRpmFactor - 1.0f) >= 0.005f) {
            addLine(rpmLines, String.format(Locale.ROOT, "特性補正: ×%.2f", traitRpmFactor),
                    traitRpmFactor > 1.0f ? 0x0077B6 : 0xB83232, false, false);
        }

        List<TextData> traitLines = new ArrayList<>();
        if (traits.isEmpty()) {
            addLine(traitLines, tr("book.tinkers_create.metal_gear_guide.traits_none", "能力なし"), 0x777777, false, true);
        } else {
            for (Map.Entry<ResourceLocation, Integer> e : traits.entrySet()) {
                ResourceLocation traitId = e.getKey();
                int lvl = e.getValue();
                String traitName = getTraitDisplayName(traitId);
                String nameText = lvl > 1 ? traitName + " Lv." + lvl : traitName;
                String desc = getTraitSummary(traitId);
                String tooltip = getTraitTooltip(traitId);

                TextData nameTd = new TextData(nameText);
                nameTd.underlined = true;
                nameTd.rgbColor = 0x222222;
                nameTd.linebreak = true;
                if (tooltip != null && !tooltip.isEmpty()) {
                    nameTd.tooltip = new Component[]{Component.literal(tooltip)};
                }
                traitLines.add(nameTd);

                if (!desc.isEmpty()) {
                    addLine(traitLines, desc, 0x444444, false, false);
                }
            }
        }

        PageData page = new PageData(true);
        page.name = "mat_" + id.getNamespace() + "_" + id.getPath();
        page.parent = section;

        MetalGearMaterialContent content = new MetalGearMaterialContent(
                getMaterialDisplayName(id),
                darkenForPaper(TCMaterialColors.get(id)),
                createMaterialStack(TCItems.MATERIAL_SHAFT.get(), id),
                createMaterialStack(TCItems.MATERIAL_GEAR.get(), id),
                createMaterialStack(TCItems.MATERIAL_CASING.get(), id),
                tr("book.tinkers_create.metal_gear_guide.su_header", "SU倍率"),
                "応力の影響xSU倍率xRPM",
                suLines,
                tr("book.tinkers_create.metal_gear_guide.rpm_header", "RPM倍率"),
                "原動機のRPMxRPM倍率が機械の動作速度になりSUは機械の動作RPMから計算される",
                rpmLines,
                tr("book.tinkers_create.metal_gear_guide.traits_header", "素材特性"),
                traitLines
        );
        content.parent = page;
        page.content = content;
        return page;
    }

    private static int darkenForPaper(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int lum = (r * 299 + g * 587 + b * 114) / 1000;
        if (lum > 180) {
            r = (int) (r * 0.65);
            g = (int) (g * 0.65);
            b = (int) (b * 0.65);
        }
        return (r << 16) | (g << 8) | b;
    }

    private static Map<ResourceLocation, Integer> readTraits(ResourceLocation id) {
        Map<ResourceLocation, Integer> map = new LinkedHashMap<>();
        if (!ModList.get().isLoaded("tconstruct") || !MaterialRegistry.isFullyLoaded()) {
            return map;
        }
        try {
            MaterialId mid = new MaterialId(id);
            List<ModifierEntry> entries = MaterialRegistry.getInstance().getTraits(mid, HeadMaterialStats.ID);
            if (entries.isEmpty()) {
                entries = MaterialRegistry.getInstance().getTraits(mid, StatlessMaterialStats.BINDING.getIdentifier());
            }
            for (ModifierEntry entry : entries) {
                if (entry != null) {
                    map.merge(entry.getId(), entry.getLevel(), Integer::sum);
                }
            }
        } catch (Exception ignored) {
        }
        return map;
    }

    private static void addLine(List<TextData> lines, String text, int rgb, boolean bold, boolean italic) {
        TextData td = new TextData(text);
        td.rgbColor = rgb;
        td.bold = bold;
        td.italic = italic;
        td.linebreak = true;
        lines.add(td);
    }

    private static String getMaterialDisplayName(ResourceLocation id) {
        String key = "material." + id.getNamespace() + "." + id.getPath();
        if (I18n.exists(key)) {
            return I18n.get(key);
        }
        return id.getPath().replace('_', ' ');
    }

    private static String getTraitDisplayName(ResourceLocation id) {
        String key = "modifier." + id.getNamespace() + "." + id.getPath();
        if (I18n.exists(key)) {
            return I18n.get(key);
        }
        return id.getPath().replace('_', ' ');
    }

    private static String getTraitSummary(ResourceLocation id) {
        return tinkers_create.machine.TraitDescriptions.get(id);
    }
    private static String getTraitTooltip(ResourceLocation id) {
        return switch (id.getPath()) {
            case "autosmelt" -> "加熱/超加熱";
            case "fiery" -> "加熱補助";
            case "spectral" -> "光量15";
            case "jagged", "stonebound" -> "SU≤1024";
            case "dwarven" -> "Y≤0";
            case "airborn", "airborne" -> "Y≥192";
            case "flamestance", "conducting", "scorching", "blazing_fortune" -> "耐熱デポ下のバーナー連動";
            case "temperate" -> "耐熱デポ下の氷・氷塊・青氷連動";
            case "telescope", "planetarium" -> "夜間・空が見える時";
            default -> "";
        };
    }

    private static String tr(String key, String fallback) {
        return I18n.exists(key) ? I18n.get(key) : fallback;
    }
}
