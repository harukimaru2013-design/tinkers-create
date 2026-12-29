package tinkers_create.machine;

import net.minecraft.resources.ResourceLocation;

public final class TraitDescriptions {

    private TraitDescriptions() {}

    public static String get(ResourceLocation id) {
        String ns = id.getNamespace();
        String path = id.getPath();

        if ("ticex".equals(ns)) {
            return switch (path) {
                case "telescope" -> "星が見える時間、RPM倍率が上昇しSU倍率が低下する";
                case "planetarium" -> "星がよく見えるようになるにつれ、クリティカル率が上昇する";
                case "omnipotence" -> "一切を加工する（8個貫通して加工する）";
                case "cosmic_luck" -> "莫大な幸運が宿る（幸運X）";
                case "cosmic_unbreakable" -> "永遠に壊れなくなる";
                case "sassy" -> "必ずクリティカル加工になる";
                case "deflection" -> "隣接する前後左右最大4つのデポにも同時に加工が起きる";
                case "dungeon_master" -> "日光に当たらない場所にある時、RPM倍率が上昇する";
                case "unravel" -> "クリティカル時、30%の確率で加工対象を3つ並列して加工する";
                case "soul_rending" -> "加工時確率でナゲットを出す可能性がある";
                case "dragon_force" -> "レベルに応じた貫通加工を与える";
                case "skullfire" -> "加工時確率で金のナゲットを出す可能性がある";
                case "blazing_flame" -> "極加熱状態以下のブレイズバーナーを必要とするレシピでブレイズバーナーが不要になる";
                case "blazing_fortune" -> "耐熱デポの下に燃焼しているブレイズバーナーがあるとドロップ増加が付与される";
                default -> "";
            };
        }

        if ("avaritia".equals(ns) && "infinity".equals(path)) {
            return "耐久値からSU倍率を計算（耐久のみ不可壊）";
        }

        return switch (path) {
            case "flamestance" -> "耐熱デポまたは鉢の下にブレイズバーナーがある時、RPM倍率が上昇しSU倍率が低下する";
            case "entangled" -> "何もアップグレードが付与されていないとき、RPM倍率が+1.00上昇する";
            case "airborne" -> "高所（Y=192以上）で加工速度UP";
            case "airborn" -> "機械が高所（Y=192以上）にある時、耐久値が減りにくくなる";
            case "crumbling" -> "適正道具不要ブロックを早く破壊";
            case "featherweight" -> "機械が最適化され、RPM倍率が向上しSU倍率が低下する";
            case "godspeed" -> "RPM倍率が上昇し、SU倍率が低下する";
            case "solid" -> "SU倍率が下がるが、動きにくくなる";
            case "shock" -> "機械が水中にある場合にRPM倍率を与える";
            case "stoneshield" -> "加工したアイテムが将来の破損から機械を守る（シールド容量100×Lv）";
            case "dense" -> "機械が長持ちするが、修理も困難になる";
            case "lacerating" -> "確率で機械の加工が追加で加工される";
            case "turtle_shell" -> "水中での耐性を高め、RPM倍率を上げる";
            case "overlord" -> "耐久度の10%×Lvをオーバースライム容量へ変換（耐久-15%×Lv）";
            case "overslime" -> "機械は耐久度の代わりにオーバースライムを消費する";
            case "insatiable" -> "連続で加工するとクリティカル確率がどんどん上がる";
            case "lightweight" -> "機械は見た目より軽く、RPM倍率 +(0.08×Lv) で加工が早くなる";
            case "temperate" -> "耐熱デポの下に氷・氷塊・青氷があるときRPM倍率が上昇し、高温では低下する";
            case "spiny" -> "機械のクリティカル率が増加するが、機械にダメージを与える";
            case "overgrowth" -> "機械はゆっくりとオーバースライムを育てる";
            case "overcast" -> "機械のオーバースライム容量に厚みを与える";
            case "solar_powered" -> "日光の下で機械がダメージを受けにくくなる";
            case "overwield" -> "オーバースライムを消費して、RPM倍率が上昇する";
            case "valiant" -> "加工対象が複数個ある時、クリティカル確率が増加する";
            case "decay" -> "加工するとクリティカルになるが、機械の耐久値が多く減ることがある";
            case "necrotic" -> "クリティカルで加工すると機械の耐久値が増加することがある";
            case "raging" -> "機械の耐久値が低いとクリティカル確率が上がる";
            case "spectral" -> "稼働時に発光し、加工したアイテムを発光させる";
            case "conducting" -> "耐熱デポの下の燃焼ブレイズバーナーLvの熱を伝導Lvまで受け取ることができ、受け取った熱に応じてクリティカル率に倍率";
            case "overworked" -> "全ての効果から得られるオーバースライムの総量を増やす";
            case "momentum" -> "連続で加工を止めない限り速度が上がる";
            case "ambush" -> "機械の耐久値が90%以上の時、クリティカル確率が増加する";
            case "enhanced" -> "ボーナスのアップグレードスロット+1×Lv";
            case "fortune" -> "幸運 Lv+1×Lv";
            case "stonebound" -> "機械が摩耗するにつれてRPM倍率が上がるが、クリティカル確率は低下する";
            case "looting" -> "アイテムを加工した時に確率で加工結果が2倍になる";
            case "cultivated" -> "修理の際に、機械が修理素材を増幅させる";
            case "deciduous" -> "ダメージを受けた際、周囲の機械と耐久力・省エネを共有する";
            case "frostshield" -> "冷気ダメージを耐久度減少への耐性に変換する";
            case "jagged" -> "耐久度が低下するとクリティカル確率が上がるが、RPM倍率は低下する";
            case "autosmelt" -> "極加熱状態以下のブレイズバーナーを必要とするレシピでブレイズバーナーが不要になる";
            case "scorching" -> "耐熱デポの下に燃焼しているブレイズバーナーがあるとクリティカル確率が上がる";
            case "searing" -> "金属のような溶融可能な物を早く加工できる";
            case "stringy" -> "機械は糸で修理できるようになる";
            case "experienced" -> "加工した際に確率で耐久値を回復する";
            case "heavy" -> "所持している間移動が困難になるが、高速な加工を行える";
            case "dwarven" -> "地下深く（Y≤0）に行くとRPM倍率が上がる";
            case "ductile" -> "長持ちするようになり、RPM倍率とクリティカル確率が上がる";
            case "preserved" -> "機械の耐久度と修復速度が向上し、修理が容易になる";
            case "maintained" -> "機械の耐久度が高いとRPM倍率が上がる";
            case "tanned" -> "機械は通常の使用で2以上のダメージを受けなくなる";
            case "pierce" -> "アイテムの加工を+1×Lv貫通して加工することができる";
            case "fiery" -> "バーナー不要";
            case "unbreakable", "eternal" -> "消費SU 0倍";
            case "fortified", "vintage" -> "スロットボーナス";
            default -> "";
        };
    }
}
