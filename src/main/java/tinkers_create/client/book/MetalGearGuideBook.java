package tinkers_create.client.book;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.client.book.BookLoader;
import slimeknights.mantle.client.book.data.BookData;
import slimeknights.mantle.client.book.repository.FileRepository;
import slimeknights.mantle.client.book.transformer.BookTransformer;
import tinkers_create.TinkersCreate;

public final class MetalGearGuideBook {

    public static final ResourceLocation BOOK_ID =
            ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "metal_gear_guide");

    public static final ResourceLocation BOOK_PATH =
            ResourceLocation.fromNamespaceAndPath(TinkersCreate.MODID, "book/metal_gear_guide");

    private static BookData bookData;

    public static void init() {
        if (bookData != null) {
            return;
        }
        bookData = BookLoader.registerBook(
                BOOK_ID,
                false,
                false,
                new FileRepository(BOOK_PATH)
        );
        bookData.addTransformer(new MetalGearGuideTransformer());
        bookData.addTransformer(BookTransformer.indexTranformer());
        bookData.addTransformer(BookTransformer.paddingTransformer());
    }

    public static BookData get() {
        if (bookData == null) {
            init();
        }
        return bookData;
    }

    public static void open(InteractionHand hand, ItemStack stack) {
        BookData data = get();
        data.reset();
        data.fontRenderer = Minecraft.getInstance().font;
        data.load();
        if (data.fontRenderer == null) {
            data.fontRenderer = Minecraft.getInstance().font;
        }
        data.openGui(hand, stack);
    }

    private MetalGearGuideBook() {}
}
