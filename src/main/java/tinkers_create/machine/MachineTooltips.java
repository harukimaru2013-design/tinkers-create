package tinkers_create.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.util.ModifierTooltip;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import tinkers_create.part.PartAssembly;
import tinkers_create.part.PartMaterial;
import tinkers_create.part.PartMaterials;
import tinkers_create.part.PartType;

import java.util.List;
import java.util.Locale;

public final class MachineTooltips {

    public static void addPartStat(List<Component> out, PartType type, PartMaterial mat) {
        switch (type) {
            case FRAME -> out.add(Component.translatable("tooltip.tinkers_create.part.frame_stat",
                    mat.durability(), f("%.2fx", PartAssembly.durabilityFactorOf(mat))).withStyle(ChatFormatting.GRAY));
            case CORE -> {
                out.add(Component.translatable("tooltip.tinkers_create.part.core_stat",
                        f("%.1f", mat.miningSpeed()), f("%.2fx", mat.miningSpeed() / PartMaterials.REF_MINING_SPEED))
                        .withStyle(ChatFormatting.GRAY));
                if (mat.fortuneLevel() > 0) {
                    out.add(Component.translatable("tooltip.tinkers_create.part.core_fortune", mat.fortuneLevel())
                            .withStyle(ChatFormatting.GOLD));
                }
            }
            case DRIVETRAIN -> out.add(Component.translatable("tooltip.tinkers_create.part.drivetrain_stress",
                    f("%.2fx", PartAssembly.drivetrainStressFactorOf(mat)))
                    .withStyle(ChatFormatting.YELLOW));
        }
    }

    public static void addAssemblyInfo(List<Component> out, PartAssembly parts, float baseImpact, float modifierSpeedMultiplier) {
        out.add(Component.translatable("tooltip.tinkers_create.press.parts_header").withStyle(ChatFormatting.GRAY));
        out.add(Component.translatable("tooltip.tinkers_create.press.part_frame",
                parts.frame().material().displayName()).withStyle(ChatFormatting.DARK_GRAY));
        out.add(Component.translatable("tooltip.tinkers_create.press.part_core",
                parts.core().material().displayName()).withStyle(ChatFormatting.DARK_GRAY));
        out.add(Component.translatable("tooltip.tinkers_create.press.part_drivetrain",
                parts.drivetrain().material().displayName()).withStyle(ChatFormatting.DARK_GRAY));

        out.add(Component.translatable("tooltip.tinkers_create.press.stats_header").withStyle(ChatFormatting.GRAY));
        out.add(Component.translatable("tooltip.tinkers_create.press.speed",
                f("%.2fx", parts.speedPerRpm() * modifierSpeedMultiplier), f("%.2fx", parts.frameStatMultiplier()))
                .withStyle(ChatFormatting.AQUA));
        if (Math.abs(modifierSpeedMultiplier - 1.0f) > 0.001f) {
            out.add(Component.translatable("tooltip.tinkers_create.press.tic_speed",
                    f("%.2fx", modifierSpeedMultiplier)).withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        float perRpm = parts.stressPerRpm(baseImpact);
        out.add(Component.translatable("tooltip.tinkers_create.press.stress",
                f("%.1f", perRpm), f("%.0f", perRpm * MachineTypes.REFERENCE_RPM),
                f("%.2f", parts.drivetrainStressFactor()), f("%.2f", parts.frameStressFactor()))
                .withStyle(ChatFormatting.YELLOW));

        if (parts.fortuneLevel() > 0) {
            out.add(Component.translatable("tooltip.tinkers_create.press.fortune", parts.fortuneLevel())
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    public static void addAssemblyStats(List<Component> out, PartAssembly parts,
                                        TinkersModifierHelper.PressModifierStats modStats) {
        out.add(Component.translatable("tooltip.tinkers_create.press.parts_header").withStyle(ChatFormatting.GRAY));
        out.add(Component.translatable("tooltip.tinkers_create.press.part_frame",
                parts.frame().material().displayName()).withStyle(ChatFormatting.DARK_GRAY));
        out.add(Component.translatable("tooltip.tinkers_create.press.part_core",
                parts.core().material().displayName()).withStyle(ChatFormatting.DARK_GRAY));
        out.add(Component.translatable("tooltip.tinkers_create.press.part_drivetrain",
                parts.drivetrain().material().displayName()).withStyle(ChatFormatting.DARK_GRAY));

        float suMultiplier = parts.stressFactor() * modStats.stressImpactMultiplier();
        float rpmMultiplier = parts.speedPerRpm() * modStats.miningSpeedMultiplier();
        out.add(Component.translatable("tooltip.tinkers_create.stats.su_multiplier", f("%.2f", suMultiplier))
                .withStyle(ChatFormatting.YELLOW));
        out.add(Component.translatable("tooltip.tinkers_create.stats.rpm_multiplier", f("%.2f", rpmMultiplier))
                .withStyle(ChatFormatting.AQUA));

        if (parts.fortuneLevel() > 0) {
            out.add(Component.translatable("tooltip.tinkers_create.press.fortune", parts.fortuneLevel())
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    public static void addPartShiftStats(List<Component> out, PartMaterial mat, PartType... roles) {
        boolean frame = false;
        boolean core = false;
        boolean drivetrain = false;
        for (PartType role : roles) {
            switch (role) {
                case FRAME -> frame = true;
                case CORE -> core = true;
                case DRIVETRAIN -> drivetrain = true;
            }
        }
        if (frame) {
            float mult = PartAssembly.durabilityFactorOf(mat);
            out.add(Component.translatable("tooltip.tinkers_create.stats.su_multiplier", f("%.2f", mult))
                    .withStyle(ChatFormatting.YELLOW));
            out.add(Component.translatable("tooltip.tinkers_create.stats.rpm_multiplier", f("%.2f", mult))
                    .withStyle(ChatFormatting.AQUA));
        }
        if (drivetrain) {
            float suMult = PartAssembly.drivetrainStressFactorOf(mat);
            out.add(Component.translatable("tooltip.tinkers_create.stats.su_multiplier", f("%.2f", suMult))
                    .withStyle(ChatFormatting.YELLOW));
        }
        if (core) {
            float rpmMult = mat.miningSpeed() / PartMaterials.REF_MINING_SPEED;
            out.add(Component.translatable("tooltip.tinkers_create.stats.rpm_multiplier", f("%.2f", rpmMult))
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    public static boolean addPartMaterialTraits(List<Component> out, MaterialId materialId, boolean showDescription) {
        if (!MaterialRegistry.isFullyLoaded()) {
            return false;
        }
        List<ModifierEntry> traits;
        try {
            traits = MaterialRegistry.getInstance().getTraits(materialId, HeadMaterialStats.ID);
        } catch (Exception e) {
            return false;
        }
        boolean added = false;
        for (ModifierEntry entry : traits) {
            if (!entry.isBound() || !entry.getModifier().shouldDisplay(ModifierTooltip.TOOL_PART)) {
                continue;
            }
            out.add(entry.getDisplayName());
            added = true;
            if (showDescription) {
                String tcDesc = TraitDescriptions.get(entry.getId());
                if (!tcDesc.isEmpty()) {
                    out.add(Component.literal("  " + tcDesc).withStyle(ChatFormatting.GRAY));
                } else {
                    List<Component> desc = entry.getModifier().getDescriptionList(entry.getLevel());
                    for (int i = 1; i < desc.size(); i++) {
                        out.add(desc.get(i));
                    }
                }
            }
        }
        return added;
    }

    private static String f(String format, double value) {
        return String.format(Locale.ROOT, format, value);
    }

    private MachineTooltips() {}
}
