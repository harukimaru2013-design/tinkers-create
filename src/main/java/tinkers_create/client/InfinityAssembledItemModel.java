package tinkers_create.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import tinkers_create.part.PartAssembly;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InfinityAssembledItemModel extends BakedModelWrapper<BakedModel> {

    private static final ResourceLocation INFINITY_SPRITE_ID =
            ResourceLocation.fromNamespaceAndPath("avaritia", "block/resource/infinity");
    private static final IQuadTransformer EMISSIVE = QuadTransformers.settingEmissivity(15);

    private final BakedModel[] cachedMasks = new BakedModel[8];
    private final ItemOverrides overrides;

    public InfinityAssembledItemModel(BakedModel original) {
        super(original);
        ItemOverrides delegate = original.getOverrides();
        this.overrides = new ItemOverrides() {
            @Nullable
            @Override
            public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
                                      @Nullable LivingEntity entity, int seed) {
                int mask = getInfinityMask(stack);
                if (mask != 0) {
                    return getMaskedModel(mask);
                }
                return delegate.resolve(model, stack, level, entity, seed);
            }
        };
    }

    private static int getInfinityMask(ItemStack stack) {
        PartAssembly parts = PartAssembly.readFromStack(stack);
        if (parts == null) {
            return 0;
        }
        int mask = 0;
        if (InfinityMaterialModel.TICEX_INFINITY.equals(parts.frame().materialId())) {
            mask |= 1;
        }
        if (InfinityMaterialModel.TICEX_INFINITY.equals(parts.drivetrain().materialId())) {
            mask |= 2;
        }
        if (InfinityMaterialModel.TICEX_INFINITY.equals(parts.core().materialId())) {
            mask |= 4;
        }
        return mask;
    }

    private BakedModel getMaskedModel(int mask) {
        BakedModel cached = cachedMasks[mask];
        if (cached == null) {
            cached = new MaskedModel(this.originalModel, mask);
            cachedMasks[mask] = cached;
        }
        return cached;
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }

    private static final class MaskedModel extends BakedModelWrapper<BakedModel> {

        private final int mask;
        private final Map<DirectionKey, List<BakedQuad>> quadCache = new ConcurrentHashMap<>();

        private record DirectionKey(@Nullable Direction side, @Nullable RenderType renderType) {}

        private MaskedModel(BakedModel original, int mask) {
            super(original);
            this.mask = mask;
        }

        @Override
        public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                                 @NotNull RandomSource rand, @NotNull ModelData extraData,
                                                 @Nullable RenderType renderType) {
            DirectionKey key = new DirectionKey(side, renderType);
            return quadCache.computeIfAbsent(key, k -> {
                TextureAtlasSprite infSprite = Minecraft.getInstance()
                        .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(INFINITY_SPRITE_ID);
                List<BakedQuad> src = super.getQuads(state, side, rand, extraData, renderType);
                List<BakedQuad> out = new ArrayList<>(src.size());
                for (BakedQuad quad : src) {
                    int tint = quad.getTintIndex();
                    if (tint >= 0 && tint <= 2 && (mask & (1 << tint)) != 0) {
                        out.add(remapToInfinity(quad, infSprite));
                    } else {
                        out.add(quad);
                    }
                }
                return List.copyOf(out);
            });
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                        RandomSource rand) {
            return getQuads(state, side, rand, ModelData.EMPTY, null);
        }

        private static BakedQuad remapToInfinity(BakedQuad quad, TextureAtlasSprite infSprite) {
            int[] vertices = quad.getVertices().clone();
            TextureAtlasSprite oldSprite = quad.getSprite();
            float oldU0 = oldSprite.getU0();
            float oldU1 = oldSprite.getU1();
            float oldV0 = oldSprite.getV0();
            float oldV1 = oldSprite.getV1();
            float uSpan = oldU1 - oldU0;
            float vSpan = oldV1 - oldV0;

            float newU0 = infSprite.getU0();
            float newU1 = infSprite.getU1();
            float newV0 = infSprite.getV0();
            float newV1 = infSprite.getV1();

            int stride = vertices.length / 4;
            for (int v = 0; v < 4; v++) {
                int base = v * stride;
                float u = Float.intBitsToFloat(vertices[base + 4]);
                float vv = Float.intBitsToFloat(vertices[base + 5]);
                float nu = uSpan != 0.0f ? (u - oldU0) / uSpan : 0.0f;
                float nv = vSpan != 0.0f ? (vv - oldV0) / vSpan : 0.0f;
                vertices[base + 4] = Float.floatToRawIntBits(newU0 + nu * (newU1 - newU0));
                vertices[base + 5] = Float.floatToRawIntBits(newV0 + nv * (newV1 - newV0));
            }
            BakedQuad remapped = new BakedQuad(vertices, -1, quad.getDirection(), infSprite, false);
            EMISSIVE.processInPlace(remapped);
            return remapped;
        }
    }
}
