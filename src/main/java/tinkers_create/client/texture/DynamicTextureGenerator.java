package tinkers_create.client.texture;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import tinkers_create.TinkersCreate;

import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 実行時(クライアント起動・リソースリロード時)にメモリ上でテクスチャを動的生成する。
 * Create由来のブロックテクスチャはユーザーの環境にあるCreate本体から読み込み、
 * グレースケール化・パレット変換を行うため、配布JARにCreateの改変画像を含めない。
 */
public final class DynamicTextureGenerator {

    private static final int MIN_GREY = 63;
    private static final int MAX_GREY = 255;

    /** Create側テクスチャからの1対1マッピング (tinkers_create のベース名 -> create の textures/ からの相対パス) */
    private static final Map<String, String> CREATE_BLOCK_SOURCES = Map.of(
            "block/assembled_press_bottom", "block/mechanical_press_bottom.png",
            "block/assembled_press_casing", "block/gearbox.png",
            "block/assembled_press_casing_top", "block/gearbox_top.png",
            "block/assembled_press_head", "block/mechanical_press_head.png",
            "block/assembled_press_pole", "block/mechanical_press_pole.png",
            "block/assembled_press_side", "block/mechanical_press_side.png",
            "block/assembled_press_top", "block/mechanical_press_top.png",
            "block/material_casing", "block/brass_casing.png",
            "block/material_shaft_axis", "block/axis.png",
            "block/material_shaft_axis_top", "block/axis_top.png"
    );

    private static final List<String> CAST_PARTS = List.of(
            "item/frame_part",
            "item/drivetrain_part"
    );

    private static final Map<String, GreyToColorPalette> CAST_PALETTES = Map.of(
            "gold_cast", GreyToColorPalette.fromBaseColor(0xE3B341),
            "sand_cast", GreyToColorPalette.fromBaseColor(0xD8C58A)
    );

    private static final List<String> ALL_BASES = List.of(
            "block/assembled_press_bottom",
            "block/assembled_press_casing",
            "block/assembled_press_casing_top",
            "block/assembled_press_head",
            "block/assembled_press_pole",
            "block/assembled_press_side",
            "block/assembled_press_top",
            "block/material_casing",
            "block/material_shaft_axis",
            "block/material_shaft_axis_top",
            "item/assembled_mechanical_press",
            "item/frame_part",
            "item/drivetrain_part"
    );

    private static final Map<ResourceLocation, byte[]> PNG_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, BufferedImage> BASE_IMAGE_CACHE = new ConcurrentHashMap<>();
    private static volatile Map<String, ResourceLocation> materialTextureLookup;

    private DynamicTextureGenerator() {}

    /** DataGenで出力するテクスチャの一覧(ブロックベース8種 + ブロックの素材別 + 鋳型6種 + パーツの素材別)。 */
    public static Set<ResourceLocation> listAtlasTextures() {
        Set<ResourceLocation> result = new LinkedHashSet<>();
        Map<ResourceLocation, GreyToColorPalette> palettes = MaterialPalettes.all();

        for (String base : CREATE_BLOCK_SOURCES.keySet()) {
            result.add(ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "textures/" + base + ".png"));
            for (ResourceLocation matId : palettes.keySet()) {
                String path = "textures/" + base + "_" + matId.getNamespace() + "_"
                        + matId.getPath().replace('/', '_') + ".png";
                result.add(ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, path));
            }
        }
        for (String part : CAST_PARTS) {
            for (String cast : CAST_PALETTES.keySet()) {
                result.add(ResourceLocation.fromNamespaceAndPath(
                        TinkersCreate.MODID, "textures/" + part + "_" + cast + ".png"));
            }
            for (ResourceLocation matId : palettes.keySet()) {
                String path = "textures/" + part + "_" + matId.getNamespace() + "_"
                        + matId.getPath().replace('/', '_') + ".png";
                result.add(ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, path));
            }
        }
        return result;
    }

    public static void clearCache() {
        PNG_CACHE.clear();
        BASE_IMAGE_CACHE.clear();
        materialTextureLookup = null;
    }

    /** 指定された ResourceLocation が動的生成対象なら PNG バイト列を返す。対象外なら null。 */
    @Nullable
    public static byte[] getTextureBytes(ResourceLocation location) {
        if (!TinkersCreate.MODID.equals(location.getNamespace())) {
            return null;
        }
        String path = location.getPath();
        if (!path.startsWith("textures/") || !path.endsWith(".png")) {
            return null;
        }

        byte[] cached = PNG_CACHE.get(location);
        if (cached != null) {
            return cached;
        }

        String rel = path.substring("textures/".length(), path.length() - ".png".length());
        byte[] generated = generateRelative(rel);
        if (generated != null) {
            PNG_CACHE.put(location, generated);
        }
        return generated;
    }

    @Nullable
    private static byte[] generateRelative(String rel) {
        // 1. Create由来のブロックベーステクスチャ (グレースケール)
        if (CREATE_BLOCK_SOURCES.containsKey(rel)) {
            BufferedImage base = getBaseImage(rel);
            return base != null ? toPng(base) : null;
        }

        // 2. 鋳型テクスチャ (<part>_{gold_cast,sand_cast})
        for (String part : CAST_PARTS) {
            for (Map.Entry<String, GreyToColorPalette> cast : CAST_PALETTES.entrySet()) {
                if (rel.equals(part + "_" + cast.getKey())) {
                    BufferedImage base = getBaseImage(part);
                    return base != null ? toPng(cast.getValue().apply(base)) : null;
                }
            }
        }

        // 3. 素材別テクスチャ (<base>_<ns>_<mat>) のオンデマンド生成
        Map<String, ResourceLocation> lookup = getMaterialTextureLookup();
        if (lookup.containsKey(rel)) {
            for (String baseName : ALL_BASES) {
                String prefix = baseName + "_";
                if (rel.startsWith(prefix)) {
                    String suffix = rel.substring(prefix.length());
                    ResourceLocation matId = lookup.get(rel);
                    if (matId != null && suffix.equals(matId.getNamespace() + "_" + matId.getPath().replace('/', '_'))) {
                        GreyToColorPalette palette = MaterialPalettes.all().get(matId);
                        BufferedImage base = getBaseImage(baseName);
                        if (palette != null && base != null) {
                            return toPng(palette.apply(base));
                        }
                    }
                }
            }
        }

        return null;
    }

    private static Map<String, ResourceLocation> getMaterialTextureLookup() {
        Map<String, ResourceLocation> current = materialTextureLookup;
        if (current != null) {
            return current;
        }
        Map<String, ResourceLocation> map = new LinkedHashMap<>();
        Map<ResourceLocation, GreyToColorPalette> palettes = MaterialPalettes.all();
        for (String base : ALL_BASES) {
            for (ResourceLocation matId : palettes.keySet()) {
                String key = base + "_" + matId.getNamespace() + "_" + matId.getPath().replace('/', '_');
                map.put(key, matId);
            }
        }
        materialTextureLookup = map;
        return map;
    }

    @Nullable
    private static BufferedImage getBaseImage(String base) {
        return BASE_IMAGE_CACHE.computeIfAbsent(base, key -> {
            String createRel = CREATE_BLOCK_SOURCES.get(key);
            if (createRel != null) {
                return loadAndConvertCreateTexture(key, createRel);
            }
            return readOwnTexture(key);
        });
    }

    @Nullable
    private static BufferedImage loadAndConvertCreateTexture(String targetBase, String createRel) {
        IModFileInfo createInfo = ModList.get().getModFileById("create");
        if (createInfo == null) {
            return null;
        }
        String[] parts = ("assets/create/textures/" + createRel).split("/");
        Path path = createInfo.getFile().findResource(parts);
        if (!Files.exists(path)) {
            return null;
        }
        try (InputStream in = Files.newInputStream(path)) {
            BufferedImage raw = ImageIO.read(in);
            if (raw == null) {
                return null;
            }
            BufferedImage prepared = "block/assembled_press_head".equals(targetBase)
                    ? extractPressHeadLayout(raw)
                    : raw;
            return toNormalizedGrayscale(prepared);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Createの mechanical_press_head.png (側面[1,0..11,4], 上下面[1,5..11,15]) を
     * tinkers_create の assembled_press_head モデルUV ([0,0..10,4], [0,4..10,14]) に合わせて配置する。
     */
    private static BufferedImage extractPressHeadLayout(BufferedImage raw) {
        int w = raw.getWidth();
        int h = raw.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        copyRegion(raw, out, 1, 0, 10, 4, 0, 0);
        copyRegion(raw, out, 1, 5, 10, 10, 0, 4);
        return out;
    }

    private static void copyRegion(BufferedImage src, BufferedImage dst,
                                   int sx, int sy, int width, int height, int dx, int dy) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (sx + x < src.getWidth() && sy + y < src.getHeight()
                        && dx + x < dst.getWidth() && dy + y < dst.getHeight()) {
                    dst.setRGB(dx + x, dy + y, src.getRGB(sx + x, sy + y));
                }
            }
        }
    }

    /** 透過以外の画素輝度を [63, 255] のグレースケールに正規化する。 */
    private static BufferedImage toNormalizedGrayscale(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        double minL = Double.MAX_VALUE;
        double maxL = -Double.MAX_VALUE;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) continue;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                double luma = 0.299 * r + 0.587 * g + 0.114 * b;
                if (luma < minL) minL = luma;
                if (luma > maxL) maxL = luma;
            }
        }

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        double span = maxL - minL;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) {
                    out.setRGB(x, y, 0);
                    continue;
                }
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                double luma = 0.299 * r + 0.587 * g + 0.114 * b;
                int grey;
                if (span < 1e-3) {
                    grey = 192;
                } else {
                    grey = MIN_GREY + (int) Math.round((luma - minL) * (MAX_GREY - MIN_GREY) / span);
                    grey = Math.max(MIN_GREY, Math.min(MAX_GREY, grey));
                }
                out.setRGB(x, y, (a << 24) | (grey << 16) | (grey << 8) | grey);
            }
        }
        return out;
    }

    @Nullable
    private static BufferedImage readOwnTexture(String base) {
        String resourcePath = "/assets/" + TinkersCreate.MODID + "/textures/" + base + ".png";
        try (InputStream in = DynamicTextureGenerator.class.getResourceAsStream(resourcePath)) {
            return in != null ? ImageIO.read(in) : null;
        } catch (IOException e) {
            return null;
        }
    }

    private static byte[] toPng(BufferedImage image) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
