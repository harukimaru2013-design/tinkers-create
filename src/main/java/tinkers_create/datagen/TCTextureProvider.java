package tinkers_create.datagen;

import com.google.common.hash.Hashing;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import tinkers_create.TinkersCreate;
import tinkers_create.client.texture.DynamicTextureGenerator;

import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class TCTextureProvider implements DataProvider {

    private static final int INF_FRAME_TICKS = 16;

    private static final String INF_SAW_ACTIVE_PATH = "textures/block/assembled_saw_blade_infinity_active.png";
    private static final String INF_SAW_STATIC_PATH = "textures/block/assembled_saw_blade_infinity_static.png";

    private static final String ACTIVE_MCMETA = """
            {
              "animation": {
                "interpolate": false,
                "frametime": 1
              }
            }
            """;

    private static final String STATIC_MCMETA = """
            {
              "animation": {
                "interpolate": true,
                "frames": [
                  {"index": 0, "time": 16},
                  {"index": 1, "time": 16}
                ]
              }
            }
            """;

    private final PackOutput output;

    public TCTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path root = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK);
        List<CompletableFuture<?>> futures = new ArrayList<>();

        DynamicTextureGenerator.clearCache();
        for (ResourceLocation loc : DynamicTextureGenerator.listAtlasTextures()) {
            byte[] bytes = DynamicTextureGenerator.getTextureBytes(loc);
            if (bytes == null) {
                throw new IllegalStateException("テクスチャを生成できませんでした: " + loc);
            }
            Path target = root.resolve(loc.getNamespace()).resolve(loc.getPath());
            writeAsync(cache, futures, target, bytes);
        }

        generateInfinitySawTextures(cache, root, futures);

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void generateInfinitySawTextures(CachedOutput cache, Path root, List<CompletableFuture<?>> futures) {
        BufferedImage inf = readModImage("avaritia", "assets/avaritia/textures/block/resource/infinity.png");
        BufferedImage staticMask = readModImage("create", "assets/create/textures/block/static_saw.png");
        BufferedImage activeMask = readClasspathImage("/assets/minecraft/textures/block/stonecutter_saw.png");
        if (activeMask == null) {
            activeMask = readModImage("minecraft", "assets/minecraft/textures/block/stonecutter_saw.png");
        }
        if (inf == null || staticMask == null || activeMask == null) {
            return;
        }

        Path modRoot = root.resolve(TinkersCreate.MODID);

        byte[] staticPng = buildStaticInfinitySaw(inf, staticMask);
        writeAsync(cache, futures, modRoot.resolve(INF_SAW_STATIC_PATH), staticPng);
        writeAsync(cache, futures, modRoot.resolve(INF_SAW_STATIC_PATH + ".mcmeta"),
                STATIC_MCMETA.getBytes(StandardCharsets.UTF_8));

        byte[] activePng = buildActiveInfinitySaw(inf, activeMask);
        writeAsync(cache, futures, modRoot.resolve(INF_SAW_ACTIVE_PATH), activePng);
        writeAsync(cache, futures, modRoot.resolve(INF_SAW_ACTIVE_PATH + ".mcmeta"),
                ACTIVE_MCMETA.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] buildStaticInfinitySaw(BufferedImage inf, BufferedImage mask) {
        int infSize = Math.max(1, inf.getWidth());
        int infFrames = Math.max(1, inf.getHeight() / infSize);
        int maskSize = Math.max(1, mask.getWidth());
        BufferedImage out = new BufferedImage(maskSize, maskSize * infFrames, BufferedImage.TYPE_INT_ARGB);

        for (int f = 0; f < infFrames; f++) {
            compositeFrame(out, f * maskSize, inf, f, f, 0.0f, infSize, mask, 0, maskSize);
        }
        return toPng(out);
    }

    private static byte[] buildActiveInfinitySaw(BufferedImage inf, BufferedImage mask) {
        int infSize = Math.max(1, inf.getWidth());
        int infFrames = Math.max(1, inf.getHeight() / infSize);
        int maskSize = Math.max(1, mask.getWidth());
        int maskFrames = Math.max(1, mask.getHeight() / maskSize);

        int infCycleTicks = infFrames * INF_FRAME_TICKS;
        int totalFrames = lcm(infCycleTicks, maskFrames);
        BufferedImage out = new BufferedImage(maskSize, maskSize * totalFrames, BufferedImage.TYPE_INT_ARGB);

        for (int t = 0; t < totalFrames; t++) {
            int infTick = t % infCycleTicks;
            int f0 = (infTick / INF_FRAME_TICKS) % infFrames;
            int f1 = (f0 + 1) % infFrames;
            float frac = (infTick % INF_FRAME_TICKS) / (float) INF_FRAME_TICKS;
            int maskFrame = t % maskFrames;
            compositeFrame(out, t * maskSize, inf, f0, f1, frac, infSize, mask, maskFrame, maskSize);
        }
        return toPng(out);
    }

    private static void compositeFrame(BufferedImage out, int outYOffset,
                                       BufferedImage inf, int infFrame0, int infFrame1, float frac, int infSize,
                                       BufferedImage mask, int maskFrame, int maskSize) {
        int infY0 = infFrame0 * infSize;
        int infY1 = infFrame1 * infSize;
        int maskYOffset = maskFrame * maskSize;
        int maxInfX = inf.getWidth();
        int maxInfY = inf.getHeight();
        int maxMaskY = mask.getHeight();

        for (int y = 0; y < maskSize; y++) {
            int my = Math.min(maxMaskY - 1, maskYOffset + y);
            int sy = y * infSize / maskSize;
            int iy0 = Math.min(maxInfY - 1, infY0 + sy);
            int iy1 = Math.min(maxInfY - 1, infY1 + sy);
            for (int x = 0; x < maskSize; x++) {
                int m = mask.getRGB(x, my);
                int a = (m >>> 24) & 0xFF;
                if (a < 16) {
                    out.setRGB(x, outYOffset + y, 0);
                    continue;
                }
                int ix = Math.min(maxInfX - 1, x * infSize / maskSize);
                int p0 = inf.getRGB(ix, iy0);
                int r;
                int g;
                int b;
                if (frac <= 0.0f || infFrame0 == infFrame1) {
                    r = (p0 >> 16) & 0xFF;
                    g = (p0 >> 8) & 0xFF;
                    b = p0 & 0xFF;
                } else {
                    int p1 = inf.getRGB(ix, iy1);
                    r = lerp((p0 >> 16) & 0xFF, (p1 >> 16) & 0xFF, frac);
                    g = lerp((p0 >> 8) & 0xFF, (p1 >> 8) & 0xFF, frac);
                    b = lerp(p0 & 0xFF, p1 & 0xFF, frac);
                }

                int mr = (m >> 16) & 0xFF;
                int mg = (m >> 8) & 0xFF;
                int mb = m & 0xFF;
                float lum = (0.299f * mr + 0.587f * mg + 0.114f * mb) / 255.0f;
                float factor = 0.78f + 0.28f * lum;

                int nr = Math.min(255, Math.round(r * factor));
                int ng = Math.min(255, Math.round(g * factor));
                int nb = Math.min(255, Math.round(b * factor));
                out.setRGB(x, outYOffset + y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
    }

    private static int lerp(int a, int b, float t) {
        return Math.round(a + (b - a) * t);
    }

    private static int gcd(int a, int b) {
        while (b != 0) {
            int tmp = a % b;
            a = b;
            b = tmp;
        }
        return Math.max(1, a);
    }

    private static int lcm(int a, int b) {
        return (a / gcd(a, b)) * b;
    }

    @Nullable
    private static BufferedImage readModImage(String modId, String resourcePath) {
        IModFileInfo modInfo = ModList.get().getModFileById(modId);
        if (modInfo == null) {
            return null;
        }
        Path path = modInfo.getFile().findResource(resourcePath.split("/"));
        if (!Files.exists(path)) {
            return null;
        }
        try (InputStream in = Files.newInputStream(path)) {
            return ImageIO.read(in);
        } catch (IOException e) {
            return null;
        }
    }

    @Nullable
    private static BufferedImage readClasspathImage(String resourcePath) {
        try (InputStream in = Blocks.class.getResourceAsStream(resourcePath)) {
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

    private static void writeAsync(CachedOutput cache, List<CompletableFuture<?>> futures,
                                   Path target, byte[] bytes) {
        futures.add(CompletableFuture.runAsync(() -> {
            try {
                cache.writeIfNeeded(target, bytes, Hashing.sha1().hashBytes(bytes));
            } catch (Exception e) {
                throw new RuntimeException("テクスチャの書き込みに失敗しました: " + target, e);
            }
        }));
    }

    @Override
    public String getName() {
        return "Tinkers Create Textures";
    }
}
