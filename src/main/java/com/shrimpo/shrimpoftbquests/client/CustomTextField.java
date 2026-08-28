package com.shrimpo.shrimpoftbquests.client;

import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.TextField;
import dev.ftb.mods.ftblibrary.ui.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CustomTextField extends TextField {
    private final String align;
    private final int centeringWidth;
    private final int prefixWidth;
    private final int textWidth;
    private final List<ADTMHelper.CodeBox> boxes;
    private final List<ADTMHelper.ItemIconBox> itemIcons;
    private final Font font;

    public CustomTextField(
            Panel parent,
            Component text,
            String align,
            int centeringWidth,
            int prefixWidth,
            List<ADTMHelper.CodeBox> boxes,
            List<ADTMHelper.ItemIconBox> itemIcons,
            Font font,
            int usableWidth,
            int posX,
            int posY
    ) {
        super(parent);
        this.align = align;
        this.centeringWidth = centeringWidth;
        this.prefixWidth = prefixWidth;
        this.textWidth = font.width(text);
        this.boxes = boxes;
        this.itemIcons = itemIcons;
        this.font = font;
        setMaxWidth(usableWidth).setSpacing(9).setText(text);
        setPosAndSize(posX, posY, usableWidth, this.height);
    }

    private int getShiftedX(int x, int w) {
        return switch (align) {
            case "C" -> x + Math.max(0, (w - centeringWidth) / 2) - prefixWidth;
            case "R" -> x + w - textWidth;
            default -> x; // "L" and any fallbacks
        };
    }

    @Override
    public void draw(GuiGraphics g, Theme t, int x, int y, int w, int h) {
        int textX = getShiftedX(x, w);
        Objects.requireNonNull(font);
        int textY = y + (h - 9) / 2;
        for (ADTMHelper.CodeBox box : boxes) {
            int x0 = textX + box.relativeX() - 2;
            int x1 = textX + box.relativeX() + box.width() + 2;
            int y0 = textY - 1;
            int y1 = textY + 9 + 1;
            g.fill(x0, y0, x1, y1, ADTMHelper.COL_CODE_BG);
            g.fill(x0, y0, x1, y0 + 1, ADTMHelper.COL_CODE_BORDER);
            g.fill(x0, y1 - 1, x1, y1, ADTMHelper.COL_CODE_BORDER);
            g.fill(x0, y0, x0 + 1, y1, ADTMHelper.COL_CODE_BORDER);
            g.fill(x1 - 1, y0, x1, y1, ADTMHelper.COL_CODE_BORDER);
        }
        super.draw(g, t, textX, y, w, h);
        for (ADTMHelper.ItemIconBox icon : itemIcons) {
            float scale = icon.flat() ? 0.65F : 0.55F;
            int renderedSize = Math.round(16 * scale);

            float iconX = 1 + textX + icon.relativeX() + (float) (icon.width() - renderedSize) / 2;
            float iconY = (textY + (float) font.lineHeight / 2) - (float) renderedSize / 2;

            iconY += icon.flat() ? -1.5F : 0;
            iconX += icon.flat() ? -0.5F : 0;

            g.pose().pushPose();
            g.pose().translate(iconX, iconY, 0);
            g.pose().scale(scale, scale, 1.0F);
            g.renderItem(icon.stack(), 0, 0);
            g.pose().popPose();
        }
    }

    @Override
    public Optional<Style> getComponentStyleAt(Theme theme, int mouseX, int mouseY) {
        int offset = getShiftedX(getX(), this.width) - getX();
        return super.getComponentStyleAt(theme, mouseX - offset, mouseY);
    }
}