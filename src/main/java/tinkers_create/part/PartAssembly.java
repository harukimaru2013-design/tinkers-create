package tinkers_create.part;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public final class PartAssembly {

    public static final String NBT_KEY = "TCParts";

    private final MachinePart frame;
    private final MachinePart core;
    private final MachinePart drivetrain;

    public PartAssembly(MachinePart frame, MachinePart core, MachinePart drivetrain) {
        if (frame.type() != PartType.FRAME || core.type() != PartType.CORE || drivetrain.type() != PartType.DRIVETRAIN) {
            throw new IllegalArgumentException("Part type mismatch when building PartAssembly");
        }
        this.frame = frame;
        this.core = core;
        this.drivetrain = drivetrain;
    }

    public MachinePart frame() { return frame; }
    public MachinePart core() { return core; }
    public MachinePart drivetrain() { return drivetrain; }

    private static final double DURABILITY_EXPONENT = 0.5;
    private static final ResourceLocation TICEX_INFINITY = ResourceLocation.fromNamespaceAndPath("ticex", "infinity");
    private static final ResourceLocation AVARITIA_INFINITY = ResourceLocation.fromNamespaceAndPath("avaritia", "infinity");

    public static boolean isInfinityMaterial(ResourceLocation materialId) {
        return TICEX_INFINITY.equals(materialId) || AVARITIA_INFINITY.equals(materialId);
    }

    public boolean hasInfinityPart() {
        return isInfinityMaterial(frame.materialId())
                || isInfinityMaterial(core.materialId())
                || isInfinityMaterial(drivetrain.materialId());
    }

    public float frameStatMultiplier() {
        return durabilityFactorOf(frame.material());
    }

    public static float durabilityFactorOf(PartMaterial material) {
        return (float) Math.pow(material.durability() / (double) PartMaterials.REF_DURABILITY,
                DURABILITY_EXPONENT);
    }

    public float speedPerRpm() {
        float coreSpeed = core.material().miningSpeed() / PartMaterials.REF_MINING_SPEED;
        return coreSpeed * frameStatMultiplier();
    }

    public static float drivetrainStressFactorOf(PartMaterial material) {
        float factor = durabilityFactorOf(material);
        return 1.0f / Math.max(0.1f, factor);
    }

    public float drivetrainStressFactor() {
        return drivetrainStressFactorOf(drivetrain.material());
    }

    public float frameStressFactor() {
        return drivetrainStressFactorOf(frame.material());
    }

    public float stressFactor() {
        return drivetrainStressFactor() * frameStressFactor();
    }

    public float stressPerRpm(float baseImpact) {
        return baseImpact * stressFactor();
    }

    public int fortuneLevel() {
        return Math.max(0, Math.round(core.material().fortuneLevel() * frameStatMultiplier()));
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.put("Frame", frame.write());
        tag.put("Core", core.write());
        tag.put("Drivetrain", drivetrain.write());
        return tag;
    }

    public static PartAssembly read(CompoundTag tag) {
        return new PartAssembly(
                MachinePart.read(tag.getCompound("Frame")),
                MachinePart.read(tag.getCompound("Core")),
                MachinePart.read(tag.getCompound("Drivetrain"))
        );
    }

    public ItemStack writeToStack(ItemStack stack) {
        stack.getOrCreateTag().put(NBT_KEY, write());
        return stack;
    }

    @Nullable
    public static PartAssembly readFromStack(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(NBT_KEY)) {
            return null;
        }
        return read(tag.getCompound(NBT_KEY));
    }
}
