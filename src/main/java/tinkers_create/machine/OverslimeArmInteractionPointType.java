package tinkers_create.machine;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import tinkers_create.TinkersCreate;

import java.util.Map;

public class OverslimeArmInteractionPointType extends ArmInteractionPointType {

    private static final TagKey<Item> TAG_SLIMEBALLS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "slimeballs"));

    public static void register() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "overslime_machine");
        if (!CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE.containsKey(id)) {
            Registry.register(CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE, id, new OverslimeArmInteractionPointType());
        }
    }

    public static int getOverslimeAmount(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.is(Items.SLIME_BLOCK)) {
            return 450;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id != null) {
            String path = id.getPath();
            if (path.endsWith("_slime_block") || path.equals("congealed_slime")) {
                return 450;
            }
            if (path.endsWith("slime_crystal")) {
                return 150;
            }
            if (path.endsWith("slime_ball")) {
                return 50;
            }
        }
        if (stack.is(Items.SLIME_BALL) || stack.is(TAG_SLIMEBALLS)) {
            return 50;
        }
        return 0;
    }

    @Override
    public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof IAssembledMachine;
    }

    @Override
    public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
        return new OverslimeArmPoint(this, level, pos, state);
    }

    @Override
    public int getPriority() {
        return 10;
    }

    public static class OverslimeArmPoint extends AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint {

        public OverslimeArmPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state) {
            super(type, level, pos, state);
        }

        @Override
        public ItemStack insert(ItemStack stack, boolean simulate) {
            int gain = getOverslimeAmount(stack);
            if (gain <= 0) {
                return stack;
            }
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof IAssembledMachine machine)) {
                return stack;
            }
            MachineTraitEffects.TraitState state = machine.getTraitState();
            if (state == null) {
                return stack;
            }
            Map<ResourceLocation, Integer> traits = machine.getCachedTraits();
            if (traits.isEmpty()) {
                traits = MachineTraitEffects.collectTraits(machine.getParts());
            }
            int maxDur = MachineTraitEffects.computeMaxDurability(machine.getParts(), traits);
            int maxOverslime = MachineTraitEffects.computeMaxOverslime(maxDur, traits);
            if (maxOverslime <= 0 || state.overslime() >= maxOverslime) {
                return stack;
            }
            if (!simulate) {
                state.addOverslime(gain, maxOverslime, traits);
                be.setChanged();
                level.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), 3);
                level.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 0.4f, 1.2f);
            }
            ItemStack remainder = stack.copy();
            remainder.shrink(1);
            return remainder;
        }
    }
}
