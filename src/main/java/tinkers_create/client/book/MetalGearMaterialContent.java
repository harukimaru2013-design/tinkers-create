package tinkers_create.client.book;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.client.book.data.BookData;
import slimeknights.mantle.client.book.data.content.PageContent;
import slimeknights.mantle.client.book.data.element.TextData;
import slimeknights.mantle.client.screen.book.BookScreen;
import slimeknights.mantle.client.screen.book.element.BookElement;
import slimeknights.mantle.client.screen.book.element.ItemElement;
import slimeknights.mantle.client.screen.book.element.TextElement;

import java.util.ArrayList;
import java.util.List;

public class MetalGearMaterialContent extends PageContent {

    private final String title;
    private final int titleColor;
    private final ItemStack shaftIcon;
    private final ItemStack gearIcon;
    private final ItemStack casingIcon;
    private final String suHeader;
    private final String suTooltip;
    private final List<TextData> suLines;
    private final String rpmHeader;
    private final String rpmTooltip;
    private final List<TextData> rpmLines;
    private final String traitHeader;
    private final List<TextData> traitLines;

    public MetalGearMaterialContent(
            String title,
            int titleColor,
            ItemStack shaftIcon,
            ItemStack gearIcon,
            ItemStack casingIcon,
            String suHeader,
            String suTooltip,
            List<TextData> suLines,
            String rpmHeader,
            String rpmTooltip,
            List<TextData> rpmLines,
            String traitHeader,
            List<TextData> traitLines
    ) {
        this.title = title;
        this.titleColor = titleColor;
        this.shaftIcon = shaftIcon;
        this.gearIcon = gearIcon;
        this.casingIcon = casingIcon;
        this.suHeader = suHeader;
        this.suTooltip = suTooltip;
        this.suLines = suLines;
        this.rpmHeader = rpmHeader;
        this.rpmTooltip = rpmTooltip;
        this.rpmLines = rpmLines;
        this.traitHeader = traitHeader;
        this.traitLines = traitLines;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void build(BookData book, ArrayList<BookElement> list, boolean rightSide) {
        int pageWidth = BookScreen.PAGE_WIDTH;
        int columnWidth = (pageWidth / 2) - 4;
        int rightColX = (pageWidth / 2) + 4;

        addTitle(list, title, false, titleColor);
        list.add(new DashedLineElement(0, 16, pageWidth, 0xFF000000 | (titleColor & 0xFFFFFF)));

        int colY = 22;
        if (!shaftIcon.isEmpty()) {
            list.add(new ItemElement(0, colY - 1, 0.65f, shaftIcon));
        }
        list.add(new TextElement(12, colY, columnWidth - 12, 12,
                headerData(suHeader, suTooltip)));
        list.add(new TextElement(0, colY + 13, columnWidth, 50, suLines));

        if (!gearIcon.isEmpty()) {
            list.add(new ItemElement(rightColX, colY - 1, 0.65f, gearIcon));
        }
        list.add(new TextElement(rightColX + 12, colY, columnWidth - 12, 12,
                headerData(rpmHeader, rpmTooltip)));
        list.add(new TextElement(rightColX, colY + 13, columnWidth, 50, rpmLines));

        int traitY = 78;
        list.add(new DashedLineElement(0, traitY - 4, pageWidth, 0x66888888));
        if (!casingIcon.isEmpty()) {
            list.add(new ItemElement(0, traitY - 1, 0.65f, casingIcon));
        }
        list.add(new TextElement(12, traitY, pageWidth - 12, 12,
                headerData(traitHeader, null)));
        list.add(new TextElement(0, traitY + 13, pageWidth, 80, traitLines));
    }

    private static TextData headerData(String text, String tooltip) {
        TextData td = new TextData(text);
        td.bold = true;
        td.underlined = true;
        td.rgbColor = 0x222222;
        if (tooltip != null && !tooltip.isEmpty()) {
            td.tooltip = new Component[]{Component.literal(tooltip)};
        }
        return td;
    }

    private static final class DashedLineElement extends BookElement {
        private final int width;
        private final int color;

        DashedLineElement(int x, int y, int width, int color) {
            super(x, y);
            this.width = width;
            this.color = color;
        }

        @Override
        public void draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, Font fontRenderer) {
            int dash = 4;
            int gap = 2;
            for (int dx = 0; dx < width; dx += dash + gap) {
                int end = Math.min(dx + dash, width);
                graphics.fill(x + dx, y, x + end, y + 1, color);
            }
        }
    }
}
