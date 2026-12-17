package tinkers_create.client.texture;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * 素材ID → パレット。
 *  1. TConstruct のjar内 assets/tconstruct/tinkering/materials/*.json の
 *     generator.transformer(recolor_sprite + grey_to_color)のパレットを読む
 *  2. TiCにないCreate素材などは、基準色から作る
 */
public final class MaterialPalettes {

    private static final String RECOLOR = "tconstruct:recolor_sprite";
    private static final String GREY_TO_COLOR = "tconstruct:grey_to_color";

    public static Map<ResourceLocation, GreyToColorPalette> all() {
        Map<ResourceLocation, GreyToColorPalette> result = new LinkedHashMap<>();
        readTinkers(result);
        // TiCに無い素材(必要に応じて追加する)
        result.put(ResourceLocation.fromNamespaceAndPath("create", "brass"), GreyToColorPalette.fromBaseColor(0xD9A441));
        result.put(ResourceLocation.fromNamespaceAndPath("create", "andesite_alloy"), GreyToColorPalette.fromBaseColor(0x8E8E88));
        return result;
    }

    private static void readTinkers(Map<ResourceLocation, GreyToColorPalette> out) {
        IModFileInfo info = ModList.get().getModFileById("tconstruct");
        if (info == null) {
            return;
        }
        Path dir = info.getFile().findResource("assets", "tconstruct", "tinkering", "materials");
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> files = Files.list(dir)) {
            files.filter(p -> p.getFileName().toString().endsWith(".json")).sorted().forEach(p -> {
                String name = p.getFileName().toString();
                name = name.substring(0, name.length() - ".json".length());
                try (Reader reader = Files.newBufferedReader(p)) {
                    GreyToColorPalette palette = parse(JsonParser.parseReader(reader));
                    if (palette != null) {
                        out.put(ResourceLocation.fromNamespaceAndPath("tconstruct", name), palette);
                    }
                } catch (IOException | RuntimeException e) {
                    System.err.println("[tinkers_create] 素材JSONを読めませんでした: " + p + " (" + e + ")");
                }
            });
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** grey_to_color のパレットだけを対象にする。それ以外の変換方式(スプライト参照など)は null。 */
    private static GreyToColorPalette parse(JsonElement json) {
        if (!json.isJsonObject()) return null;
        JsonObject gen = json.getAsJsonObject().getAsJsonObject("generator");
        if (gen == null || !gen.has("transformer")) return null;
        JsonObject transformer = gen.getAsJsonObject("transformer");
        if (!RECOLOR.equals(str(transformer, "type"))) return null;
        JsonObject mapping = transformer.getAsJsonObject("color_mapping");
        if (mapping == null || !GREY_TO_COLOR.equals(str(mapping, "type"))) return null;
        JsonObject palette = mapping.getAsJsonObject("palette");
        if (palette == null || palette.size() == 0) return null;

        TreeMap<Integer, Integer> sorted = new TreeMap<>();
        for (Map.Entry<String, JsonElement> e : palette.entrySet()) {
            sorted.put(Integer.parseInt(e.getKey()), (int) Long.parseLong(e.getValue().getAsString(), 16));
        }
        int[] greys = new int[sorted.size()], colors = new int[sorted.size()];
        int i = 0;
        for (Map.Entry<Integer, Integer> e : sorted.entrySet()) {
            greys[i] = e.getKey();
            colors[i++] = e.getValue();
        }
        return new GreyToColorPalette(greys, colors);
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) ? o.get(key).getAsString() : null;
    }

    private MaterialPalettes() {}
}
