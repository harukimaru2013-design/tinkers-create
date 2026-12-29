package tinkers_create.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import tinkers_create.TinkersCreate;
import tinkers_create.part.PartAssembly;

import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modifiers.slotless.OverslimeModifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MachineTraitRuntime {

    private static final ResourceLocation TIC_REPAIR_KIT =
            ResourceLocation.fromNamespaceAndPath("tconstruct", "repair_kit");

    private MachineTraitRuntime() {}

    public static Map<ResourceLocation, Integer> mergeToolModifiers(
            Map<ResourceLocation, Integer> baseTraits, ItemStack toolStack) {
        if (toolStack == null || toolStack.isEmpty() || !(toolStack.getItem() instanceof IModifiable modifiable)) {
            return baseTraits;
        }
        try {
            ItemStack working = toolStack.copy();
            ToolStack.ensureInitialized(working, modifiable.getToolDefinition());
            ToolStack tool = ToolStack.from(working);
            Map<ResourceLocation, Integer> merged = new HashMap<>(baseTraits);
            ResourceLocation[] ids = {
                    MachineTraitEffects.OVERSLIME,
                    MachineTraitEffects.OVERLORD,
                    MachineTraitEffects.OVERCAST,
                    MachineTraitEffects.OVERGROWTH,
                    MachineTraitEffects.OVERWORKED,
                    MachineTraitEffects.OVERWIELD
            };
            for (ResourceLocation id : ids) {
                int lv = tool.getModifierLevel(new slimeknights.tconstruct.library.modifiers.ModifierId(id));
                if (lv > 0) {
                    merged.merge(id, lv, Math::max);
                }
            }
            return merged;
        } catch (RuntimeException ignored) {
            return baseTraits;
        }
    }

    public static void syncOverslimeFromStack(ItemStack stack, PartAssembly parts,
                                              Map<ResourceLocation, Integer> traits,
                                              MachineTraitEffects.TraitState state) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof IModifiable modifiable)) {
            return;
        }
        try {
            ItemStack working = stack.copy();
            ToolStack.ensureInitialized(working, modifiable.getToolDefinition());
            ToolStack tool = ToolStack.from(working);
            ModifierEntry entry = tool.getModifier(TinkerModifiers.overslime.getId());
            if (entry.getLevel() > 0 && entry.getModifier() instanceof OverslimeModifier mod) {
                state.setOverslime(Math.max(0, mod.getShield(tool)));
            }
        } catch (RuntimeException ignored) {
        }
    }

    public static void writeOverslimeToStack(ItemStack stack, MachineTraitEffects.TraitState state) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof IModifiable modifiable)) {
            return;
        }
        try {
            ToolStack.ensureInitialized(stack, modifiable.getToolDefinition());
            ToolStack tool = ToolStack.from(stack);
            ModifierEntry entry = tool.getModifier(TinkerModifiers.overslime.getId());
            if (entry.getLevel() > 0 && entry.getModifier() instanceof OverslimeModifier mod) {
                mod.setShield(tool, entry, Math.max(0, state.overslime()));
                tool.updateStack(stack);
            }
        } catch (RuntimeException ignored) {
        }
    }

    public static void onProcessFinished(Level level, BlockPos pos, PartAssembly parts,
                                         Map<ResourceLocation, Integer> traits,
                                         MachineTraitEffects.TraitState state,
                                         MachineTraitEffects.EffectiveMultipliers mult,
                                         int processedCount) {
        if (level.isClientSide()) {
            return;
        }
        RandomSource random = level.getRandom();
        state.onProcessComplete(level.getGameTime());

        int maxDur = MachineTraitEffects.computeMaxDurability(parts, traits);

        int stoneLv = traits.getOrDefault(MachineTraitEffects.STONESHIELD, 0);
        if (stoneLv > 0 && random.nextFloat() < Math.min(1.0f, 0.20f * stoneLv)) {
            state.addStoneShield(3, stoneLv * 100);
        }

        int overwieldLv = traits.getOrDefault(MachineTraitEffects.OVERWIELD, 0);
        if (overwieldLv > 0 && state.overslime() > 0) {
            state.consumeOverslime(overwieldLv);
        }

        int dmg = Math.max(1, processedCount);
        boolean crit = mult.alwaysCrit() || (mult.critChance() > 0.0f && random.nextFloat() < mult.critChance());
        if (traits.getOrDefault(MachineTraitEffects.DECAY, 0) > 0 && random.nextFloat() < 0.25f) {
            dmg += 1;
        }
        if (traits.getOrDefault(MachineTraitEffects.SPINY, 0) > 0 && crit) {
            dmg += 1;
        }
        state.applyDamage(dmg, maxDur, traits, level, pos, random);

        int necroticLv = traits.getOrDefault(MachineTraitEffects.NECROTIC, 0);
        if (necroticLv > 0 && crit && random.nextFloat() < Math.min(0.50f, 0.15f * necroticLv)) {
            state.repair(necroticLv, traits);
        }

        int expLv = traits.getOrDefault(MachineTraitEffects.EXPERIENCED, 0);
        if (expLv > 0 && random.nextFloat() < Math.min(0.50f, 0.10f * expLv)) {
            state.repair(1, traits);
        }

        if (mult.nuggetChance() > 0.0f && random.nextFloat() < mult.nuggetChance()) {
            spawnBonusItem(level, pos, new ItemStack(Items.IRON_NUGGET, Math.max(1, processedCount)));
        }

        if (mult.goldNuggetChance() > 0.0f && random.nextFloat() < mult.goldNuggetChance()) {
            spawnBonusItem(level, pos, new ItemStack(Items.GOLD_NUGGET, Math.max(1, processedCount)));
        }
    }

    private static void spawnBonusItem(Level level, BlockPos pos, ItemStack stack) {
        ItemEntity entity = new ItemEntity(
                level, pos.getX() + 0.5, pos.getY() - 0.5, pos.getZ() + 0.5, stack);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    public static void appendDurabilityLine(List<Component> tooltip, PartAssembly parts,
                                            Map<ResourceLocation, Integer> traits,
                                            MachineTraitEffects.TraitState state) {
        int maxDur = MachineTraitEffects.computeMaxDurability(parts, traits);
        if (MachineTraitEffects.isUnbreakable(traits)) {
            tooltip.add(Component.literal("  耐久度: 不可壊").withStyle(ChatFormatting.AQUA));
        } else {
            int curDur = Math.max(0, maxDur - state.damage());
            if (state.isBroken()) {
                tooltip.add(Component.literal("  耐久度: 破損（修理キットで修復）").withStyle(ChatFormatting.RED));
            } else {
                ChatFormatting color = curDur * 4 <= maxDur ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
                tooltip.add(Component.literal(String.format("  耐久度: %d / %d", curDur, maxDur)).withStyle(color));
            }
        }
    }

    public static void appendStatusTooltip(List<Component> tooltip, PartAssembly parts,
                                           Map<ResourceLocation, Integer> traits,
                                           MachineTraitEffects.TraitState state,
                                           MachineTraitEffects.EffectiveMultipliers mult) {
        int maxDur = MachineTraitEffects.computeMaxDurability(parts, traits);
        int maxOverslime = MachineTraitEffects.computeMaxOverslime(maxDur, traits);
        if (maxOverslime > 0) {
            tooltip.add(Component.literal(String.format("  オーバースライム: %d / %d", state.overslime(), maxOverslime))
                    .withStyle(ChatFormatting.GREEN));
        }
        if (state.stoneShield() > 0) {
            tooltip.add(Component.literal("  ストーンシールド: " + state.stoneShield()).withStyle(ChatFormatting.GRAY));
        }
        if (state.frostShield() > 0) {
            tooltip.add(Component.literal("  フロストシールド: " + state.frostShield()).withStyle(ChatFormatting.AQUA));
        }
        if (mult.alwaysCrit()) {
            tooltip.add(Component.literal("  クリティカル率: 100%").withStyle(ChatFormatting.GOLD));
        } else if (mult.critChance() > 0.0f) {
            tooltip.add(Component.literal(String.format("  クリティカル率: %.0f%%", mult.critChance() * 100.0f))
                    .withStyle(ChatFormatting.GOLD));
        }
        if (mult.pierceCount() > 0) {
            tooltip.add(Component.literal("  貫通加工: +" + mult.pierceCount()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    @SubscribeEvent
    public static void onRightClickMachine(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof IAssembledMachine machine)) {
            return;
        }
        MachineTraitEffects.TraitState state = machine.getTraitState();
        if (state == null || state.damage() <= 0) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        Map<ResourceLocation, Integer> traits = MachineTraitEffects.collectTraits(machine.getParts());
        int baseRepair = 0;
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (TIC_REPAIR_KIT.equals(itemId)) {
            baseRepair = 250;
        } else if (stack.is(Items.STRING) && traits.getOrDefault(MachineTraitEffects.STRINGY, 0) > 0) {
            baseRepair = 140;
        }
        if (baseRepair <= 0) {
            return;
        }
        int repaired = state.repair(baseRepair, traits);
        if (repaired > 0) {
            Player player = event.getEntity();
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            be.setChanged();
            level.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), 3);
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4f, 1.4f);
            int maxDur = MachineTraitEffects.computeMaxDurability(machine.getParts(), traits);
            player.displayClientMessage(Component.literal(
                    String.format("機械を修理しました (+%d → %d/%d)", repaired, Math.max(0, maxDur - state.damage()), maxDur)), true);
            event.setCanceled(true);
        }
    }
}
