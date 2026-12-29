package tinkers_create.block.casing;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import tinkers_create.registry.TCBlockEntities;

import javax.annotation.Nullable;

public class MaterialCasingBlockEntity extends BlockEntity {

    public static final ModelProperty<Boolean> IS_INFINITY = new ModelProperty<>();
    private static final ResourceLocation TICEX_INFINITY =
            ResourceLocation.fromNamespaceAndPath("ticex", "infinity");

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
            if (level.isClientSide()) {
                requestModelDataUpdate();
            }
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public @NotNull ModelData getModelData() {
        boolean inf = !MaterialId.UNKNOWN.equals(materialId) && TICEX_INFINITY.equals(materialId.getId());
        return ModelData.builder().with(IS_INFINITY, inf).build();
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
                requestModelDataUpdate();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
