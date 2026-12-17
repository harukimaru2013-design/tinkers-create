package tinkers_create.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import tinkers_create.part.PartAssembly;
import tinkers_create.part.PartMaterial;
import tinkers_create.part.PartMaterials;
import tinkers_create.part.PartType;

import java.util.List;
import java.util.Locale;

/**
 * ツールチップの組み立て。アイテム(ホバー)・ゴーグルで見るブロックの両方から使う。
 * 機械が増えても使えるよう、機械ごとの基準値(Createのインパクト, SU/RPM)を引数で受け取る。
 */
public final class MachineTooltips {

    /** パーツ単体のツールチップ: 素材の数値と、それが機械の性能にどう効くか */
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
            case DRIVETRAIN -> {
                out.add(Component.translatable("tooltip.tinkers_create.part.drivetrain_stress",
                        f("%.2fx", PartAssembly.drivetrainStressFactorOf(mat)))
                        .withStyle(ChatFormatting.YELLOW));
            }
        }
    }

    /**
     * 組み立て済み機械のツールチップ: 構成パーツと性能値。
     * 消費応力は Createの表記に合わせて「SU/RPM」で出し、16 RPM のときの合計も添える
     * (実際の消費 = インパクト × |RPM|)。
     */
    public static void addAssemblyInfo(List<Component> out, PartAssembly parts, float baseImpact) {
        addAssemblyInfo(out, parts, baseImpact, 1.0f);
    }

    /** TiCのステータス補正を含む表示。modifierは採掘速度/stat由来の処理速度に反映する。 */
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
                f("%.2f", parts.drivetrainStressFactor()), f("%.2f", parts.frameStatMultiplier()))
                .withStyle(ChatFormatting.YELLOW));

        if (parts.fortuneLevel() > 0) {
            out.add(Component.translatable("tooltip.tinkers_create.press.fortune", parts.fortuneLevel())
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    private static String f(String format, double value) {
        return String.format(Locale.ROOT, format, value);
    }

    private MachineTooltips() {}
}
