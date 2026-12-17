package tinkers_create;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import tinkers_create.client.TCPartialModels;
import tinkers_create.part.PartMaterials;
import tinkers_create.registry.TCBlockEntities;
import tinkers_create.registry.TCBlocks;
import tinkers_create.registry.TCCreativeTabs;
import tinkers_create.registry.TCItems;
import tinkers_create.registry.TCRecipeSerializers;

@Mod(TinkersCreate.MODID)
public class TinkersCreate {

    public static final String MODID = "tinkers_create";

    public TinkersCreate(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();

        TCBlocks.BLOCKS.register(modBus);
        TCBlockEntities.BLOCK_ENTITIES.register(modBus);
        TCItems.ITEMS.register(modBus);
        TCRecipeSerializers.SERIALIZERS.register(modBus);
        TCCreativeTabs.TABS.register(modBus);

        IEventBus forgeBus = MinecraftForge.EVENT_BUS;
        forgeBus.addListener(TinkersCreate::onDatapackSync);
        forgeBus.addListener(TinkersCreate::onTagsUpdated);

        // PartialModel はモデルの焼き込み前に生成しておく必要がある
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> TCPartialModels::init);
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        PartMaterials.clearTinkersCache();
    }

    private static void onTagsUpdated(TagsUpdatedEvent event) {
        PartMaterials.clearTinkersCache();
    }
}
