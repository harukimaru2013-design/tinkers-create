package tinkers_create.machine;

import net.minecraft.nbt.CompoundTag;
import tinkers_create.part.MachinePart;
import tinkers_create.part.PartAssembly;
import tinkers_create.part.PartMaterials;
import tinkers_create.part.PartType;

/**
 * 機械のBlockEntityが持つ「パーツ構成」の入れ物。NBTの読み書きと、変更の検出をまとめている。
 * BlockEntityは親(Createの各機械)を継承するので、共通処理は継承ではなくこの部品を持たせる(コンポジション)。
 */
public final class PartHolder {

    private PartAssembly parts = new PartAssembly(
            new MachinePart(PartType.FRAME, PartMaterials.IRON.id()),
            new MachinePart(PartType.CORE, PartMaterials.IRON.id()),
            new MachinePart(PartType.DRIVETRAIN, PartMaterials.IRON.id())
    );

    public PartAssembly get() {
        return parts;
    }

    public void set(PartAssembly parts) {
        this.parts = parts;
    }

    public void write(CompoundTag tag) {
        tag.put(PartAssembly.NBT_KEY, parts.write());
    }

    /** NBTから読み込む。パーツ構成が変わったら true。 */
    public boolean read(CompoundTag tag) {
        if (!tag.contains(PartAssembly.NBT_KEY)) {
            return false;
        }
        CompoundTag before = parts.write();
        parts = PartAssembly.read(tag.getCompound(PartAssembly.NBT_KEY));
        return !before.equals(parts.write());
    }
}
