package tinkers_create.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import tinkers_create.TinkersCreate;

public final class TCCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TinkersCreate.MODID);

    /** パーツは、使える素材ごとのバリエーションを全部並べる(TiCのクリエイティブタブと同じ。TiCの addVariants を使う) */
    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + TinkersCreate.MODID))
                    .icon(() -> new ItemStack(TCItems.ASSEMBLED_PRESS_ITEM.get()))
                    .displayItems((params, output) -> {
                        output.accept(TCItems.ASSEMBLED_PRESS_ITEM.get());
                        TCItems.MATERIAL_CASING.get().addVariants(output::accept, "");
                        TCItems.FRAME_PART.get().addVariants(output::accept, "");
                        TCItems.CORE_PART.get().addVariants(output::accept, "");
                        TCItems.DRIVETRAIN_PART.get().addVariants(output::accept, "");
                        output.accept(TCItems.FRAME_GOLD_CAST.get());
                        output.accept(TCItems.FRAME_SAND_CAST.get());
                        output.accept(TCItems.CORE_GOLD_CAST.get());
                        output.accept(TCItems.CORE_SAND_CAST.get());
                        output.accept(TCItems.DRIVETRAIN_GOLD_CAST.get());
                        output.accept(TCItems.DRIVETRAIN_SAND_CAST.get());
                    })
                    .build());

    private TCCreativeTabs() {}
}
