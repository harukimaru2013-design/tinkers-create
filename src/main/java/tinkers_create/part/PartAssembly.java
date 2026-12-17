package tinkers_create.part;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * 組み立て済み機械が保持する3パーツの集合(ケーシング/加工プレート/バインド)。
 * ItemStack(組み立て台の出力 / ブロックアイテム)にも、設置後のBlockEntityにも
 * 同じNBTタグ "TCParts" として乗せる。
 *
 * 役割ごとに参照する素材の数値が違う:
 *  FRAME(ケーシング)=全体ステータス倍率 / CORE(加工プレート)=加工速度と幸運系トレイト
 *  DRIVETRAIN(シャフト)=消費応力倍率のみ
 */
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

    // ---- バランス調整用の定数 ----
    /** 耐久値が各パーツの数値に影響する強さ。0.5=平方根で緩やかに反映。 */
    private static final double DURABILITY_EXPONENT = 0.5;

    /** FRAMEの耐久値を基準にした、機械全体へ掛ける倍率(鉄=1.0)。 */
    public float frameStatMultiplier() {
        return durabilityFactorOf(frame.material());
    }

    /** 素材の耐久値 / 鉄の耐久値(250)を平方根で正規化。 */
    public static float durabilityFactorOf(PartMaterial material) {
        return (float) Math.pow(material.durability() / (double) PartMaterials.REF_DURABILITY,
                DURABILITY_EXPONENT);
    }

    /** 加工プレートの採掘速度を基準とし、最後にFRAMEの全体倍率を適用する。 */
    public float speedPerRpm() {
        float coreSpeed = core.material().miningSpeed() / PartMaterials.REF_MINING_SPEED;
        return coreSpeed * frameStatMultiplier();
    }

    /**
     * DRIVETRAIN素材の耐久値から決まる消費応力倍率(鉄=1.0)。
     * 高耐久な優れた素材ほど摩擦が小さく伝達効率が高いため、消費応力倍率が減少する。
     */
    public static float drivetrainStressFactorOf(PartMaterial material) {
        float factor = durabilityFactorOf(material);
        return Math.max(0.2f, 1.0f / Math.max(0.1f, factor));
    }

    public float drivetrainStressFactor() {
        return drivetrainStressFactorOf(drivetrain.material());
    }

    /** 最終的な応力倍率。DRIVETRAINの基準倍率にFRAMEの全体倍率を適用する。 */
    public float stressFactor() {
        return drivetrainStressFactor() * frameStatMultiplier();
    }

    /**
     * RPM 1 あたりの消費SU(Createの「インパクト」)。
     * DRIVETRAINの応力倍率 × FRAMEの全体倍率を基準値に掛ける。
     * 実際の消費はネットワークが × |RPM| する。
     */
    public float stressPerRpm(float baseImpact) {
        return baseImpact * stressFactor();
    }

    /** CORE素材の幸運系トレイトにFRAMEの全体倍率を適用し、整数レベルに丸める。DRIVETRAINは参照しない。 */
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

    /** ItemStackのNBTに書き込む(組み立て台の出力アイテム用) */
    public ItemStack writeToStack(ItemStack stack) {
        stack.getOrCreateTag().put(NBT_KEY, write());
        return stack;
    }

    @Nullable
    public static PartAssembly readFromStack(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(NBT_KEY)) {
            return null;
        }
        return read(stack.getTag().getCompound(NBT_KEY));
    }
}
