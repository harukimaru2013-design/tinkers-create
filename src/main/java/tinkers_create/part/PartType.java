package tinkers_create.part;

/**
 * 機械を構成するパーツの役割。プレスを例にすると:
 *
 * FRAME       : ケーシング。素材の耐久値から機械全体にかけるステータス倍率を決める。
 * CORE        : 実際に加工する部分(プレスなら厚いプレート)。素材のTiC「採掘速度」が加工スピードの基準になる。
 * DRIVETRAIN  : シャフト。素材の耐久値からRPMごとの消費SU倍率だけを決める。
 * 幸運系トレイトはCOREの素材から取得し、FRAMEの全体倍率を適用する。
 */
public enum PartType {
    FRAME,
    CORE,
    DRIVETRAIN;

    public String serializedName() {
        return name().toLowerCase();
    }
}
