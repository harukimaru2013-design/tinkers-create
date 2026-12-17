package tinkers_create.client;

import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;
import org.joml.Quaternionf;
import tinkers_create.block.press.AssembledPressBlockEntity;
import tinkers_create.part.PartAssembly;

import java.util.function.Consumer;

/** Flywheel使用時のヘッド/ポール描画。ヘッド=加工プレートの色、ポール=バインドの色。 */
public class AssembledPressVisual extends ShaftVisual<AssembledPressBlockEntity> implements SimpleDynamicVisual {

    private final OrientedInstance head;
    private final OrientedInstance pole;
    private int headColor = -1;
    private int poleColor = -1;

    public AssembledPressVisual(VisualizationContext context, AssembledPressBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);

        head = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(TCPartialModels.HEAD)).createInstance();
        pole = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(TCPartialModels.POLE)).createInstance();

        Quaternionf q = Axis.YP.rotationDegrees(
                AngleHelper.horizontalAngle(blockState.getValue(MechanicalPressBlock.HORIZONTAL_FACING)));
        head.rotation(q);
        pole.rotation(q);

        transformModels(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        transformModels(ctx.partialTick());
    }

    private void transformModels(float pt) {
        PartAssembly parts = blockEntity.getParts();
        int newHead = TCMaterialColors.get(parts.core().materialId());
        int newPole = TCMaterialColors.get(parts.drivetrain().materialId());
        if (newHead != headColor) {
            headColor = newHead;
            head.colorRgb(newHead);
        }
        if (newPole != poleColor) {
            poleColor = newPole;
            pole.colorRgb(newPole);
        }

        PressingBehaviour behaviour = blockEntity.getPressingBehaviour();
        float offset = behaviour.getRenderedHeadOffset(pt) * behaviour.mode.headOffset;
        head.position(getVisualPosition()).translatePosition(0.0f, -offset, 0.0f).setChanged();
        pole.position(getVisualPosition()).translatePosition(0.0f, -offset, 0.0f).setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(new FlatLit[]{head, pole});
    }

    @Override
    protected void _delete() {
        super._delete();
        head.delete();
        pole.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        consumer.accept(head);
        consumer.accept(pole);
    }
}
