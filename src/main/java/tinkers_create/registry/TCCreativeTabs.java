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

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + TinkersCreate.MODID))
                    .icon(() -> new ItemStack(TCItems.ASSEMBLED_PRESS_ITEM.get()))
                    .displayItems((params, output) -> {
                        output.accept(TCItems.METAL_GEAR_GUIDE.get());
                        output.accept(TCItems.ASSEMBLED_PRESS_ITEM.get());
                        output.accept(TCItems.ASSEMBLED_MIXER_ITEM.get());
                        output.accept(TCItems.ASSEMBLED_MILLSTONE_ITEM.get());
                        output.accept(TCItems.ASSEMBLED_DEPLOYER_ITEM.get());
                        output.accept(TCItems.ASSEMBLED_SAW_ITEM.get());
                        output.accept(TCItems.SEARED_BLAZE_BURNER_ITEM.get());
                        output.accept(TCItems.HEAT_DEPOT_ITEM.get());
                        output.accept(TCItems.SEARED_BASIN_ITEM.get());
                        output.accept(TCItems.SHAFT_BLOCK_CAST.get());
                        output.accept(TCItems.GEAR_BLOCK_CAST.get());
                        output.accept(TCItems.WHISK_BLOCK_CAST.get());
                        TCItems.MATERIAL_CASING.get().addVariants(output::accept, "");
                        TCItems.MATERIAL_SHAFT.get().addVariants(output::accept, "");
                        TCItems.MATERIAL_GEAR.get().addVariants(output::accept, "");
                        TCItems.MATERIAL_MIXER_HEAD.get().addVariants(output::accept, "");
                        TCItems.MATERIAL_HAND.get().addVariants(output::accept, "");
                        TCItems.MATERIAL_SAW.get().addVariants(output::accept, "");
                    })
                    .build());

    private TCCreativeTabs() {}
}
