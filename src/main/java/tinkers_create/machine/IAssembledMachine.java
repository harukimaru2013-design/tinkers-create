package tinkers_create.machine;

import net.minecraft.world.item.ItemStack;
import tinkers_create.part.PartAssembly;

/**
 * パーツから組み立てられた機械であることを表すインターフェース(TiCの IModifiable に相当)。
 * 機械の種類が増えても、設置・着色・表示の共通処理はこのインターフェースだけを見る。
 */
public interface IAssembledMachine {

    PartAssembly getParts();

    void setParts(PartAssembly parts);

    /** 設置時に、ブロックアイテムのNBTからパーツ構成を引き継ぐ。 */
    default void initFromStack(ItemStack stack) {
        PartAssembly fromStack = PartAssembly.readFromStack(stack);
        if (fromStack != null) {
            setParts(fromStack);
        }
    }

    /** ブロックをアイテムとして回収するとき、現在のパーツ構成を保存する。 */
    default void writeToStack(ItemStack stack) {
        getParts().writeToStack(stack);
    }
}
