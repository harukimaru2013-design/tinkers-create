package tinkers_create.block.shaft;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

/**
 * 素材ごとのシャフトブロックが保持する KineticBlockEntity。
 * Create のシャフトとして回転・応力を伝達しつつ、TiC の "Material" タグで素材IDを保存・同期する。
 */
public class MaterialShaftBlockEntity extends KineticBlockEntity {

    private MaterialVariantId materialId = MaterialId.UNKNOWN;

    public MaterialShaftBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    public MaterialVariantId getMaterial() {
        return materialId;
    }

    public void setMaterial(MaterialVariantId material) {
        this.materialId = material != null ? material : MaterialId.UNKNOWN;
        notifyUpdate();
    }

    @Override
    protected void write(CompoundTag compound, boolean clientPacket) {
        super.write(compound, clientPacket);
        if (!MaterialId.UNKNOWN.equals(materialId)) {
            compound.putString(IMaterialItem.MATERIAL_TAG, materialId.toString());
        }
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        super.read(compound, clientPacket);
        if (compound.contains(IMaterialItem.MATERIAL_TAG)) {
            MaterialVariantId parsed = MaterialVariantId.tryParse(compound.getString(IMaterialItem.MATERIAL_TAG));
            materialId = parsed != null ? parsed : MaterialId.UNKNOWN;
        } else {
            materialId = MaterialId.UNKNOWN;
        }
    }
}
