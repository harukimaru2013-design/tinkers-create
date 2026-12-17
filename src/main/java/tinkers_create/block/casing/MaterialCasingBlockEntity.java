package tinkers_create.block.casing;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.registry.TCBlockEntities;

import javax.annotation.Nullable;

/**
 * 素材ごとのケーシングブロックが保持する BlockEntity。
 * TiC の IMaterialItem と同じ "Material" タグで素材IDを保存・同期する。
 */
public class MaterialCasingBlockEntity extends BlockEntity {

    private MaterialVariantId materialId = MaterialId.UNKNOWN;

    public MaterialCasingBlockEntity(BlockPos pos, BlockState state) {
        super(TCBlockEntities.MATERIAL_CASING.get(), pos, state);
    }

    public MaterialVariantId getMaterial() {
        return materialId;
    }

    public void setMaterial(MaterialVariantId material) {
        this.materialId = material != null ? material : MaterialId.UNKNOWN;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!MaterialId.UNKNOWN.equals(materialId)) {
            tag.putString(IMaterialItem.MATERIAL_TAG, materialId.toString());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains(IMaterialItem.MATERIAL_TAG)) {
            MaterialVariantId parsed = MaterialVariantId.tryParse(tag.getString(IMaterialItem.MATERIAL_TAG));
            materialId = parsed != null ? parsed : MaterialId.UNKNOWN;
        } else {
            materialId = MaterialId.UNKNOWN;
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            load(tag);
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
