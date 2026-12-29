package tinkers_create.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

public class InfinityMaterialModel extends BakedModelWrapper<BakedModel> {

    public static final ResourceLocation TICEX_INFINITY =
            ResourceLocation.fromNamespaceAndPath("ticex", "infinity");

    private final BakedModel infinityModel;
    private final ItemOverrides overrides;

    public InfinityMaterialModel(BakedModel original, BakedModel infinityRaw) {
        this(original, infinityRaw, false);
    }

    private static final IQuadTransformer EMISSIVE = QuadTransformers.settingEmissivity(15);

    public InfinityMaterialModel(BakedModel original, BakedModel infinityRaw, boolean useOwnTransforms) {
        super(original);
        this.infinityModel = new BakedModelWrapper<>(infinityRaw) {
            @Override
            public ItemTransforms getTransforms() {
                return useOwnTransforms ? super.getTransforms() : original.getTransforms();
            }

            @Override
            public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                                     @NotNull RandomSource rand, @NotNull ModelData extraData,
                                                     @Nullable RenderType renderType) {
                return EMISSIVE.process(super.getQuads(state, side, rand, extraData, renderType));
            }

            @Override
            public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                            RandomSource rand) {
                return EMISSIVE.process(super.getQuads(state, side, rand));
            }
        };
        ItemOverrides delegate = original.getOverrides();
        this.overrides = new ItemOverrides() {
            @Nullable
            @Override
            public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
                                      @Nullable LivingEntity entity, int seed) {
                if (isInfinityStack(stack)) {
                    return infinityModel;
                }
                return delegate.resolve(model, stack, level, entity, seed);
            }
        };
    }

    public static boolean isInfinityStack(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IMaterialItem)) {
            return false;
        }
        MaterialVariantId mat = IMaterialItem.getMaterialFromStack(stack);
        return TICEX_INFINITY.equals(mat.getId());
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }
}
