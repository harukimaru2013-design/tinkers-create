package tinkers_create.datagen;

import com.google.common.hash.Hashing;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import tinkers_create.client.texture.DynamicTextureGenerator;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 動的生成していたテクスチャを DataGen 時に PNG として書き出すプロバイダ。
 */
public final class TCTextureProvider implements DataProvider {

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
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    cache.writeIfNeeded(target, bytes, Hashing.sha1().hashBytes(bytes));
                } catch (Exception e) {
                    throw new RuntimeException("テクスチャの書き込みに失敗しました: " + target, e);
                }
            }));
        }

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Tinkers Create Textures";
    }
}
