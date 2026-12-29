package tinkers_create.client;

import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import tinkers_create.block.casing.MaterialCasingBlockEntity;

import java.util.List;

public class InfinityCasingBlockModel extends BakedModelWrapper<BakedModel> {

    private final BakedModel infinityModel;
    private final IQuadTransformer transformer;

    public InfinityCasingBlockModel(BakedModel original, BakedModel infinityModel) {
        this(original, infinityModel, 0.0f);
    }

    public InfinityCasingBlockModel(BakedModel original, BakedModel infinityModel, float yRotDegrees) {
        this(original, infinityModel, 0.0f, yRotDegrees);
    }

    public InfinityCasingBlockModel(BakedModel original, BakedModel infinityModel, float xRotDegrees, float yRotDegrees) {
        super(original);
        this.infinityModel = infinityModel;
        IQuadTransformer emissive = QuadTransformers.settingEmissivity(15);
        if (xRotDegrees != 0.0f || yRotDegrees != 0.0f) {
            Matrix4f mat = new Matrix4f()
                    .translate(0.5f, 0.5f, 0.5f)
                    .rotate(Axis.YP.rotationDegrees(yRotDegrees))
                    .rotate(Axis.XP.rotationDegrees(xRotDegrees))
                    .translate(-0.5f, -0.5f, -0.5f);
            this.transformer = QuadTransformers.applying(new Transformation(mat)).andThen(emissive);
        } else {
            this.transformer = emissive;
        }
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                             @NotNull RandomSource rand, @NotNull ModelData extraData,
                                             @Nullable RenderType renderType) {
        if (Boolean.TRUE.equals(extraData.get(MaterialCasingBlockEntity.IS_INFINITY))) {
            List<BakedQuad> quads = infinityModel.getQuads(state, side, rand, extraData, renderType);
            return transformer.process(quads);
        }
        return super.getQuads(state, side, rand, extraData, renderType);
    }
}
