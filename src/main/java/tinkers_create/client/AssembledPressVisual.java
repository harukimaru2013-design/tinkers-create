package tinkers_create.client;

import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Quaternionf;
import tinkers_create.block.press.AssembledPressBlockEntity;
import tinkers_create.part.PartAssembly;

import java.util.function.Consumer;

public class AssembledPressVisual extends KineticBlockEntityVisual<AssembledPressBlockEntity>
        implements SimpleDynamicVisual {

    private RotatingInstance shaft;
    private OrientedInstance head;
    private OrientedInstance pole;
    private boolean coreInf;
    private boolean driveInf;
    private int headColor = -1;
    private int poleColor = -1;
    private float lastOffset = Float.NaN;

    public AssembledPressVisual(VisualizationContext context, AssembledPressBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        rebuildInstances();
        transformModels(partialTick);
    }

    private void rebuildInstances() {
        if (shaft != null) shaft.delete();
        if (head != null) head.delete();
        if (pole != null) pole.delete();

        PartAssembly parts = blockEntity.getParts();
        this.coreInf = InfinityModelHooks.isInfinityMaterial(parts.core().materialId());
        this.driveInf = InfinityModelHooks.isInfinityMaterial(parts.drivetrain().materialId());
        this.headColor = -1;
        this.poleColor = -1;
        this.lastOffset = Float.NaN;

        shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(
                driveInf ? InfinityModelHooks.getShaftInfinityPartial() : AllPartialModels.SHAFT))
                .createInstance();
        shaft.rotateToFace(rotationAxis())
                .setup(blockEntity, blockEntity.getKineticSpeed())
                .setPosition(getVisualPosition());
        if (driveInf) {
            shaft.colorRgb(0xFFFFFF).light(LightTexture.FULL_BRIGHT);
        }
        shaft.setChanged();

        head = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(
                coreInf ? InfinityModelHooks.getPressHeadInfinityPartial() : TCPartialModels.HEAD))
                .createInstance();
        pole = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(
                driveInf ? InfinityModelHooks.getPressPoleInfinityPartial() : TCPartialModels.POLE))
                .createInstance();

        Quaternionf q = Axis.YP.rotationDegrees(
                AngleHelper.horizontalAngle(blockState.getValue(MechanicalPressBlock.HORIZONTAL_FACING)));
        head.rotation(q);
        pole.rotation(q);

        if (coreInf) {
            head.colorRgb(0xFFFFFF).light(LightTexture.FULL_BRIGHT).setChanged();
            headColor = 0xFFFFFF;
        }
        if (driveInf) {
            pole.colorRgb(0xFFFFFF).light(LightTexture.FULL_BRIGHT).setChanged();
            poleColor = 0xFFFFFF;
        }
    }

    @Override
    public void update(float pt) {
        PartAssembly parts = blockEntity.getParts();
        boolean newCoreInf = InfinityModelHooks.isInfinityMaterial(parts.core().materialId());
        boolean newDriveInf = InfinityModelHooks.isInfinityMaterial(parts.drivetrain().materialId());
        if (newCoreInf != coreInf || newDriveInf != driveInf) {
            rebuildInstances();
            updateLight(pt);
        } else {
            shaft.setup(blockEntity, blockEntity.getKineticSpeed()).setChanged();
        }
        transformModels(pt);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        transformModels(ctx.partialTick());
    }

    private void transformModels(float pt) {
        PartAssembly parts = blockEntity.getParts();
        boolean headChanged = false;
        boolean poleChanged = false;

        int newHead = coreInf ? 0xFFFFFF : TCMaterialColors.get(parts.core().materialId());
        int newPole = driveInf ? 0xFFFFFF : TCMaterialColors.get(parts.drivetrain().materialId());
        if (newHead != headColor) {
            headColor = newHead;
            head.colorRgb(newHead);
            headChanged = true;
        }
        if (newPole != poleColor) {
            poleColor = newPole;
            pole.colorRgb(newPole);
            poleChanged = true;
        }

        PressingBehaviour behaviour = blockEntity.getPressingBehaviour();
        float offset = behaviour.getRenderedHeadOffset(pt) * behaviour.mode.headOffset;
        boolean offsetChanged = offset != lastOffset;

        if (offsetChanged || headChanged) {
            head.position(getVisualPosition()).translatePosition(0.0f, -offset, 0.0f).setChanged();
        }
        if (offsetChanged || poleChanged) {
            pole.position(getVisualPosition()).translatePosition(0.0f, -offset, 0.0f).setChanged();
        }
        lastOffset = offset;
    }

    @Override
    public void updateLight(float partialTick) {
        if (driveInf) {
            shaft.light(LightTexture.FULL_BRIGHT).setChanged();
            pole.light(LightTexture.FULL_BRIGHT).setChanged();
        } else {
            relight(shaft, pole);
        }
        if (coreInf) {
            head.light(LightTexture.FULL_BRIGHT).setChanged();
        } else {
            relight(head);
        }
    }

    @Override
    protected void _delete() {
        if (shaft != null) shaft.delete();
        if (head != null) head.delete();
        if (pole != null) pole.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        if (shaft != null) consumer.accept(shaft);
        if (head != null) consumer.accept(head);
        if (pole != null) consumer.accept(pole);
    }
}
