package tinkers_create.client;

import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import tinkers_create.block.mixer.AssembledMixerBlockEntity;
import tinkers_create.part.PartAssembly;

import java.util.function.Consumer;

public class AssembledMixerVisual extends SingleAxisRotatingVisual<AssembledMixerBlockEntity>
        implements SimpleDynamicVisual {

    private final RotatingInstance mixerHead;
    private final OrientedInstance mixerPole;
    private final boolean coreInf;
    private final boolean driveInf;
    private int headColor = -1;
    private int poleColor = -1;
    private float lastHeadOffset = Float.NaN;
    private float lastHeadSpeed = Float.NaN;

    public AssembledMixerVisual(VisualizationContext context, AssembledMixerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(
                InfinityModelHooks.isInfinityMaterial(blockEntity.getParts().core().materialId())
                        ? InfinityModelHooks.getMixerCogInfinityPartial()
                        : TCPartialModels.MIXER_COG));

        PartAssembly parts = blockEntity.getParts();
        this.coreInf = InfinityModelHooks.isInfinityMaterial(parts.core().materialId());
        this.driveInf = InfinityModelHooks.isInfinityMaterial(parts.drivetrain().materialId());

        mixerHead = instancerProvider()
                .instancer(AllInstanceTypes.ROTATING, Models.partial(
                        driveInf ? InfinityModelHooks.getMixerHeadInfinityPartial() : TCPartialModels.MIXER_HEAD))
                .createInstance();
        mixerHead.setRotationAxis(Direction.Axis.Y);

        mixerPole = instancerProvider()
                .instancer(InstanceTypes.ORIENTED, Models.partial(
                        coreInf ? InfinityModelHooks.getMixerPoleInfinityPartial() : TCPartialModels.MIXER_POLE))
                .createInstance();

        if (coreInf) {
            rotatingModel.colorRgb(0xFFFFFF).light(LightTexture.FULL_BRIGHT).setChanged();
            mixerPole.colorRgb(0xFFFFFF).light(LightTexture.FULL_BRIGHT).setChanged();
            poleColor = 0xFFFFFF;
        }
        if (driveInf) {
            mixerHead.colorRgb(0xFFFFFF).light(LightTexture.FULL_BRIGHT).setChanged();
            headColor = 0xFFFFFF;
        }

        updateGearSpeed();
        animate(partialTick);
    }

    @Override
    public void update(float pt) {
        updateGearSpeed();
        animate(pt);
    }

    private void updateGearSpeed() {
        float effectiveGearSpeed = blockEntity.getSpeed() * blockEntity.getEffectiveSpeedMultiplier();
        rotatingModel.setup(blockEntity, effectiveGearSpeed).setChanged();
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        animate(ctx.partialTick());
    }

    private void animate(float pt) {
        PartAssembly parts = blockEntity.getParts();
        boolean headChanged = false;
        boolean poleChanged = false;

        int newHead = driveInf ? 0xFFFFFF : TCMaterialColors.get(parts.drivetrain().materialId());
        int newPole = coreInf ? 0xFFFFFF : TCMaterialColors.get(parts.core().materialId());
        if (newHead != headColor) {
            headColor = newHead;
            mixerHead.colorRgb(newHead);
            headChanged = true;
        }
        if (newPole != poleColor) {
            poleColor = newPole;
            mixerPole.colorRgb(newPole);
            poleChanged = true;
            if (!coreInf) {
                rotatingModel.colorRgb(newPole).setChanged();
            }
        }

        float renderedHeadOffset = blockEntity.getRenderedHeadOffset(pt);
        float speed = blockEntity.getRenderedHeadRotationSpeed(pt);

        if (renderedHeadOffset != lastHeadOffset || speed != lastHeadSpeed || headChanged) {
            mixerHead.setPosition(getVisualPosition())
                    .nudge(0.0f, -renderedHeadOffset, 0.0f)
                    .setRotationalSpeed(speed * 2.0f)
                    .setChanged();
            lastHeadSpeed = speed;
        }
        if (renderedHeadOffset != lastHeadOffset || poleChanged) {
            mixerPole.position(getVisualPosition())
                    .translatePosition(0.0f, -renderedHeadOffset, 0.0f)
                    .setChanged();
        }
        lastHeadOffset = renderedHeadOffset;
    }

    @Override
    public void updateLight(float partialTick) {
        if (coreInf) {
            rotatingModel.light(LightTexture.FULL_BRIGHT).setChanged();
            mixerPole.light(LightTexture.FULL_BRIGHT).setChanged();
        } else {
            super.updateLight(partialTick);
            relight(mixerPole);
        }
        if (driveInf) {
            mixerHead.light(LightTexture.FULL_BRIGHT).setChanged();
        } else {
            relight(pos.below(), mixerHead);
        }
    }

    @Override
    protected void _delete() {
        super._delete();
        mixerHead.delete();
        mixerPole.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        consumer.accept(mixerHead);
        consumer.accept(mixerPole);
    }
}
