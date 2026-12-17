package tinkers_create.machine;

/**
 * 機械の種類ごとの基準値。
 *
 * Createの応力(Stress Impact)は「RPM 1 あたりのSU」で、ネットワークが 実際の消費 = インパクト × |RPM| として合計する
 * (KineticNetwork#getActualStressOf で確認)。つまり calculateStressApplied() が返すのは「RPMあたりの値」で、
 * ここに RPM を掛けてはいけない(掛けると消費が RPM の2乗になる)。
 * 下の値は Create 6.0.8 の AllBlocks.java の CStress.setImpact の値(SU/RPM)。
 */
public final class MachineTypes {

    /** 性能表示(ツールチップ)で、合計の消費SUを計算するときの基準回転数 */
    public static final float REFERENCE_RPM = 16.0f;

    /** mechanical_press のインパクト(SU/RPM) */
    public static final float PRESS = 8.0f;

    // 将来の機械の目安(追加するときにコメントを外す)
    // public static final float MILLSTONE = 4.0f;
    // public static final float SAW       = 4.0f;
    // public static final float MIXER     = 4.0f;
    // public static final float DEPLOYER  = 4.0f;

    private MachineTypes() {}
}
