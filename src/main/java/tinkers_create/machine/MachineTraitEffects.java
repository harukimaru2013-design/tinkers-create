package tinkers_create.machine;

import com.simibubi.create.infrastructure.config.AllConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import tinkers_create.TinkersCreate;
import tinkers_create.block.depot.HeatDepotBlock;
import tinkers_create.part.PartAssembly;
import tinkers_create.part.PartMaterials;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = TinkersCreate.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MachineTraitEffects {

    public static final int CLOUD_HEIGHT_Y = 192;
    public static final int DEEPSLATE_TOP_Y = 0;
    public static final float HOT_BIOME_TEMP = 1.0f;
    public static final float COLD_BIOME_TEMP = 0.2f;
    public static final float LOW_SU_THRESHOLD = 1024.0f;
    public static final float HIGH_SU_THRESHOLD = 4096.0f;
    public static final float TANNED_FREE_RPM = 16.0f;
    public static final float STREAK_RESET_TICKS = 100.0f;
    public static final int DECIDUOUS_RADIUS = 3;
    public static final float DECIDUOUS_SU_EFFICIENCY = 1.50f;
    public static final int DEFAULT_MAX_DURABILITY = 250;

    private static final TagKey<Item> TAG_INGOTS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots"));
    private static final TagKey<Item> TAG_ORES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ores"));
    private static final TagKey<Item> TAG_NUGGETS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "nuggets"));
    private static final TagKey<Item> TAG_RAW_MATERIALS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "raw_materials"));
    private static final TagKey<Item> TAG_STORAGE_BLOCKS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks"));

    private static ResourceLocation tc(String path) {
        return ResourceLocation.fromNamespaceAndPath("tconstruct", path);
    }

    private static ResourceLocation ticex(String path) {
        return ResourceLocation.fromNamespaceAndPath("ticex", path);
    }

    public static final ResourceLocation AIRBORN = tc("airborn");
    public static final ResourceLocation AIRBORNE = tc("airborne");
    public static final ResourceLocation AMBUSH = tc("ambush");
    public static final ResourceLocation ANTITOXIN = tc("antitoxin");
    public static final ResourceLocation AUTOSMELT = tc("autosmelt");
    public static final ResourceLocation CONDUCTING = tc("conducting");
    public static final ResourceLocation CRUMBLING = tc("crumbling");
    public static final ResourceLocation CULTIVATED = tc("cultivated");
    public static final ResourceLocation DECAY = tc("decay");
    public static final ResourceLocation DECIDUOUS = tc("deciduous");
    public static final ResourceLocation DENSE = tc("dense");
    public static final ResourceLocation DUCTILE = tc("ductile");
    public static final ResourceLocation DWARVEN = tc("dwarven");
    public static final ResourceLocation ENHANCED = tc("enhanced");
    public static final ResourceLocation ENTANGLED = tc("entangled");
    public static final ResourceLocation EXPERIENCED = tc("experienced");
    public static final ResourceLocation FEATHERWEIGHT = tc("featherweight");
    public static final ResourceLocation FIERY = tc("fiery");
    public static final ResourceLocation FLAMESTANCE = tc("flamestance");
    public static final ResourceLocation FORTIFIED = tc("fortified");
    public static final ResourceLocation FORTUNE = tc("fortune");
    public static final ResourceLocation FROSTSHIELD = tc("frostshield");
    public static final ResourceLocation GODSPEED = tc("godspeed");
    public static final ResourceLocation HEAVY = tc("heavy");
    public static final ResourceLocation INSATIABLE = tc("insatiable");
    public static final ResourceLocation JAGGED = tc("jagged");
    public static final ResourceLocation LACERATING = tc("lacerating");
    public static final ResourceLocation LIGHTWEIGHT = tc("lightweight");
    public static final ResourceLocation LOOTING = tc("looting");
    public static final ResourceLocation MAINTAINED = tc("maintained");
    public static final ResourceLocation MOMENTUM = tc("momentum");
    public static final ResourceLocation NECROTIC = tc("necrotic");
    public static final ResourceLocation OVERCAST = tc("overcast");
    public static final ResourceLocation OVERGROWTH = tc("overgrowth");
    public static final ResourceLocation OVERLORD = tc("overlord");
    public static final ResourceLocation OVERSLIME = tc("overslime");
    public static final ResourceLocation OVERWIELD = tc("overwield");
    public static final ResourceLocation OVERWORKED = tc("overworked");
    public static final ResourceLocation PIERCE = tc("pierce");
    public static final ResourceLocation PRESERVED = tc("preserved");
    public static final ResourceLocation RAGING = tc("raging");
    public static final ResourceLocation SCORCHING = tc("scorching");
    public static final ResourceLocation SEARING = tc("searing");
    public static final ResourceLocation SHOCK = tc("shock");
    public static final ResourceLocation SOLAR_POWERED = tc("solar_powered");
    public static final ResourceLocation SOLID = tc("solid");
    public static final ResourceLocation SPECTRAL = tc("spectral");
    public static final ResourceLocation SPINY = tc("spiny");
    public static final ResourceLocation STONEBOUND = tc("stonebound");
    public static final ResourceLocation STONESHIELD = tc("stoneshield");
    public static final ResourceLocation STRINGY = tc("stringy");
    public static final ResourceLocation TANNED = tc("tanned");
    public static final ResourceLocation TEMPERATE = tc("temperate");
    public static final ResourceLocation TURTLE_SHELL = tc("turtle_shell");
    public static final ResourceLocation UNBURDENED = tc("unburdened");
    public static final ResourceLocation VALIANT = tc("valiant");
    public static final ResourceLocation VINTAGE = tc("vintage");
    public static final ResourceLocation WORLDBOUND = tc("worldbound");
    public static final ResourceLocation AMORPHOUS = tc("amorphous");
    public static final ResourceLocation UNBREAKABLE = tc("unbreakable");

    public static final ResourceLocation ETERNAL = ticex("eternal");
    public static final ResourceLocation TELESCOPE = ticex("telescope");
    public static final ResourceLocation PLANETARIUM = ticex("planetarium");
    public static final ResourceLocation OMNIPOTENCE = ticex("omnipotence");
    public static final ResourceLocation COSMIC_LUCK = ticex("cosmic_luck");
    public static final ResourceLocation COSMIC_UNBREAKABLE = ticex("cosmic_unbreakable");
    public static final ResourceLocation SASSY = ticex("sassy");
    public static final ResourceLocation DEFLECTION = ticex("deflection");
    public static final ResourceLocation DUNGEON_MASTER = ticex("dungeon_master");
    public static final ResourceLocation UNRAVEL = ticex("unravel");
    public static final ResourceLocation SOUL_RENDING = ticex("soul_rending");
    public static final ResourceLocation DRAGON_FORCE = ticex("dragon_force");
    public static final ResourceLocation SKULLFIRE = ticex("skullfire");
    public static final ResourceLocation BLAZING_FLAME = ticex("blazing_flame");
    public static final ResourceLocation BLAZING_FORTUNE = ticex("blazing_fortune");

    private static final float DENSE_SU_EFF = 0.20f;
    private static final float DENSE_RPM_PENALTY = 0.10f;
    private static final float DUCTILE_RPM = 0.05f;
    private static final float DUCTILE_SU_EFF = 0.10f;
    private static final float FEATHERWEIGHT_RPM = 0.05f;
    private static final float FEATHERWEIGHT_SU_EFF = 0.05f;
    private static final float GODSPEED_RPM = 0.10f;
    private static final float GODSPEED_SU_EFF = 0.05f;
    private static final float LIGHTWEIGHT_RPM = 0.08f;
    private static final float LIGHTWEIGHT_SU_EFF = 0.08f;
    private static final float OVERCAST_SU_EFF = 0.15f;
    private static final float PRESERVED_SU_EFF = 0.15f;
    private static final float SOLID_SU_EFF = 0.15f;
    private static final float SOLID_RPM_PENALTY = 0.08f;
    private static final float SPINY_RPM = 0.10f;
    private static final float SPINY_SU_PENALTY = 0.10f;
    private static final float STONESHIELD_SU_EFF = 0.15f;
    private static final float FORTUNE_RPM = 0.08f;
    private static final float AMORPHOUS_RPM_PENALTY = 0.10f;
    private static final float HEAVY_RPM = 0.15f;
    private static final float VINTAGE_RPM_PENALTY = 0.10f;

    private static final float AIRBORN_SU_EFF = 0.15f;
    private static final float AIRBORNE_RPM = 0.15f;
    private static final float DWARVEN_RPM = 0.15f;
    private static final float FLAMESTANCE_BONUS = 0.20f;
    private static final float FLAMESTANCE_PENALTY = 0.10f;
    private static final float FROSTSHIELD_SU_EFF = 0.15f;
    private static final float TEMPERATE_COLD_PER_POWER = 0.15f;
    private static final float TEMPERATE_PENALTY = 0.10f;
    private static final float SOLAR_SU_EFF = 0.15f;
    private static final float SHOCK_RPM = 0.15f;
    private static final float TURTLE_BONUS = 0.10f;

    private static final float AMBUSH_CRIT = 0.20f;
    private static final float ANTITOXIN_RPM = 0.20f;
    private static final float CONDUCTING_CRIT_MULT_PER_LV = 0.25f;
    private static final float CRUMBLING_RPM = 0.10f;
    private static final float ENTANGLED_RPM_PER_LV = 6.0f / PartMaterials.REF_MINING_SPEED;
    private static final float DUNGEON_MASTER_RPM_PER_LV = 5.0f / PartMaterials.REF_MINING_SPEED;
    private static final float JAGGED_SU_EFF = 0.15f;
    private static final float MAINTAINED_RPM = 0.20f;
    private static final float OVERWIELD_RPM = 0.20f;
    private static final float RAGING_CRIT = 0.25f;
    private static final float SCORCHING_CRIT = 0.15f;
    private static final float SEARING_RPM = 0.20f;
    private static final float STONEBOUND_RPM = 0.20f;
    private static final float UNBURDENED_RPM = 0.10f;

    private static final float EXPERIENCED_PER_COUNT = 0.001f;
    private static final float EXPERIENCED_MAX_BONUS = 1.00f;
    private static final float INSATIABLE_CRIT_PER_COUNT = 0.02f;
    private static final float INSATIABLE_CRIT_MAX = 0.50f;
    private static final float MOMENTUM_STEP = 0.02f;
    private static final float MOMENTUM_MAX_PER_LEVEL = 0.20f;
    private static final float OVERGROWTH_PER_100 = 0.01f;
    private static final float OVERGROWTH_MAX_PER_LEVEL = 0.25f;
    private static final float OVERWORKED_SCALE_PER_LEVEL = 0.25f;

    private static final float LACERATING_CHANCE_PER_LEVEL = 0.15f;
    private static final float LOOTING_CHANCE_PER_LEVEL = 0.20f;
    private static final float VALIANT_CRIT_PER_LEVEL = 0.15f;
    private static final float SPINY_CRIT_PER_LEVEL = 0.15f;
    private static final float TELESCOPE_BONUS_PER_LEVEL = 0.20f;
    private static final float PLANETARIUM_CRIT_PER_LEVEL = 0.25f;
    private static final float DUCTILE_CRIT_PER_LEVEL = 0.05f;
    private static final float SOUL_RENDING_CHANCE_PER_LEVEL = 0.10f;
    private static final float SKULLFIRE_CHANCE_PER_LEVEL = 0.10f;

    private MachineTraitEffects() {}

    public static final class TraitState {
        private int experiencedCount;
        private int overgrowthCount;
        private int streakCount;
        private long lastProcessTick;

        private int damage;
        private int overslime;
        private int stoneShield;
        private int frostShield;
        private boolean broken;

        public void onProcessComplete(long gameTime) {
            if (experiencedCount < Integer.MAX_VALUE) {
                experiencedCount++;
            }
            if (overgrowthCount < Integer.MAX_VALUE) {
                overgrowthCount++;
            }
            if (lastProcessTick > 0 && gameTime - lastProcessTick <= STREAK_RESET_TICKS) {
                if (streakCount < Integer.MAX_VALUE) {
                    streakCount++;
                }
            } else {
                streakCount = 1;
            }
            lastProcessTick = gameTime;
        }

        public void tickReset(long gameTime) {
            if (streakCount > 0 && lastProcessTick > 0 && gameTime - lastProcessTick > STREAK_RESET_TICKS) {
                streakCount = 0;
            }
        }

        public void tickPassive(Level level, BlockPos pos, Map<ResourceLocation, Integer> traits,
                                int maxOverslime, RandomSource random) {
            int growLv = lvl(traits, OVERGROWTH);
            if (growLv > 0 && maxOverslime > 0 && overslime < maxOverslime) {
                float scale = 1.0f + OVERWORKED_SCALE_PER_LEVEL * lvl(traits, OVERWORKED);
                if (random.nextFloat() < Math.min(1.0f, 0.05f * growLv * scale)) {
                    addOverslime(1, maxOverslime, traits);
                }
            }
            if (frostShield < lvl(traits, FROSTSHIELD) * 100 && level.getBiome(pos).value().getBaseTemperature() <= COLD_BIOME_TEMP) {
                if (random.nextFloat() < 0.05f) {
                    frostShield = Math.min(lvl(traits, FROSTSHIELD) * 100, frostShield + 1);
                }
            }
        }

        public void applyDamage(int amount, int maxDurability, Map<ResourceLocation, Integer> traits,
                                @Nullable Level level, @Nullable BlockPos pos, RandomSource random) {
            if (amount <= 0 || maxDurability <= 0 || isUnbreakable(traits)) {
                return;
            }
            if (lvl(traits, TANNED) > 0) {
                amount = Math.min(1, amount);
            }
            int denseLv = lvl(traits, DENSE);
            if (denseLv > 0) {
                double negateChance = 1.0 - (1.0 / Math.pow(1.5, denseLv));
                if (random.nextDouble() < negateChance) {
                    return;
                }
            }
            int solarLv = lvl(traits, SOLAR_POWERED);
            if (solarLv > 0 && level != null && pos != null && level.isDay() && level.canSeeSky(pos.above())) {
                float skyLight = level.getMaxLocalRawBrightness(pos.above());
                float negateChance = Math.min(0.95f, (0.04f + 0.01f * solarLv) * skyLight);
                if (random.nextFloat() < negateChance) {
                    return;
                }
            }
            if (lvl(traits, AIRBORN) > 0 && pos != null && pos.getY() >= CLOUD_HEIGHT_Y) {
                if (random.nextFloat() < 0.25f) {
                    return;
                }
            }
            int turtleLv = lvl(traits, TURTLE_SHELL);
            if (turtleLv > 0 && level != null && pos != null && isInWaterOrRain(level, pos)) {
                if (random.nextFloat() < Math.min(0.80f, 0.20f * turtleLv)) {
                    return;
                }
            }
            if (stoneShield > 0) {
                int used = Math.min(stoneShield, amount);
                stoneShield -= used;
                amount -= used;
                if (amount <= 0) {
                    return;
                }
            }
            if (frostShield > 0) {
                int used = Math.min(frostShield, amount);
                frostShield -= used;
                amount -= used;
                if (amount <= 0) {
                    return;
                }
            }
            if (lvl(traits, OVERSLIME) > 0 && overslime > 0) {
                int used = Math.min(overslime, amount);
                overslime -= used;
                amount -= used;
                if (amount <= 0) {
                    return;
                }
            }
            damage = Math.min(maxDurability, damage + amount);
            if (damage >= maxDurability) {
                broken = true;
            }
        }

        public int repair(int baseAmount, Map<ResourceLocation, Integer> traits) {
            if (baseAmount <= 0 || damage <= 0) {
                return 0;
            }
            float factor = 1.0f;
            factor += 0.50f * lvl(traits, CULTIVATED);
            factor += 0.15f * lvl(traits, PRESERVED);
            int denseLv = lvl(traits, DENSE);
            if (denseLv > 0 && denseLv <= 5) {
                factor *= Math.max(0.1f, 1.0f - 0.025f * denseLv * (11.0f - denseLv));
            } else if (denseLv >= 6) {
                factor *= Math.max(0.1f, 0.50f - 0.05f * denseLv);
            }
            int repaired = Math.min(damage, Math.max(1, Math.round(baseAmount * factor)));
            damage -= repaired;
            if (damage <= 0) {
                damage = 0;
                broken = false;
            }
            return repaired;
        }

        public void addOverslime(int amount, int maxOverslime, Map<ResourceLocation, Integer> traits) {
            if (amount <= 0 || maxOverslime <= 0) {
                return;
            }
            float scale = 1.0f + OVERWORKED_SCALE_PER_LEVEL * lvl(traits, OVERWORKED);
            int gain = Math.max(1, Math.round(amount * scale));
            overslime = Math.min(maxOverslime, overslime + gain);
        }

        public int consumeOverslime(int amount) {
            int used = Math.min(overslime, Math.max(0, amount));
            overslime -= used;
            return used;
        }

        public void addStoneShield(int amount, int maxShield) {
            if (amount <= 0 || maxShield <= 0) {
                return;
            }
            stoneShield = Math.min(maxShield, stoneShield + amount);
        }

        public int experiencedCount() { return experiencedCount; }
        public int overgrowthCount() { return overgrowthCount; }
        public int streakCount() { return streakCount; }
        public int damage() { return damage; }
        public int overslime() { return overslime; }
        public void setOverslime(int value) { this.overslime = Math.max(0, value); }
        public int stoneShield() { return stoneShield; }
        public int frostShield() { return frostShield; }
        public boolean isBroken() { return broken; }

        public float durabilityRatio(int maxDurability) {
            if (maxDurability <= 0) {
                return 1.0f;
            }
            return Math.max(0.0f, Math.min(1.0f, (maxDurability - damage) / (float) maxDurability));
        }

        public void write(CompoundTag parent) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("Exp", experiencedCount);
            tag.putInt("Grow", overgrowthCount);
            tag.putInt("Streak", streakCount);
            tag.putLong("LastTick", lastProcessTick);
            tag.putInt("Damage", damage);
            tag.putInt("Overslime", overslime);
            tag.putInt("StoneShield", stoneShield);
            tag.putInt("FrostShield", frostShield);
            tag.putBoolean("Broken", broken);
            parent.put("TCTraitState", tag);
        }

        public void read(CompoundTag parent) {
            if (!parent.contains("TCTraitState")) {
                return;
            }
            CompoundTag tag = parent.getCompound("TCTraitState");
            experiencedCount = tag.getInt("Exp");
            overgrowthCount = tag.getInt("Grow");
            streakCount = tag.getInt("Streak");
            lastProcessTick = tag.getLong("LastTick");
            damage = tag.getInt("Damage");
            overslime = tag.getInt("Overslime");
            stoneShield = tag.getInt("StoneShield");
            frostShield = tag.getInt("FrostShield");
            broken = tag.getBoolean("Broken");
        }
    }

    public record RuntimeContext(
            @Nullable Level level,
            @Nullable BlockPos pos,
            float rawRpm,
            float currentSu,
            boolean hasFilter,
            boolean recipeNeedsBurner,
            boolean inputHasMetal,
            int inputCount,
            @Nullable TraitState state,
            int maxDurability
    ) {
        public RuntimeContext(@Nullable Level level, @Nullable BlockPos pos, float rawRpm, float currentSu,
                              boolean hasFilter, boolean recipeNeedsBurner, boolean inputHasMetal,
                              int inputCount, @Nullable TraitState state) {
            this(level, pos, rawRpm, currentSu, hasFilter, recipeNeedsBurner, inputHasMetal,
                    inputCount, state, DEFAULT_MAX_DURABILITY);
        }

        public static RuntimeContext basic(@Nullable Level level, @Nullable BlockPos pos,
                                           float rawRpm, float currentSu, @Nullable TraitState state) {
            return new RuntimeContext(level, pos, rawRpm, currentSu, false, false, false, 0, state, DEFAULT_MAX_DURABILITY);
        }
    }

    public record EffectiveMultipliers(
            float rpmMultiplier,
            float suEfficiency,
            boolean suZero,
            float extraProcessChance,
            float doubleOutputChance,
            boolean ignoreBurner,
            boolean emitLight,
            int bonusUpgradeSlots,
            int bonusAbilitySlots,
            float critChance,
            int pierceCount,
            boolean alwaysCrit,
            boolean unravel,
            boolean deflection,
            float nuggetChance,
            float goldNuggetChance,
            int bonusFortune,
            boolean isBroken
    ) {
        public static final EffectiveMultipliers DEFAULT =
                new EffectiveMultipliers(1.0f, 1.0f, false, 0.0f, 0.0f, false, false, 0, 0,
                        0.0f, 0, false, false, false, 0.0f, 0.0f, 0, false);

        public float stressCostFactor() {
            if (suZero) {
                return 0.0f;
            }
            return 1.0f / Math.max(0.1f, suEfficiency);
        }

        public int rollProcessCount(RandomSource random) {
            int count = 1 + Math.max(0, pierceCount);
            boolean crit = alwaysCrit || (critChance > 0.0f && random.nextFloat() < Math.min(1.0f, critChance));
            if (crit) {
                count += 1;
                if (unravel && random.nextFloat() < 0.30f) {
                    count += 1;
                }
            }
            return count;
        }
    }

    public static boolean isUnbreakable(Map<ResourceLocation, Integer> traits) {
        return lvl(traits, UNBREAKABLE) > 0
                || lvl(traits, ETERNAL) > 0
                || lvl(traits, COSMIC_UNBREAKABLE) > 0;
    }

    public static int computeMaxDurability(@Nullable PartAssembly parts, Map<ResourceLocation, Integer> traits) {
        int base = (parts != null && parts.frame().material().durability() > 0)
                ? parts.frame().material().durability()
                : DEFAULT_MAX_DURABILITY;
        float mult = 1.0f;
        mult += 0.10f * lvl(traits, DUCTILE);
        mult += 0.15f * lvl(traits, PRESERVED);
        int overlordLv = lvl(traits, OVERLORD);
        if (overlordLv > 0 && overlordLv <= 6) {
            mult *= Math.max(0.05f, 1.0f - 0.15f * overlordLv);
        } else if (overlordLv >= 7) {
            mult *= 0.00001f;
        }
        return Math.max(1, Math.round(base * mult));
    }

    public static int computeMaxOverslime(int baseDurability, Map<ResourceLocation, Integer> traits) {
        int cap = 0;
        if (lvl(traits, OVERSLIME) > 0) {
            cap += 50;
        }
        int overlordLv = lvl(traits, OVERLORD);
        if (overlordLv > 0) {
            cap += Math.round(baseDurability * 0.10f * overlordLv);
        }
        int overcastLv = lvl(traits, OVERCAST);
        if (overcastLv > 0) {
            cap += 25 * overcastLv;
            cap = Math.round(cap * (1.0f + 0.50f * overcastLv));
        }
        return Math.max(0, cap);
    }

    public static Map<ResourceLocation, Integer> collectTraits(@Nullable PartAssembly parts) {
        if (parts == null || !MaterialRegistry.isFullyLoaded()) {
            return Collections.emptyMap();
        }
        Map<ResourceLocation, Integer> map = new HashMap<>();
        addMaterialTraits(map, parts.frame().materialId());
        addMaterialTraits(map, parts.core().materialId());
        addMaterialTraits(map, parts.drivetrain().materialId());
        return map;
    }

    private static void addMaterialTraits(Map<ResourceLocation, Integer> out, ResourceLocation materialId) {
        try {
            List<ModifierEntry> traits = MaterialRegistry.getInstance()
                    .getTraits(new MaterialId(materialId), HeadMaterialStats.ID);
            for (ModifierEntry entry : traits) {
                if (entry.isBound() && entry.getLevel() > 0) {
                    out.merge(entry.getId(), entry.getLevel(), Integer::sum);
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static boolean isMetalStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(TAG_INGOTS) || stack.is(TAG_ORES) || stack.is(TAG_NUGGETS)
                || stack.is(TAG_RAW_MATERIALS) || stack.is(TAG_STORAGE_BLOCKS);
    }

    public static boolean isInWaterOrRain(Level level, BlockPos pos) {
        return level.getFluidState(pos).isSource()
                || !level.getFluidState(pos).isEmpty()
                || level.isRainingAt(pos.above());
    }

    public static boolean hasNearbyDeciduous(@Nullable Level level, @Nullable BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        for (int dx = -DECIDUOUS_RADIUS; dx <= DECIDUOUS_RADIUS; dx++) {
            for (int dz = -DECIDUOUS_RADIUS; dz <= DECIDUOUS_RADIUS; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = pos.offset(dx, dy, dz);
                    if (!level.isLoaded(p)) {
                        continue;
                    }
                    BlockEntity be = level.getBlockEntity(p);
                    if (be instanceof IAssembledMachine machine) {
                        Map<ResourceLocation, Integer> traits = collectTraits(machine.getParts());
                        if (traits.getOrDefault(DECIDUOUS, 0) > 0) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static EffectiveMultipliers evaluate(Map<ResourceLocation, Integer> traits, RuntimeContext ctx) {
        if (traits.isEmpty() && (ctx.level() == null || ctx.pos() == null)) {
            return EffectiveMultipliers.DEFAULT;
        }

        float rpmBonus = 0.0f;
        float suEffBonus = 0.0f;
        float hotRpmPenalty = 0.0f;
        float hotSuPenalty = 0.0f;
        boolean suZero = false;
        float extraProcessChance = 0.0f;
        float doubleOutputChance = 0.0f;
        boolean ignoreBurner = false;
        boolean emitLight = false;
        int bonusUpgradeSlots = 0;
        int bonusAbilitySlots = 0;
        float critChance = 0.0f;
        float critMultiplier = 1.0f;
        int pierceCount = 0;
        boolean alwaysCrit = false;
        boolean unravel = lvl(traits, UNRAVEL) > 0;
        boolean deflection = lvl(traits, DEFLECTION) > 0;
        float nuggetChance = SOUL_RENDING_CHANCE_PER_LEVEL * lvl(traits, SOUL_RENDING);
        float goldNuggetChance = SKULLFIRE_CHANCE_PER_LEVEL * lvl(traits, SKULLFIRE);
        int bonusFortune = 10 * lvl(traits, COSMIC_LUCK);

        int overworkedLv = lvl(traits, OVERWORKED);
        float overslimeScale = 1.0f + OVERWORKED_SCALE_PER_LEVEL * overworkedLv;

        int dense = lvl(traits, DENSE);
        if (dense > 0) {
            suEffBonus += DENSE_SU_EFF * dense;
            rpmBonus -= DENSE_RPM_PENALTY * dense;
        }
        int ductile = lvl(traits, DUCTILE);
        if (ductile > 0) {
            rpmBonus += DUCTILE_RPM * ductile;
            suEffBonus += DUCTILE_SU_EFF * ductile;
            critChance += DUCTILE_CRIT_PER_LEVEL * ductile;
        }
        int feather = lvl(traits, FEATHERWEIGHT);
        if (feather > 0) {
            rpmBonus += FEATHERWEIGHT_RPM * feather;
            suEffBonus += FEATHERWEIGHT_SU_EFF * feather;
        }
        int godspeed = lvl(traits, GODSPEED);
        if (godspeed > 0) {
            rpmBonus += GODSPEED_RPM * godspeed;
            suEffBonus += GODSPEED_SU_EFF * godspeed;
        }
        int lightweight = lvl(traits, LIGHTWEIGHT);
        if (lightweight > 0) {
            rpmBonus += LIGHTWEIGHT_RPM * lightweight;
            suEffBonus += LIGHTWEIGHT_SU_EFF * lightweight;
        }
        int overcast = lvl(traits, OVERCAST);
        if (overcast > 0) {
            suEffBonus += OVERCAST_SU_EFF * overcast * overslimeScale;
        }
        int preserved = lvl(traits, PRESERVED);
        if (preserved > 0) {
            suEffBonus += PRESERVED_SU_EFF * preserved;
        }
        int solid = lvl(traits, SOLID);
        if (solid > 0) {
            suEffBonus += SOLID_SU_EFF * solid;
            rpmBonus -= SOLID_RPM_PENALTY * solid;
        }
        int spiny = lvl(traits, SPINY);
        if (spiny > 0) {
            rpmBonus += SPINY_RPM * spiny;
            suEffBonus -= SPINY_SU_PENALTY * spiny;
            critChance += SPINY_CRIT_PER_LEVEL * spiny;
        }
        int stoneshield = lvl(traits, STONESHIELD);
        if (stoneshield > 0) {
            suEffBonus += STONESHIELD_SU_EFF * stoneshield;
        }
        int fortune = lvl(traits, FORTUNE);
        if (fortune > 0) {
            rpmBonus += FORTUNE_RPM * fortune;
        }
        int amorphous = lvl(traits, AMORPHOUS);
        if (amorphous > 0) {
            rpmBonus -= AMORPHOUS_RPM_PENALTY * amorphous;
        }
        int heavy = lvl(traits, HEAVY);
        if (heavy > 0) {
            rpmBonus += HEAVY_RPM * heavy;
        }
        int vintage = lvl(traits, VINTAGE);
        if (vintage > 0) {
            rpmBonus -= VINTAGE_RPM_PENALTY * vintage;
            bonusAbilitySlots += vintage;
        }
        bonusUpgradeSlots += lvl(traits, ENHANCED) + lvl(traits, FORTIFIED);

        pierceCount += lvl(traits, PIERCE);
        pierceCount += lvl(traits, DRAGON_FORCE);
        if (lvl(traits, OMNIPOTENCE) > 0) {
            pierceCount += 8;
        }
        if (lvl(traits, SASSY) > 0 || lvl(traits, DECAY) > 0) {
            alwaysCrit = true;
        }

        Level level = ctx.level();
        BlockPos pos = ctx.pos();
        boolean worldbound = lvl(traits, WORLDBOUND) > 0;
        if (level != null && pos != null) {
            int y = pos.getY();
            if (y >= CLOUD_HEIGHT_Y) {
                suEffBonus += AIRBORN_SU_EFF * lvl(traits, AIRBORN);
                rpmBonus += AIRBORNE_RPM * lvl(traits, AIRBORNE);
            }
            if (y <= DEEPSLATE_TOP_Y) {
                rpmBonus += DWARVEN_RPM * lvl(traits, DWARVEN);
            }

            boolean canSeeSky = level.canSeeSky(pos.above());
            boolean starsVisible = !level.isDay() && canSeeSky;
            if (starsVisible) {
                int telescopeLv = lvl(traits, TELESCOPE);
                if (telescopeLv > 0) {
                    rpmBonus += TELESCOPE_BONUS_PER_LEVEL * telescopeLv;
                    suEffBonus += TELESCOPE_BONUS_PER_LEVEL * telescopeLv;
                }
                int planetariumLv = lvl(traits, PLANETARIUM);
                if (planetariumLv > 0) {
                    critChance += PLANETARIUM_CRIT_PER_LEVEL * planetariumLv;
                }
            }
            if (!canSeeSky) {
                rpmBonus += DUNGEON_MASTER_RPM_PER_LV * lvl(traits, DUNGEON_MASTER);
            }

            Biome biome = level.getBiome(pos).value();
            float temp = biome.getBaseTemperature();
            boolean isHot = temp >= HOT_BIOME_TEMP || level.dimensionType().ultraWarm();
            boolean isCold = temp <= COLD_BIOME_TEMP;

            HeatDepotBlock.ThermalState thermal = HeatDepotBlock.getThermalStateBelowMachine(level, pos);

            int flamestance = lvl(traits, FLAMESTANCE);
            if (flamestance > 0) {
                if (thermal.hasHeatForModifier() || isHot) {
                    rpmBonus += FLAMESTANCE_BONUS * flamestance;
                    suEffBonus += FLAMESTANCE_BONUS * flamestance;
                } else if (isCold) {
                    rpmBonus -= FLAMESTANCE_PENALTY * flamestance;
                    suEffBonus -= FLAMESTANCE_PENALTY * flamestance;
                }
            }
            int frostshield = lvl(traits, FROSTSHIELD);
            if (frostshield > 0 && (isCold || thermal.hasColdForModifier())) {
                suEffBonus += FROSTSHIELD_SU_EFF * frostshield;
            }
            int temperate = lvl(traits, TEMPERATE);
            if (temperate > 0) {
                if (thermal.hasColdForModifier()) {
                    rpmBonus += TEMPERATE_COLD_PER_POWER * thermal.coldPower() * temperate;
                } else if (isCold) {
                    rpmBonus += TEMPERATE_COLD_PER_POWER * temperate;
                } else if (isHot) {
                    hotRpmPenalty += TEMPERATE_PENALTY * temperate;
                }
            }
            if (thermal.hasHeatForModifier()) {
                int conductingLv = lvl(traits, CONDUCTING);
                if (conductingLv > 0) {
                    int effLv = Math.min(thermal.burnerLevel(), conductingLv);
                    critMultiplier *= (1.0f + CONDUCTING_CRIT_MULT_PER_LV * effLv);
                }
                int scorchingLv = lvl(traits, SCORCHING);
                if (scorchingLv > 0) {
                    critChance += SCORCHING_CRIT * scorchingLv;
                }
                int blazingFortuneLv = lvl(traits, BLAZING_FORTUNE);
                if (blazingFortuneLv > 0) {
                    bonusFortune += blazingFortuneLv;
                }
            }
            if (!worldbound) {
                rpmBonus -= hotRpmPenalty;
                suEffBonus -= hotSuPenalty;
            }

            int solar = lvl(traits, SOLAR_POWERED);
            if (solar > 0 && level.isDay() && canSeeSky) {
                suEffBonus += SOLAR_SU_EFF * solar;
            }

            if (isInWaterOrRain(level, pos)) {
                rpmBonus += SHOCK_RPM * lvl(traits, SHOCK);
                int turtle = lvl(traits, TURTLE_SHELL);
                if (turtle > 0) {
                    rpmBonus += TURTLE_BONUS * turtle;
                    suEffBonus += TURTLE_BONUS * turtle;
                }
            }
        }

        if (lvl(traits, SPECTRAL) > 0 && Math.abs(ctx.rawRpm()) > 0.01f) {
            emitLight = true;
        }

        float absRpm = Math.abs(ctx.rawRpm());
        float maxRpm = 256.0f;
        try {
            maxRpm = AllConfigs.server().kinetics.maxRotationSpeed.get();
        } catch (Exception ignored) {
        }
        if (lvl(traits, TANNED) > 0 && Math.abs(absRpm - TANNED_FREE_RPM) < 0.1f) {
            suZero = true;
        }
        if (lvl(traits, UNBREAKABLE) > 0 || lvl(traits, ETERNAL) > 0) {
            suZero = true;
        }

        float su = ctx.currentSu();
        if (su > 0.0f && su <= LOW_SU_THRESHOLD) {
            suEffBonus += JAGGED_SU_EFF * lvl(traits, JAGGED);
        }

        if (!ctx.hasFilter()) {
            rpmBonus += CRUMBLING_RPM * lvl(traits, CRUMBLING);
            rpmBonus += ENTANGLED_RPM_PER_LV * lvl(traits, ENTANGLED);
        } else {
            rpmBonus += UNBURDENED_RPM * lvl(traits, UNBURDENED);
        }

        if (lvl(traits, AUTOSMELT) > 0 || lvl(traits, FIERY) > 0 || lvl(traits, BLAZING_FLAME) > 0) {
            ignoreBurner = true;
        }
        if (ctx.inputHasMetal()) {
            rpmBonus += SEARING_RPM * lvl(traits, SEARING);
        }
        if (ctx.inputCount() >= 2) {
            critChance += VALIANT_CRIT_PER_LEVEL * lvl(traits, VALIANT);
        }

        TraitState state = ctx.state();
        boolean isBroken = false;
        if (state != null) {
            isBroken = state.isBroken() && !isUnbreakable(traits);
            float ratio = state.durabilityRatio(ctx.maxDurability());
            float lostSqrt = (float) Math.sqrt(Math.max(0.0f, 1.0f - ratio));

            if (ratio >= 0.90f) {
                critChance += AMBUSH_CRIT * lvl(traits, AMBUSH);
            }
            if (ratio <= 0.50f) {
                critChance += RAGING_CRIT * (1.0f - ratio) * lvl(traits, RAGING);
            }
            if (ratio > 0.50f) {
                rpmBonus += MAINTAINED_RPM * ((ratio - 0.50f) / 0.50f) * lvl(traits, MAINTAINED);
            }
            int jaggedLv = lvl(traits, JAGGED);
            if (jaggedLv > 0) {
                critChance += 0.20f * jaggedLv * lostSqrt;
                rpmBonus -= 0.10f * jaggedLv * lostSqrt;
            }
            int stoneboundLv = lvl(traits, STONEBOUND);
            if (stoneboundLv > 0) {
                rpmBonus += STONEBOUND_RPM * stoneboundLv * lostSqrt;
                critChance -= 0.10f * stoneboundLv * lostSqrt;
            }

            int expLv = lvl(traits, EXPERIENCED);
            if (expLv > 0 && state.experiencedCount() > 0) {
                float b = Math.min(EXPERIENCED_MAX_BONUS, state.experiencedCount() * EXPERIENCED_PER_COUNT * expLv);
                rpmBonus += b;
                suEffBonus += b;
            }
            int insatLv = lvl(traits, INSATIABLE);
            if (insatLv > 0 && state.streakCount() > 0) {
                critChance += Math.min(INSATIABLE_CRIT_MAX, state.streakCount() * INSATIABLE_CRIT_PER_COUNT * insatLv);
            }
            int momLv = lvl(traits, MOMENTUM);
            if (momLv > 0 && state.streakCount() > 0) {
                rpmBonus += Math.min(MOMENTUM_MAX_PER_LEVEL * momLv, state.streakCount() * MOMENTUM_STEP * momLv);
            }
            int growLv = lvl(traits, OVERGROWTH);
            if (growLv > 0 && state.overgrowthCount() > 0) {
                float b = Math.min(OVERGROWTH_MAX_PER_LEVEL * growLv,
                        (state.overgrowthCount() / 100.0f) * OVERGROWTH_PER_100 * growLv);
                suEffBonus += b * overslimeScale;
            }
            int overwieldLv = lvl(traits, OVERWIELD);
            if (overwieldLv > 0 && state.overslime() > 0) {
                rpmBonus += OVERWIELD_RPM * Math.min(state.overslime(), overwieldLv);
            }
        }

        extraProcessChance += LACERATING_CHANCE_PER_LEVEL * lvl(traits, LACERATING);
        doubleOutputChance += LOOTING_CHANCE_PER_LEVEL * lvl(traits, LOOTING);

        critChance = Math.max(0.0f, Math.min(1.0f, critChance * critMultiplier));

        float rpmMult = Math.max(0.20f, 1.0f + rpmBonus);
        float suEff = Math.max(0.20f, 1.0f + suEffBonus);
        if (lvl(traits, DECIDUOUS) == 0 && hasNearbyDeciduous(level, pos)) {
            suEff *= DECIDUOUS_SU_EFFICIENCY;
        }

        return new EffectiveMultipliers(
                rpmMult,
                suEff,
                suZero,
                Math.min(1.0f, extraProcessChance),
                Math.min(1.0f, doubleOutputChance),
                ignoreBurner,
                emitLight,
                bonusUpgradeSlots,
                bonusAbilitySlots,
                critChance,
                pierceCount,
                alwaysCrit,
                unravel,
                deflection,
                Math.min(1.0f, nuggetChance),
                Math.min(1.0f, goldNuggetChance),
                bonusFortune,
                isBroken
        );
    }

    private static int lvl(Map<ResourceLocation, Integer> traits, ResourceLocation id) {
        return traits.getOrDefault(id, 0);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide() || player.tickCount % 20 != 0) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEmpty()) {
                continue;
            }
            PartAssembly parts = PartAssembly.readFromStack(stack);
            if (parts == null) {
                continue;
            }
            if (collectTraits(parts).getOrDefault(HEAVY, 0) > 0) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false, true));
                return;
            }
        }
    }
}
